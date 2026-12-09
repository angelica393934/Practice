package com.bsb.newmobile.corenetwork.helper.ssl

import okio.ByteString
import okio.ByteString.Companion.toByteString
import java.security.cert.Certificate
import javax.net.ssl.SSLPeerUnverifiedException

/**
 * Replaces OkHttp's CertificatePinner, which only compares public key hashes. The config is shared
 * with iOS, whose fingerprints may be the SHA-256 of the whole certificate, so a pin may match
 * either hash. Host patterns follow CertificatePinner: `host`, `*.host` and `**.host`.
 */
class DynamicCertificatePinner internal constructor(
    private val pinsByHost: Map<String, Set<ByteString>>,
) {
    init {
        pinsByHost.keys.forEach { pattern ->
            require('*' !in pattern.removePrefix("**.").removePrefix("*.")) {
                "Invalid host pattern: $pattern"
            }
        }
    }

    fun check(hostname: String, peerCertificates: List<Certificate>) {
        val pins = pinsByHost.filterKeys { matches(it, hostname) }.values.flatten().toSet()
        if (pins.isEmpty()) return

        val matched = peerCertificates.any { certificate ->
            certificate.publicKey.encoded.toByteString().sha256() in pins ||
                    certificate.encoded.toByteString().sha256() in pins
        }
        if (!matched) throw SSLPeerUnverifiedException("Certificate pinning failure for $hostname")
    }

    private fun matches(pattern: String, hostname: String): Boolean = when {
        pattern.startsWith("**.") -> {
            val suffix = pattern.removePrefix("**.")
            hostname == suffix || hostname.endsWith(".$suffix")
        }

        pattern.startsWith("*.") -> {
            val suffix = ".${pattern.removePrefix("*.")}"
            val label = hostname.removeSuffix(suffix)
            hostname.endsWith(suffix) && label.isNotEmpty() && '.' !in label
        }

        else -> pattern == hostname
    }
}
