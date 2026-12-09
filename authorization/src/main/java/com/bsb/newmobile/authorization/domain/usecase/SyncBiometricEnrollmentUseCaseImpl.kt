package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.util.BiometricUtils
import com.bsb.newmobile.shared.domain.usecase.SyncBiometricEnrollmentUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SyncBiometricEnrollmentUseCaseImpl @Inject constructor(
    private val biometricUtils: BiometricUtils,
    private val biometricStorage: BiometricStorage,
) : SyncBiometricEnrollmentUseCase {

    override suspend fun invoke(forceDisable: Boolean): Boolean {
        if (!biometricStorage.isBiometricActive.first()) return false
        if (!forceDisable && !biometricUtils.isSigningKeyInvalidated()) return false

        biometricStorage.setBiometricActive(false)
        biometricUtils.deleteSigningKey()
        return true
    }
}
