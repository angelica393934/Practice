package com.bsb.newmobile.splash.presentation

import com.bsb.newmobile.core.error.ErrorCode
import com.bsb.newmobile.navigation.destination.AppNavKey

sealed interface SplashIntent {
    data object Init : SplashIntent
    data object Retry : SplashIntent
}

sealed interface SplashEvent {
    data object Loading : SplashEvent
    data object TokenGenerated : SplashEvent
    data class BlockerChanged(val blocker: SplashBlocker?) : SplashEvent
}

sealed interface SplashBlocker {
    data object ForceUpdate : SplashBlocker
    data class Maintenance(val message: String) : SplashBlocker
    data class TokenError(val errorCode: ErrorCode) : SplashBlocker
}

data class SplashState(
    val isLoading: Boolean = true,
    val blocker: SplashBlocker? = null,
)

sealed interface SplashEffect {
    data class NavigateTo(val destination: AppNavKey) : SplashEffect
}
