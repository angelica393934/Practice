package com.bsb.newmobile.corenetwork.helper.ssl

import com.bsb.newmobile.core.model.DynamicSSL
import com.bsb.newmobile.core.model.PairItem
import okhttp3.tls.HeldCertificate
import okio.ByteString
import okio.ByteString.Companion.toByteString
import org.junit.Assert.assertThrows
import org.junit.Test
import java.security.cert.Certificate
import javax.net.ssl.SSLPeerUnverifiedException

class DynamicCertificatePinnerTest {

    private val certificate: Certificate =
        HeldCertificate.Builder().commonName("example.com").build().certificate
    private val otherCertificate: Certificate =
        HeldCertificate.Builder().commonName("other.com").build().certificate

    private val publicKeyHash = certificate.publicKey.encoded.toByteString().sha256()
    private val certificateHash = certificate.encoded.toByteString().sha256()

    private fun pinnerFor(host: String, hash: ByteString) =
        DynamicCertificatePinner(mapOf(host to setOf(hash)))

    private fun pinnerFromConfig(pin: String) = DynamicSSL(
        "2026-11-02 19:00:00",
        listOf(PairItem("example.com", listOf(pin))),
    ).resolveOrNull()?.pinner!!

    @Test
    fun `given hex certificate fingerprint from config when check then passes`() {
        pinnerFromConfig(certificateHash.hex().uppercase())
            .check("example.com", listOf(certificate))
    }

    @Test
    fun `given hex public key hash from config when check then passes`() {
        pinnerFromConfig(publicKeyHash.hex()).check("example.com", listOf(certificate))
    }

    @Test
    fun `given base64 public key pin from config when check then passes`() {
        pinnerFromConfig("sha256/${publicKeyHash.base64()}")
            .check("example.com", listOf(certificate))
    }

    @Test
    fun `given pin on a later certificate in the chain when check then passes`() {
        pinnerFor("example.com", certificateHash)
            .check("example.com", listOf(otherCertificate, certificate))
    }

    @Test
    fun `given other certificate when check then throws`() {
        val pinner = pinnerFromConfig(certificateHash.hex())

        assertThrows(SSLPeerUnverifiedException::class.java) {
            pinner.check("example.com", listOf(otherCertificate))
        }
    }

    @Test
    fun `given host without pins when check then passes`() {
        pinnerFor("example.com", certificateHash).check("other.com", listOf(otherCertificate))
    }

    @Test
    fun `given single wildcard when check then covers one label only`() {
        val pinner = pinnerFor("*.example.com", certificateHash)

        assertThrows(SSLPeerUnverifiedException::class.java) {
            pinner.check("api.example.com", listOf(otherCertificate))
        }
        pinner.check("a.api.example.com", listOf(otherCertificate))
        pinner.check("example.com", listOf(otherCertificate))
    }

    @Test
    fun `given double wildcard when check then covers the domain and all subdomains`() {
        val pinner = pinnerFor("**.example.com", certificateHash)

        listOf("example.com", "api.example.com", "a.api.example.com").forEach { host ->
            assertThrows(SSLPeerUnverifiedException::class.java) {
                pinner.check(host, listOf(otherCertificate))
            }
        }
        pinner.check("notexample.com", listOf(otherCertificate))
    }
}
