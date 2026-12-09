package com.bsb.newmobile.corenetwork.helper.ssl

import com.bsb.newmobile.core.model.DynamicSSL
import com.bsb.newmobile.core.model.PairItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ResolvedSSLTest {

    private val validPin = "sha256/" + "A".repeat(43) + "="

    private fun config(
        lastUpdatedAt: String = "2026-11-01T11:29:00Z",
        pairs: List<PairItem> = listOf(PairItem("example.com", listOf(validPin))),
    ) = DynamicSSL(lastUpdatedAt, pairs)

    @Test
    fun `given valid config when resolve then builds pinner`() {
        assertNotNull(config().resolveOrNull()?.pinner)
    }

    @Test
    fun `given default config date format when resolve then read as UTC`() {
        val resolved = config(lastUpdatedAt = "2026-11-01 13:00:00").resolveOrNull()

        assertEquals(java.time.Instant.parse("2026-11-01T13:00:00Z"), resolved?.updatedAt)
    }

    @Test
    fun `given config with no pairs when resolve then accepted without pinner`() {
        val resolved = config(pairs = emptyList()).resolveOrNull()

        assertNotNull(resolved)
        assertNull(resolved?.pinner)
    }

    @Test
    fun `given pin that is not 32 bytes when resolve then rejected`() {
        val pairs = listOf(PairItem("example.com", listOf("sha256/k2v657Wn7LKR6RVS673c=")))

        assertNull(config(pairs = pairs).resolveOrNull())
    }

    @Test
    fun `given pin without sha256 prefix when resolve then rejected`() {
        val pairs = listOf(PairItem("example.com", listOf("A".repeat(43) + "=")))

        assertNull(config(pairs = pairs).resolveOrNull())
    }

    @Test
    fun `given hex fingerprint when resolve then builds pinner`() {
        val pairs = listOf(PairItem("example.com", listOf("8F".repeat(32))))

        assertNotNull(config(pairs = pairs).resolveOrNull()?.pinner)
    }

    @Test
    fun `given lowercase hex fingerprint with colons when resolve then builds pinner`() {
        val pairs = listOf(PairItem("example.com", listOf(List(32) { "8f" }.joinToString(":"))))

        assertNotNull(config(pairs = pairs).resolveOrNull()?.pinner)
    }

    @Test
    fun `given hex fingerprint that is not 32 bytes when resolve then rejected`() {
        val pairs = listOf(PairItem("example.com", listOf("8F".repeat(31))))

        assertNull(config(pairs = pairs).resolveOrNull())
    }

    @Test
    fun `given wildcard in the middle of a domain when resolve then rejected`() {
        val pairs = listOf(PairItem("api.*.example.com", listOf(validPin)))

        assertNull(config(pairs = pairs).resolveOrNull())
    }

    @Test
    fun `given one bad pair among valid pairs when resolve then whole config rejected`() {
        val pairs = listOf(
            PairItem("example.com", listOf(validPin)),
            PairItem("other.com", emptyList()),
        )

        assertNull(config(pairs = pairs).resolveOrNull())
    }

    @Test
    fun `given invalid timestamp when resolve then rejected`() {
        assertNull(config(lastUpdatedAt = "yesterday").resolveOrNull())
    }

    @Test
    fun `given domain formats when normalizeHost then returns plain host`() {
        assertEquals("example.com", normalizeHost("://example.com"))
        assertEquals("example.com", normalizeHost("https://Example.com:443/path"))
        assertEquals("*.example.com", normalizeHost(" *.example.com "))
    }

    @Test
    fun `given scheme only domain when resolve then rejected`() {
        val pairs = listOf(PairItem("://", listOf(validPin)))

        assertNull(config(pairs = pairs).resolveOrNull())
    }
}
