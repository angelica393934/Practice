package com.bsb.newmobile.authorization.navigation

import com.bsb.newmobile.authorization.storage.ActivationStorage
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.shared.domain.usecase.SyncBiometricEnrollmentUseCase
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.LoginPinVerificationDestination
import com.bsb.newmobile.navigation.destination.OnboardingDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Decides where an unauthenticated session starts, based on the device's activation and login
 * security setup. Shared by the splash screen and session expiry so both land on the same screen.
 */
class SessionEntryResolver @Inject constructor(
    private val biometricStorage: BiometricStorage,
    private val loginPinStorage: LoginPinStorage,
    private val activationStorage: ActivationStorage,
    private val syncBiometricEnrollmentUseCase: SyncBiometricEnrollmentUseCase
) {
    suspend fun resolve(): AppNavKey {
        syncBiometricEnrollmentUseCase()
        return when {
            biometricStorage.isBiometricActive.first() -> WelcomeDestination(autoTriggerBiometric = true)
            loginPinStorage.isLoginPinActive.first() -> LoginPinVerificationDestination
            activationStorage.isActivated.first() -> LoginDestination
            activationStorage.isWelcomeReached.first() -> WelcomeDestination()
            else -> OnboardingDestination
        }
    }

    suspend fun isActivated(): Boolean = activationStorage.isActivated.first()
}
