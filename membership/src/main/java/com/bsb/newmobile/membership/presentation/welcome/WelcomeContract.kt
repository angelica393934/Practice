package com.bsb.newmobile.membership.presentation.welcome

import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.core.error.GeneralError

sealed interface WelcomeIntent {
    data object Init : WelcomeIntent
    data object OnStartClick : WelcomeIntent
    data class OnBiometricAuthSuccess(val proof: BiometricLoginProof) : WelcomeIntent
    data object OnDevResetClick : WelcomeIntent
    data object DismissGeneralError : WelcomeIntent
}

sealed interface WelcomeEvent {
    data object WelcomeReached : WelcomeEvent
    data class ActivatedChanged(val isActivated: Boolean) : WelcomeEvent
    data class BiometricActiveChanged(val isActive: Boolean) : WelcomeEvent
    data class BiometricLoginLoadingChanged(val isLoading: Boolean) : WelcomeEvent
    data class GeneralErrorChanged(val error: GeneralError<Unit>?) : WelcomeEvent
}

data class WelcomeState(
    val isWelcomeReached: Boolean = false,
    val isActivated: Boolean = false,
    val isBiometricActive: Boolean = false,
    val isBiometricLoginLoading: Boolean = false,
    // Its retry asks for the fingerprint again, since a login proof cannot be reused
    val generalError: GeneralError<Unit>? = null,
)

sealed interface WelcomeEffect {
    data object NavigateToActivation : WelcomeEffect
    data object NavigateToLogin : WelcomeEffect
    data object NavigateToHome : WelcomeEffect
    data object NavigateToSplash : WelcomeEffect
    data class ShowToast(val message: String) : WelcomeEffect
}
