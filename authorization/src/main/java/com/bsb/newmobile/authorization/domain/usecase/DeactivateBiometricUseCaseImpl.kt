package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.util.BiometricUtils
import com.bsb.newmobile.core.di.ApplicationScope
import com.bsb.newmobile.shared.domain.usecase.DeactivateBiometricUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

class DeactivateBiometricUseCaseImpl @Inject constructor(
    private val biometricUtils: BiometricUtils,
    private val biometricStorage: BiometricStorage,
    private val disableBiometricUseCase: DisableBiometricUseCase,
    @ApplicationScope private val scope: CoroutineScope,
) : DeactivateBiometricUseCase {

    override suspend fun invoke() {
        biometricStorage.setBiometricActive(false)
        biometricUtils.deleteSigningKey()
        scope.launch { disableOnServer() }
    }

    private suspend fun disableOnServer() {
        try {
            disableBiometricUseCase()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.tag("Biometric").w(e, "Failed to disable biometric on the server")
        }
    }
}
