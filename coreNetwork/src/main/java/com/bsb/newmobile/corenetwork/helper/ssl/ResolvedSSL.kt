package com.bsb.newmobile.corenetwork.helper.ssl

import com.bsb.newmobile.core.model.DynamicSSL
import okio.ByteString
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.decodeHex
import timber.log.Timber
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private const val PIN_PREFIX = "sha256/"
private const val SHA_256_BYTE_SIZE = 32
private val UPDATED_AT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

internal class ResolvedSSL(
    val config: DynamicSSL,
    val updatedAt: Instant,
    val pinner: DynamicCertificatePinner?,
)

/**
 * Returns null for a config that must not be applied. One bad entry rejects the whole config,
 * because dropping it would silently leave that domain unpinned.
 */
internal fun DynamicSSL.resolveOrNull(): ResolvedSSL? = runCatching {
    ResolvedSSL(
        config = this,
        updatedAt = parseUpdatedAt(lastUpdatedAt),
        pinner = toCertificatePinnerOrNull(),
    )
}.onFailure { Timber.w(it, "Ignoring invalid SSL pinning config") }.getOrNull()

/** Accepts `2026-11-01 13:00:00`, read as UTC, and ISO instants like `2026-11-01T13:00:00Z`. */
internal fun parseUpdatedAt(value: String): Instant = try {
    LocalDateTime.parse(value, UPDATED_AT_FORMAT).toInstant(ZoneOffset.UTC)
} catch (_: DateTimeParseException) {
    Instant.parse(value)
}

private fun DynamicSSL.toCertificatePinnerOrNull(): DynamicCertificatePinner? {
    if (pairs.isEmpty()) return null
    val pins = pairs.flatMap { pair ->
        require(pair.fingerprints.isNotEmpty()) { "${pair.domain} has no fingerprints" }
        val host = normalizeHost(pair.domain)
        pair.fingerprints.map { pin ->
            host to requireNotNull(decodePinOrNull(pin)) { "${pair.domain} has an invalid fingerprint" }
        }
    }
    return DynamicCertificatePinner(
        pins.groupBy({ it.first }, { it.second }).mapValues { it.value.toSet() })
}

/** Accepts `sha256/<base64>` and hex with or without colons, like `8F0C...` or `8F:0C:...`. */
private fun decodePinOrNull(pin: String): ByteString? {
    val hash = if (pin.startsWith(PIN_PREFIX)) {
        pin.removePrefix(PIN_PREFIX).decodeBase64()
    } else {
        runCatching { pin.replace(":", "").decodeHex() }.getOrNull()
    }
    return hash?.takeIf { it.size == SHA_256_BYTE_SIZE }
}

/** Accepts `https://host/path`, `://host` and `host`, as OkHttp only takes a plain host. */
internal fun normalizeHost(domain: String): String {
    val host =
        domain.trim().substringAfter("://").substringBefore("/").substringBefore(":").lowercase()
    require(host.isNotEmpty()) { "Domain is empty" }
    return host
}
