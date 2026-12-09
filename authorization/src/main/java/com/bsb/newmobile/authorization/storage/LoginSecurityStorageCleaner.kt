package com.bsb.newmobile.authorization.storage

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dev-only helper that resets login PIN, biometric and the biometric setup sheet flag,
 * so the login flow can be retested without reinstalling the app. Activation is kept.
 */
@Singleton
class LoginSecurityStorageCleaner @Inject constructor(
    private val biometricStorage: BiometricStorage,
    private val loginPinStorage: LoginPinStorage,
    private val rememberedUserStorage: RememberedUserStorage,
) {
    suspend fun clear() {
        loginPinStorage.setLoginPinActive(false)
        biometricStorage.setBiometricActive(false)
        biometricStorage.setSetupSheetShown(false)
        rememberedUserStorage.clear()
    }
}
