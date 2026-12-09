package com.bsb.newmobile.splash.presentation

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.BuildConfig
import com.bsb.newmobile.authorization.navigation.SessionEntryResolver
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.config.ForceUpdateConfig
import com.bsb.newmobile.core.config.MaintenanceModeConfig
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.provider.ConfigProvider
import com.bsb.newmobile.core.error.errorCode
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEventHandler
import com.bsb.newmobile.core.exceptions.ConnectionLostException
import com.bsb.newmobile.core.utils.RemoteConfigProvider
import com.bsb.newmobile.shared.domain.usecase.GenerateAnonymousTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val generateAnonymousTokenUseCase: GenerateAnonymousTokenUseCase,
    private val sessionEntryResolver: SessionEntryResolver,
    private val connectionDecisionEventHandler: ConnectionDecisionEventHandler,
    @RemoteConfigProvider private val configProvider: ConfigProvider,
) : BaseMviViewModel<SplashIntent, SplashEvent, SplashState, SplashEffect>(SplashState()) {

    private var tokenJob: Job? = null
    private var isTokenGenerated = false

    init {
        // A running request repeats itself; one that outlived the interceptor's wait must restart
        viewModelScope.launch {
            connectionDecisionEventHandler.subscribe { decision ->
                if (decision.retry && !isTokenGenerated && tokenJob?.isActive != true) initSplash()
            }
        }
        // Lifts the sheets by itself once the config changes
        viewModelScope.launch {
            configProvider.updates.collect {
                if (state.value.blocker != null && tokenJob?.isActive != true) initSplash()
            }
        }
        onIntent(SplashIntent.Init)
    }

    override fun onIntent(intent: SplashIntent) {
        when (intent) {
            SplashIntent.Init -> initSplash()
            // The sheet stays up until the config check ends, so a second tap must not start again
            SplashIntent.Retry -> if (tokenJob?.isActive != true) initSplash()
        }
    }

    override fun reduce(currentState: SplashState, event: SplashEvent): SplashState =
        when (event) {
            SplashEvent.Loading -> currentState.copy(isLoading = true)
            SplashEvent.TokenGenerated -> currentState.copy(isLoading = false)
            is SplashEvent.BlockerChanged -> currentState.copy(
                isLoading = event.blocker == null,
                blocker = event.blocker,
            )
        }

    private fun initSplash() {
        tokenJob = viewModelScope.launch {
            sendEvent(SplashEvent.Loading)
            configProvider.awaitInitialFetch(CONFIG_FETCH_TIMEOUT_MILLIS)

            val blocker = resolveBlocker()
            sendEvent(SplashEvent.BlockerChanged(blocker))
            if (blocker != null) return@launch

            startMviSuspend(
                onError = { e ->
                    Timber.e(e, "Failed to generate anonymous token on splash")
                    // The connection sheet is already up and offers its own retry
                    if (e is ConnectionLostException) {
                        sendEvent(SplashEvent.TokenGenerated)
                    } else {
                        sendEvent(SplashEvent.BlockerChanged(SplashBlocker.TokenError(e.errorCode)))
                    }
                },
            ) {
                generateAnonymousTokenUseCase()
                isTokenGenerated = true
                Timber.d("Anonymous token successfully generated on splash")
                sendEvent(SplashEvent.TokenGenerated)
                sendEffect(SplashEffect.NavigateTo(sessionEntryResolver.resolve()))
            }
        }
    }

    // Force update goes first: the user can act on it, and a new version may still see maintenance
    private fun resolveBlocker(): SplashBlocker? {
        val forceUpdate =
            configProvider.getObject(ConfigKey.FORCE_UPDATE_ANDROID, ForceUpdateConfig::class.java)
        if (forceUpdate?.requireForceUpdate == true && BuildConfig.VERSION_CODE < forceUpdate.versionCode) {
            return SplashBlocker.ForceUpdate
        }
        val maintenance = configProvider.getObject(
            ConfigKey.MAINTENANCE_MODE_ANDROID,
            MaintenanceModeConfig::class.java
        )
        return maintenance?.takeIf { it.requireMaintenanceMode }
            ?.let { SplashBlocker.Maintenance(it.maintenanceMessage) }
    }

    private companion object {
        const val CONFIG_FETCH_TIMEOUT_MILLIS = 5000L
    }
}
