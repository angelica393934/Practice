package com.bsb.newmobile.core.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTransactionDateTest {

    @Test
    fun `given ISO UTC time then formats it in WIB`() {
        assertEquals("08 Desember 2026 - 09:30 WIB", formatTransactionDate("2026-12-08T02:30:12Z"))
    }

    @Test
    fun `given ISO time with an offset then formats it in WIB`() {
        assertEquals("20 Agustus 2025 - 04:20 WIB", formatTransactionDate("2025-08-20T04:20:00+07:00"))
    }

    @Test
    fun `given ISO time that crosses midnight in WIB then shows the WIB date`() {
        assertEquals("01 Januari 2026 - 03:00 WIB", formatTransactionDate("2025-12-31T20:00:00Z"))
    }

    @Test
    fun `given unknown format then returns it as is`() {
        assertEquals("kemarin", formatTransactionDate("kemarin"))
    }

    @Test
    fun `given blank then returns empty`() {
        assertEquals("", formatTransactionDate("  "))
    }
}
