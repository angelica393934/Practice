package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.util.BiometricUtils
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DeactivateBiometricUseCaseTest {

    private val biometricUtils: BiometricUtils = mockk(relaxed = true)
    private val biometricStorage: BiometricStorage = mockk(relaxed = true)
    private val disableBiometricUseCase: DisableBiometricUseCase = mockk()
    private val useCase = DeactivateBiometricUseCaseImpl(
        biometricUtils,
        biometricStorage,
        disableBiometricUseCase,
        CoroutineScope(UnconfinedTestDispatcher())
    )

    @Test
    fun `when invoked then disables on server and clears local state`() = runTest {
        coEvery { disableBiometricUseCase() } returns BiometricData(biometricEnabled = false)

        useCase()

        coVerify(exactly = 1) { disableBiometricUseCase() }
        coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
        verify(exactly = 1) { biometricUtils.deleteSigningKey() }
    }

    @Test
    fun `given server fails when invoked then still clears local state`() = runTest {
        coEvery { disableBiometricUseCase() } throws RuntimeException("Server error")

        useCase()

        coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
        verify(exactly = 1) { biometricUtils.deleteSigningKey() }
    }
}
