package com.bsb.newmobile.core.error

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.exceptions.CertificatePinningException
import com.bsb.newmobile.core.exceptions.HostResolutionException
import com.bsb.newmobile.core.exceptions.MalformedResponseException
import com.bsb.newmobile.core.exceptions.NetworkException
import com.bsb.newmobile.core.exceptions.NonJsonResponseException
import com.bsb.newmobile.core.exceptions.SecureConnectionException
import com.bsb.newmobile.core.exceptions.TimeoutException
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.MissingFieldException
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException

class ErrorCodeTest {

    @Test
    fun `given server statuses when errorCode then maps each to its own code`() {
        assertEquals(ErrorCode.SERVER_ERROR, ApiException(httpStatusCode = 500).errorCode)
        assertEquals(ErrorCode.BAD_GATEWAY, ApiException(httpStatusCode = 502).errorCode)
        assertEquals(ErrorCode.SERVICE_UNAVAILABLE, ApiException(httpStatusCode = 503).errorCode)
        assertEquals(ErrorCode.GATEWAY_TIMEOUT, ApiException(httpStatusCode = 504).errorCode)
        assertEquals(ErrorCode.SERVER_ERROR, ApiException(httpStatusCode = 501).errorCode)
    }

    @Test
    fun `given integration code when errorCode then is INTEGRATION whatever the status`() {
        assertEquals(
            ErrorCode.INTEGRATION,
            ApiException(httpStatusCode = 500, code = "E_INT_1").errorCode
        )
    }

    @Test
    fun `given client API error when errorCode then is UNCLASSIFIED`() {
        assertEquals(
            ErrorCode.UNCLASSIFIED,
            ApiException(httpStatusCode = 401, code = "E_AUTH_4").errorCode
        )
    }

    @OptIn(ExperimentalSerializationApi::class)
    @Test
    fun `given parsing failures when errorCode then splits missing field from other parsing`() {
        val missingField = MissingFieldException("id", "Model")
        assertEquals(ErrorCode.MISSING_FIELD, MalformedResponseException(missingField).errorCode)
        assertEquals(
            ErrorCode.PARSING,
            MalformedResponseException(SerializationException()).errorCode
        )
        assertEquals(ErrorCode.PARSING, SerializationException().errorCode)
        assertEquals(ErrorCode.NON_JSON, NonJsonResponseException(httpStatusCode = 200).errorCode)
    }

    @Test
    fun `given SSL failures when errorCode then finds them through the causes`() {
        assertEquals(
            ErrorCode.SSL_PIN_MISMATCH,
            CertificatePinningException(cause = null).errorCode
        )
        assertEquals(ErrorCode.SSL_HANDSHAKE, SecureConnectionException(cause = null).errorCode)
        assertEquals(
            ErrorCode.SSL_PIN_MISMATCH,
            IOException(SSLPeerUnverifiedException("pin")).errorCode
        )
        assertEquals(
            ErrorCode.SSL_HANDSHAKE,
            NetworkException(SSLHandshakeException("tls")).errorCode
        )
    }

    @Test
    fun `given IO failures when errorCode then is IO_EXCEPTION`() {
        assertEquals(ErrorCode.IO_EXCEPTION, HostResolutionException(cause = null).errorCode)
        assertEquals(ErrorCode.IO_EXCEPTION, TimeoutException(cause = null).errorCode)
        assertEquals(ErrorCode.IO_EXCEPTION, IOException().errorCode)
    }

    @Test
    fun `given non network error when errorCode then is INTERNAL_EXCEPTION`() {
        assertEquals(ErrorCode.INTERNAL_EXCEPTION, IllegalStateException().errorCode)
    }

    @Test
    fun `given codes when label then are prefixed and only SSL ones are isSsl`() {
        assertEquals("BSB-2003", ErrorCode.NON_JSON.label)
        assertTrue(ErrorCode.SSL_PIN_MISMATCH.isSsl)
        assertTrue(ErrorCode.SSL_HANDSHAKE.isSsl)
        assertFalse(ErrorCode.IO_EXCEPTION.isSsl)
    }

    // The codes are shared with iOS, so a change here must be made there too
    @Test
    fun `given all codes when compared then match the shared table`() {
        assertEquals(
            listOf(1500, 1502, 1503, 1504, 2001, 2002, 2003, 3001, 3002, 4001, 5001, 5002, 9000),
            ErrorCode.entries.map { it.code },
        )
    }
}
