package com.bsb.newmobile.corenetwork.utils

import com.bsb.newmobile.core.exceptions.CertificatePinningException
import com.bsb.newmobile.core.exceptions.MalformedResponseException
import com.bsb.newmobile.core.exceptions.NetworkException
import com.bsb.newmobile.core.exceptions.NonJsonResponseException
import com.bsb.newmobile.core.exceptions.SecureConnectionException
import com.bsb.newmobile.corenetwork.interceptor.NonJsonResponseIOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException

class SafeApiCallTest {

    private suspend fun failureOf(error: Throwable): Throwable? =
        runCatching { safeApiCall<Unit> { throw error } }.exceptionOrNull()

    @Test
    fun `given non JSON response when safeApiCall then throws NonJsonResponseException with status`() =
        runTest {
            // When
            val thrown = failureOf(NonJsonResponseIOException(200))

            // Then
            assertTrue(thrown is NonJsonResponseException)
            assertEquals(200, (thrown as NonJsonResponseException).httpStatusCode)
        }

    @Test
    fun `given SSL handshake failure when safeApiCall then throws SecureConnectionException`() =
        runTest {
            // When
            val thrown = failureOf(SSLHandshakeException("handshake"))

            // Then
            assertTrue(thrown is SecureConnectionException)
        }

    @Test
    fun `given pin mismatch when safeApiCall then throws CertificatePinningException`() =
        runTest {
            // When
            val thrown = failureOf(SSLPeerUnverifiedException("pin"))

            // Then
            assertTrue(thrown is CertificatePinningException)
        }

    @Test
    fun `given unparsable body when safeApiCall then throws MalformedResponseException`() =
        runTest {
            // When
            val thrown = failureOf(SerializationException("bad json"))

            // Then
            assertTrue(thrown is MalformedResponseException)
        }

    @Test
    fun `given other IO failure when safeApiCall then throws NetworkException`() = runTest {
        // When
        val thrown = failureOf(IOException("reset"))

        // Then
        assertEquals(NetworkException::class, thrown!!::class)
    }
}
