package com.bsb.newmobile.authorization.data.model.request

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CreateMpinRequestTest {

    private val json = Json { encodeDefaults = false }

    @Test
    fun `when CreateMpinRequest serialized then body contains mpin and device key`() {
        // Given
        val request = CreateMpinRequest(mpin = "135790", deviceKey = DeviceKeyRequest.Default)

        // When
        val body = json.encodeToString(CreateMpinRequest.serializer(), request)

        // Then
        val expected = """{"mpin":"135790","deviceKey":{"publicKey":"MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE+J6OsLmV7wuUrzYJf4ok0kMBdfg7mNM3lajGvMbrCJXZADZ1aFqvqDQ2dhac8uTW7TXTCa4VMnwOp+2JWCcnwQ==","keyAlgorithm":"ES256"}}"""
        assertEquals(expected, body)
    }
}
