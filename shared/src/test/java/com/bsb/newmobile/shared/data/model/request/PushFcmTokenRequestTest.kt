package com.bsb.newmobile.shared.data.model.request

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PushFcmTokenRequestTest {

    private val json = Json { encodeDefaults = false }

    @Test
    fun `when PushFcmTokenRequest serialized with encodeDefaults false then body contains platform and permissionGranted`() {
        // Given
        val request = PushFcmTokenRequest(
            pushToken = "sample_push_token_123",
            platform = "ANDROID",
            permissionGranted = true,
        )

        // When
        val body = json.encodeToString(PushFcmTokenRequest.serializer(), request)

        // Then
        val expected = """{"pushToken":"sample_push_token_123","platform":"ANDROID","permissionGranted":true}"""
        assertEquals(expected, body)
    }
}
