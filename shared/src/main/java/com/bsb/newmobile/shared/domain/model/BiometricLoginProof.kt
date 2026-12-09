package com.bsb.newmobile.shared.domain.model

import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class BiometricLoginProof(
    val timestamp: String,
    val nonce: String,
    val signature: String
) {
    companion object {
        private const val SIGNED_MESSAGE_PURPOSE = "BIOMETRIC_LOGIN"
        private val TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx", Locale.ROOT)

        fun formatTimestamp(dateTime: OffsetDateTime): String =
            TIMESTAMP_FORMATTER.format(dateTime)

        fun signedMessage(deviceId: String, timestamp: String, nonce: String): String =
            "$deviceId|$timestamp|$nonce|$SIGNED_MESSAGE_PURPOSE"
    }
}
