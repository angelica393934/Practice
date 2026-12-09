package com.bsb.newmobile.authorization.util

import android.content.Context
import com.bsb.newmobile.authorization.domain.model.BiometricAvailability
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import org.junit.Assert.assertEquals
import org.junit.Test

class BiometricUtilsTest {

    private val context: Context = mockk(relaxed = true)
    private val biometricUtils = spyk(BiometricUtils(context))

    @Test
    fun `given fingerprint available when getBiometricType then returns FINGERPRINT`() {
        every { biometricUtils.checkBiometricAvailability() } returns BiometricAvailability.USE_FINGERPRINT

        assertEquals("FINGERPRINT", biometricUtils.getBiometricType())
    }

    @Test
    fun `given face available when getBiometricType then returns FACE`() {
        every { biometricUtils.checkBiometricAvailability() } returns BiometricAvailability.USE_FACE

        assertEquals("FACE", biometricUtils.getBiometricType())
    }

    @Test
    fun `given no known biometric when getBiometricType then returns BIOMETRIC`() {
        every { biometricUtils.checkBiometricAvailability() } returns BiometricAvailability.NOT_AVAILABLE

        assertEquals("BIOMETRIC", biometricUtils.getBiometricType())
    }
}
