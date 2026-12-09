package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.analytics.Analytics
import com.bsb.newmobile.corenetwork.helper.ssl.DynamicCertificatePinner
import com.bsb.newmobile.corenetwork.helper.ssl.DynamicSSLProvider
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.Connection
import okhttp3.Handshake
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.tls.HeldCertificate
import okio.ByteString.Companion.toByteString
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test
import javax.net.ssl.SSLPeerUnverifiedException

class DynamicPinningInterceptorTest {

    private val serverCertificate =
        HeldCertificate.Builder().commonName("example.com").build().certificate
    private val otherCertificate =
        HeldCertificate.Builder().commonName("other.com").build().certificate

    private val handshake: Handshake = mockk {
        every { peerCertificates } returns listOf(serverCertificate)
    }
    private val connection: Connection = mockk {
        every { handshake() } returns handshake
    }
    private val response: Response = mockk()
    private val chain: Interceptor.Chain = mockk {
        every { request() } returns Request.Builder().url("https://example.com").build()
        every { connection() } returns connection
        every { proceed(any()) } returns response
    }
    private val provider: DynamicSSLProvider = mockk()
    private val analytics: Analytics = mockk(relaxed = true)
    private val interceptor = DynamicPinningInterceptor(provider, analytics)

    private fun pinnerFor(host: String, certificate: java.security.cert.Certificate) =
        DynamicCertificatePinner(
            mapOf(host to setOf(certificate.publicKey.encoded.toByteString().sha256()))
        )

    @Test
    fun `given matching pin when intercept then proceeds`() {
        every { provider.getCertificatePinnerSync() } returns pinnerFor(
            "example.com",
            serverCertificate
        )

        assertSame(response, interceptor.intercept(chain))
    }

    @Test
    fun `given wrong pin when intercept then blocks before sending the request`() {
        every { provider.getCertificatePinnerSync() } returns pinnerFor(
            "example.com",
            otherCertificate
        )

        assertThrows(SSLPeerUnverifiedException::class.java) { interceptor.intercept(chain) }

        verify(exactly = 0) { chain.proceed(any()) }
        verify { analytics.trackNonFatalException(any<SSLPeerUnverifiedException>(), any(), any()) }
    }

    @Test
    fun `given host without pins when intercept then proceeds`() {
        every { provider.getCertificatePinnerSync() } returns pinnerFor(
            "other.com",
            otherCertificate
        )

        assertSame(response, interceptor.intercept(chain))
    }

    @Test
    fun `given pinning disabled when intercept then proceeds`() {
        every { provider.getCertificatePinnerSync() } returns null

        assertSame(response, interceptor.intercept(chain))
    }
}
