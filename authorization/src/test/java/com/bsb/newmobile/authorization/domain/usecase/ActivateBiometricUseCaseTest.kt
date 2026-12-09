package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.util.BiometricUtils
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class ActivateBiometricUseCaseTest {

    private val biometricUtils: BiometricUtils = mockk()
    private val biometricStorage: BiometricStorage = mockk(relaxed = true)
    private val enableBiometricUseCase: EnableBiometricUseCase = mockk()
    private lateinit var useCase: ActivateBiometricUseCaseImpl

    @Before
    fun setUp() {
        every { biometricUtils.generateSigningPublicKey() } returns "pubKey"
        every { biometricUtils.getBiometricType() } returns "FACE"
        coEvery { enableBiometricUseCase(any(), any(), any()) } returns BiometricData(
            biometricEnabled = true
        )
        useCase =
            ActivateBiometricUseCaseImpl(biometricUtils, biometricStorage, enableBiometricUseCase)
    }

    @Test
    fun `when invoked then registers key with biometric type and activates`() = runTest {
        useCase()

        coVerify(exactly = 1) { enableBiometricUseCase("pubKey", "ES256", "FACE") }
        coVerify(exactly = 1) { biometricStorage.setBiometricActive(true) }
    }

    @Test
    fun `given key generation fails when invoked then does not call api or activate`() {
        every { biometricUtils.generateSigningPublicKey() } returns null

        assertThrows(IllegalStateException::class.java) { runTest { useCase() } }

        coVerify(exactly = 0) { enableBiometricUseCase(any(), any(), any()) }
        coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
    }

    @Test
    fun `given api reports not enabled when invoked then does not activate`() {
        coEvery { enableBiometricUseCase(any(), any(), any()) } returns BiometricData(
            biometricEnabled = false
        )

        assertThrows(IllegalStateException::class.java) { runTest { useCase() } }

        coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
    }

    @Test
    fun `given api fails when invoked then does not activate`() {
        coEvery {
            enableBiometricUseCase(
                any(),
                any(),
                any()
            )
        } throws RuntimeException("Server error")

        assertThrows(RuntimeException::class.java) { runTest { useCase() } }

        coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
    }
}
