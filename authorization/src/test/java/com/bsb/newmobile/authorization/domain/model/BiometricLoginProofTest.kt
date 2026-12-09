package com.bsb.newmobile.authorization.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.OffsetDateTime

class BiometricLoginProofTest {

    @Test
    fun `when building signed message then joins fields with pipes and purpose`() {
        val message = BiometricLoginProof.signedMessage(
            deviceId = "C8AADF2F-432E-4F4A-AF09-6FAD5BFFFDDE",
            timestamp = "2026-10-31T09:03:20+07:00",
            nonce = "bfc260209facfef3a1b2c3d4e5f60718"
        )

        assertEquals(
            "C8AADF2F-432E-4F4A-AF09-6FAD5BFFFDDE|2026-10-31T09:03:20+07:00|" +
                    "bfc260209facfef3a1b2c3d4e5f60718|BIOMETRIC_LOGIN",
            message
        )
    }

    @Test
    fun `when formatting timestamp then uses second precision with numeric offset`() {
        val dateTime = OffsetDateTime.parse("2026-10-31T09:03:20.123456+07:00")

        assertEquals("2026-10-31T09:03:20+07:00", BiometricLoginProof.formatTimestamp(dateTime))
    }

    @Test
    fun `given utc offset when formatting timestamp then keeps numeric offset`() {
        val dateTime = OffsetDateTime.parse("2026-10-31T02:03:20Z")

        assertEquals("2026-10-31T02:03:20+00:00", BiometricLoginProof.formatTimestamp(dateTime))
    }
}
