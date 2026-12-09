package com.bsb.newmobile.authorization.data.model.request

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class EnableBiometricRequestTest {

    @Test
    fun `when serialized then matches the activate biometric contract`() {
        val request = EnableBiometricRequest(
            publicKey = "pubKey",
            keyAlgorithm = "ES256",
            biometricType = "FACE"
        )

        val expected =
            """{"publicKey":"pubKey","keyAlgorithm":"ES256","biometricType":"FACE"}"""
        assertEquals(expected, Json { encodeDefaults = false }.encodeToString(request))
    }
}
