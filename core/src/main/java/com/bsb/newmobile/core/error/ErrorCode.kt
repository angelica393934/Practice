package com.bsb.newmobile.core.error

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.exceptions.CertificatePinningException
import com.bsb.newmobile.core.exceptions.NetworkException
import com.bsb.newmobile.core.exceptions.NonJsonResponseException
import com.bsb.newmobile.core.exceptions.SecureConnectionException
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.MissingFieldException
import kotlinx.serialization.SerializationException
import java.io.IOException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLPeerUnverifiedException

/**
 * Codes shown to the user with a generic error, so a report can be traced back to the failure
 * without exposing technical details. Shared with iOS: never change an existing code.
 */
enum class ErrorCode(val code: Int) {
    SERVER_ERROR(1500),
    BAD_GATEWAY(1502),
    SERVICE_UNAVAILABLE(1503),
    GATEWAY_TIMEOUT(1504),
    PARSING(2001),
    MISSING_FIELD(2002),
    NON_JSON(2003),
    INTERNAL_EXCEPTION(3001),
    IO_EXCEPTION(3002),
    INTEGRATION(4001),
    SSL_PIN_MISMATCH(5001),
    SSL_HANDSHAKE(5002),
    UNCLASSIFIED(9000);

    val label: String get() = "$PREFIX-$code"

    val isSsl: Boolean get() = this == SSL_PIN_MISMATCH || this == SSL_HANDSHAKE

    private companion object {
        const val PREFIX = "BSB"
    }
}

private const val INTEGRATION_ERROR_CODE = "E_INT_1"
private const val MAX_CAUSE_DEPTH = 8

/** SSL goes first: an [SSLException] is also an [IOException]. */
@OptIn(ExperimentalSerializationApi::class)
val Throwable.errorCode: ErrorCode
    get() {
        val causes = generateSequence(this) { it.cause }.take(MAX_CAUSE_DEPTH + 1).toList()
        return when {
            causes.any { it is CertificatePinningException || it is SSLPeerUnverifiedException } ->
                ErrorCode.SSL_PIN_MISMATCH

            causes.any { it is SecureConnectionException || it is SSLException } -> ErrorCode.SSL_HANDSHAKE
            this is ApiException -> apiErrorCode
            this is NonJsonResponseException -> ErrorCode.NON_JSON
            causes.any { it is MissingFieldException } -> ErrorCode.MISSING_FIELD
            causes.any { it is SerializationException } -> ErrorCode.PARSING
            this is NetworkException || this is IOException -> ErrorCode.IO_EXCEPTION
            else -> ErrorCode.INTERNAL_EXCEPTION
        }
    }

private val ApiException.apiErrorCode: ErrorCode
    get() = when {
        code.equals(INTEGRATION_ERROR_CODE, ignoreCase = true) -> ErrorCode.INTEGRATION
        httpStatusCode == 502 -> ErrorCode.BAD_GATEWAY
        httpStatusCode == 503 -> ErrorCode.SERVICE_UNAVAILABLE
        httpStatusCode == 504 -> ErrorCode.GATEWAY_TIMEOUT
        httpStatusCode in 500..599 -> ErrorCode.SERVER_ERROR
        else -> ErrorCode.UNCLASSIFIED
    }
