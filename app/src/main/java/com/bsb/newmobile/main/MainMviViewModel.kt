package com.bsb.newmobile.main

import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import com.bsb.newmobile.authorization.navigation.SessionEntryResolver
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.shared.domain.usecase.SyncBiometricEnrollmentUseCase
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEvent
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEventHandler
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEventHandler
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEventHandler
import com.bsb.newmobile.navigation.deeplink.DeepLinkPolicy
import com.bsb.newmobile.navigation.deeplink.DeepLinkResolver
import com.bsb.newmobile.navigation.destination.SplashDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCase
import com.bsb.newmobile.utils.deeplink.messagesDeepLinkKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainMviViewModel @Inject constructor(
    private val deepLinkResolver: DeepLinkResolver,
    private val deepLinkPolicy: DeepLinkPolicy,
    private val sessionExpiredEventHandler: SessionExpiredEventHandler,
    private val connectionLostEventHandler: ConnectionLostEventHandler,
    private val connectionDecisionEventHandler: ConnectionDecisionEventHandler,
    private val logoutUseCase: LogoutUseCase,
    private val sessionEntryResolver: SessionEntryResolver,
    private val clock: ElapsedRealtimeClock,
    private val syncBiometricEnrollmentUseCase: SyncBiometricEnrollmentUseCase,
) : BaseMviViewModel<MainIntent, MainEvent, MainState, MainEffect>(MainState()) {

    private var inactivityJob: Job? = null
    private var lastInteractionAt = 0L
    private var leaveSessionJob: Job? = null

    init {
        viewModelScope.launch {
            sessionExpiredEventHandler.subscribe { expireSession() }
        }
        viewModelScope.launch {
            connectionLostEventHandler.subscribe { sendEvent(MainEvent.ConnectionLost) }
        }
    }

    override fun onIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.DeepLinkReceived -> receiveDeepLink(
                intent.request,
                intent.isFromNotification
            )
            MainIntent.DeepLinkConsumed,
            MainIntent.SessionEnded -> sendEvent(MainEvent.DeepLinkCleared)
            MainIntent.SessionExpiredConfirmed -> leaveExpiredSession()
            MainIntent.SessionEntryOpened -> onSessionEntryOpened()
            MainIntent.ConnectionLostDismissed -> answerConnectionLost(retry = false)
            MainIntent.ConnectionRetryRequested -> answerConnectionLost(retry = true)
            is MainIntent.LoggedInChanged -> onLoggedInChanged(intent.isLoggedIn)
            MainIntent.UserInteracted -> lastInteractionAt = clock.now()
            MainIntent.AppResumed -> {
                if (inactivityJob != null) expireSessionIfInactive()
                syncBiometricEnrollment()
            }

            MainIntent.BiometricKeyFailed -> syncBiometricEnrollment()
            MainIntent.BiometricLockedOut -> syncBiometricEnrollment(isLockedOut = true)
            is MainIntent.SecurityThreatDetected -> sendEvent(
                MainEvent.SecurityThreatDetected(intent.threat)
            )
        }
    }

    override fun reduce(currentState: MainState, event: MainEvent): MainState =
        when (event) {
            is MainEvent.DeepLinkAccepted -> currentState.copy(pendingDeepLink = event.keys)
            MainEvent.DeepLinkCleared -> currentState.copy(pendingDeepLink = null)
            MainEvent.SessionExpired ->
                currentState.copy(dialogs = currentState.dialogs + MainDialog.SESSION_EXPIRED)

            MainEvent.SessionExpiredCleared ->
                currentState.copy(dialogs = currentState.dialogs - MainDialog.SESSION_EXPIRED)

            MainEvent.ConnectionLost ->
                currentState.copy(dialogs = currentState.dialogs + MainDialog.CONNECTION_LOST)

            MainEvent.ConnectionLostCleared ->
                currentState.copy(dialogs = currentState.dialogs - MainDialog.CONNECTION_LOST)
            // Threats are replayed on every Activity start, keep the first one
            is MainEvent.SecurityThreatDetected -> currentState.copy(
                securityThreat = currentState.securityThreat ?: event.threat,
            )
        }

    private fun onLoggedInChanged(isLoggedIn: Boolean) {
        inactivityJob?.cancel()
        inactivityJob = null
        if (!isLoggedIn) return

        lastInteractionAt = clock.now()
        inactivityJob = viewModelScope.launch {
            while (!expireSessionIfInactive()) {
                delay(lastInteractionAt + INACTIVITY_TIMEOUT_MILLIS - clock.now())
            }
        }
    }

    private fun syncBiometricEnrollment(isLockedOut: Boolean = false) {
        // The inactivity timer only runs during a session
        val isLoggedIn = inactivityJob != null
        viewModelScope.launch {
            if (!syncBiometricEnrollmentUseCase(forceDisable = isLockedOut)) return@launch

            // The login prompt already explains a lockout
            if (!isLockedOut) sendEffect(MainEffect.ShowBiometricDisabled)
            if (!isLoggedIn) {
                sendEffect(MainEffect.NavigateToSessionEntry(sessionEntryResolver.resolve()))
            }
        }
    }

    // The delay pauses while the device sleeps, so this also runs when the app resumes
    private fun expireSessionIfInactive(): Boolean {
        if (clock.now() - lastInteractionAt < INACTIVITY_TIMEOUT_MILLIS) return false

        inactivityJob?.cancel()
        inactivityJob = null
        expireSession()
        return true
    }

    private fun expireSession() {
        if (MainDialog.SESSION_EXPIRED in state.value.dialogs) return

        sendEvent(MainEvent.SessionExpired)
    }

    // Performs logout and navigates to entry screen once confirmed by user
    private fun leaveExpiredSession() {
        if (leaveSessionJob != null) return

        // A waiting link would restart from the splash anyway, so go there directly
        val entry = if (state.value.pendingDeepLink != null) {
            SplashDestination
        } else {
            WelcomeDestination()
        }
        sendEffect(MainEffect.NavigateToSessionEntry(entry))

        leaveSessionJob = viewModelScope.launch {
            logoutQuietly()
        }
    }

    // Cleared only now: a waiting link must not see Home still in the stack
    private fun onSessionEntryOpened() {
        if (leaveSessionJob == null) return

        leaveSessionJob = null
        sendEvent(MainEvent.SessionExpiredCleared)
    }

    // Tokens are cleared locally even when the logout API fails
    private suspend fun logoutQuietly() {
        try {
            logoutUseCase()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.tag("App").e(e, "Logout API failed after session expiry")
        }
    }

    private fun answerConnectionLost(retry: Boolean) {
        sendEvent(MainEvent.ConnectionLostCleared)
        viewModelScope.launch {
            connectionDecisionEventHandler.publish(ConnectionDecisionEvent(retry))
        }
    }

    private fun receiveDeepLink(request: DeepLinkRequest, isFromNotification: Boolean) {
        // Arrives before AppResumed, so an idle session must not open the link
        if (inactivityJob != null) expireSessionIfInactive()

        val keys = deepLinkResolver.resolve(request)?.takeIf(deepLinkPolicy::isAllowed)
            ?: messagesDeepLinkKeys.takeIf { isFromNotification }
            ?: return
        Timber.tag("App").d("resolved: $keys")

        viewModelScope.launch {
            // Without activation there is no session to wait for, the activation path carries on
            if (deepLinkPolicy.isPostLogin(keys.last()) && !sessionEntryResolver.isActivated()) {
                return@launch
            }
            sendEvent(MainEvent.DeepLinkAccepted(keys))
        }
    }

    private companion object {
        const val INACTIVITY_TIMEOUT_MILLIS = 5 * 60 * 1000L
    }
}
