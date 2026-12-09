package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.util.BiometricUtils
import com.bsb.newmobile.shared.domain.usecase.ActivateBiometricUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ActivateBiometricUseCaseImpl @Inject constructor(
    private val biometricUtils: BiometricUtils,
    private val biometricStorage: BiometricStorage,
    private val enableBiometricUseCase: EnableBiometricUseCase,
) : ActivateBiometricUseCase {

    private companion object {
        const val KEY_ALGORITHM = "ES256"
        const val ACTIVATION_FAILED_MESSAGE = "Gagal mengaktifkan biometrik"
    }

    override suspend fun invoke() {
        val publicKey =
            withContext(Dispatchers.Default) { biometricUtils.generateSigningPublicKey() }
                ?: throw IllegalStateException(ACTIVATION_FAILED_MESSAGE)

        val result =
            enableBiometricUseCase(publicKey, KEY_ALGORITHM, biometricUtils.getBiometricType())
        if (!result.biometricEnabled) throw IllegalStateException(ACTIVATION_FAILED_MESSAGE)

        biometricStorage.setBiometricActive(true)
    }
}
