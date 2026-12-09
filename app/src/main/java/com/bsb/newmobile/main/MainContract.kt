package com.bsb.newmobile.main

import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.security.SecurityThreat

/** Dialogs App shows over every screen. Declaration order is the priority when several are open. */
enum class MainDialog {
    SESSION_EXPIRED,
    CONNECTION_LOST,
}

data class MainState(
    val pendingDeepLink: List<AppNavKey>? = null,
    // Several can be open at once, a covered one shows after the one above it closes
    val dialogs: Set<MainDialog> = emptySet(),
    // Set once a RASP threat is detected, never cleared: the app can only be closed
    val securityThreat: SecurityThreat? = null,
) {
    // The security sheet takes over, no other dialog may cover it
    val visibleDialog: MainDialog?
        get() = MainDialog.entries.firstOrNull { it in dialogs }.takeIf { securityThreat == null }

    // Held back during session expiry: Home is still in the stack, but the session is gone
    val openableDeepLink: List<AppNavKey>?
        get() = pendingDeepLink.takeUnless { MainDialog.SESSION_EXPIRED in dialogs }
}

sealed interface MainIntent {
    data class DeepLinkReceived(
        val request: DeepLinkRequest,
        val isFromNotification: Boolean = false,
    ) : MainIntent
    data object DeepLinkConsumed : MainIntent
    data object SessionEnded : MainIntent
    data object SessionExpiredConfirmed : MainIntent
    data object SessionEntryOpened : MainIntent
    data object ConnectionLostDismissed : MainIntent
    data object ConnectionRetryRequested : MainIntent
    data class LoggedInChanged(val isLoggedIn: Boolean) : MainIntent
    data object UserInteracted : MainIntent
    data object AppResumed : MainIntent
    data object BiometricKeyFailed : MainIntent
    data object BiometricLockedOut : MainIntent
    data class SecurityThreatDetected(val threat: SecurityThreat) : MainIntent
}

sealed interface MainEvent {
    data class DeepLinkAccepted(val keys: List<AppNavKey>) : MainEvent
    data object DeepLinkCleared : MainEvent
    data object SessionExpired : MainEvent
    data object SessionExpiredCleared : MainEvent
    data object ConnectionLost : MainEvent
    data object ConnectionLostCleared : MainEvent
    data class SecurityThreatDetected(val threat: SecurityThreat) : MainEvent
}

sealed interface MainEffect {
    data class NavigateToSessionEntry(val destination: AppNavKey) : MainEffect
    data object ShowBiometricDisabled : MainEffect
}
