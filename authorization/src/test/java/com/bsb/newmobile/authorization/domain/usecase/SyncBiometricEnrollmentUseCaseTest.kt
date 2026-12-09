package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.util.BiometricUtils
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SyncBiometricEnrollmentUseCaseTest {

    private val biometricUtils: BiometricUtils = mockk(relaxed = true)
    private val biometricStorage: BiometricStorage = mockk(relaxed = true)
    private val useCase = SyncBiometricEnrollmentUseCaseImpl(biometricUtils, biometricStorage)

    @Before
    fun setUp() {
        every { biometricStorage.isBiometricActive } returns flowOf(true)
        every { biometricUtils.isSigningKeyInvalidated() } returns true
    }

    @Test
    fun `given valid key when invoked then keeps biometric active`() = runTest {
        every { biometricUtils.isSigningKeyInvalidated() } returns false

        assertFalse(useCase())

        coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
    }

    @Test
    fun `given biometric inactive when forced then does nothing`() = runTest {
        every { biometricStorage.isBiometricActive } returns flowOf(false)

        assertFalse(useCase(forceDisable = true))

        verify(exactly = 0) { biometricUtils.deleteSigningKey() }
    }

    @Test
    fun `given invalidated key when invoked then clears flag and key`() = runTest {
        assertTrue(useCase())

        coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
        verify(exactly = 1) { biometricUtils.deleteSigningKey() }
    }

    @Test
    fun `given valid key when forced then disables`() = runTest {
        every { biometricUtils.isSigningKeyInvalidated() } returns false

        assertTrue(useCase(forceDisable = true))

        coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
    }
}
