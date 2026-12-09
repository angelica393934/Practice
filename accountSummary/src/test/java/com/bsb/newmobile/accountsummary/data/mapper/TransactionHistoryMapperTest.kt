package com.bsb.newmobile.accountsummary.data.mapper

import com.bsb.newmobile.shared.data.model.response.TransactionItemResponse
import com.bsb.newmobile.shared.data.model.response.TransferItemResponse
import com.bsb.newmobile.accountsummary.domain.model.TransactionDirection
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionHistoryMapperTest {

    @Test
    fun `when toDomain called then maps all fields correctly for debit`() {
        // Given
        val response = TransactionItemResponse(
            id = "BSB20250820004202",
            transactedAt = "2025-08-29T04:20:00+07:00",
            category = "TRANSFER",
            categoryLabel = "Transfer",
            title = "Transfer ke MUHAMMAD YAHYA",
            description = "Bank Sumselbabel · 1988877999",
            accountNumber = "1988877771",
            direction = "DEBIT",
            amount = "500000",
            reference = "BSB20250820004202",
        )

        // When
        val domain = response.toDomain()

        // Then
        assertEquals("BSB20250820004202", domain.id)
        assertEquals("2025-08-29", domain.dateGroupKey)
        assertEquals("29 Agustus 2025", domain.formattedDateHeader)
        assertEquals(TransactionDirection.DEBIT, domain.direction)
        assertEquals(500000L, domain.amount)
        assertEquals("- Rp500,000", domain.formattedAmount)
        assertEquals("BSB20250820004202", domain.reference)
    }

    @Test
    fun `when toDomain called then maps all fields correctly for credit`() {
        // Given
        val response = TransactionItemResponse(
            id = "142020760",
            transactedAt = "2025-08-29",
            category = "TRANSFER",
            categoryLabel = "Transfer",
            title = "Transfer Masuk",
            description = "Transfer dari BCA Robeto Carlos",
            accountNumber = "1988877771",
            direction = "CREDIT",
            amount = "2000000",
            reference = null,
        )

        // When
        val domain = response.toDomain()

        // Then
        assertEquals("142020760", domain.id)
        assertEquals("2025-08-29", domain.dateGroupKey)
        assertEquals("29 Agustus 2025", domain.formattedDateHeader)
        assertEquals(TransactionDirection.CREDIT, domain.direction)
        assertEquals(2000000L, domain.amount)
        assertEquals("+ Rp2,000,000", domain.formattedAmount)
    }

    @Test
    fun `when toDomain called with epoch timestamp and null title then handles fallback correctly`() {
        // Given
        val response = TransactionItemResponse(
            id = "142020757",
            postedAt = "1756400400",
            category = null,
            title = null,
            description = "Pembayaran QRIS ke Kopi Kenangan",
            direction = "DEBIT",
            amount = "50000.00",
        )

        // When
        val domain = response.toDomain(fallbackAccountNumber = "1988877771")

        // Then
        assertEquals("142020757", domain.id)
        assertEquals("1988877771", domain.accountNumber)
        assertEquals(50000L, domain.amount)
        assertEquals("- Rp50,000", domain.formattedAmount)
        assertEquals(TransactionDirection.DEBIT, domain.direction)
    }

    @Test
    fun `when transfer toDomain called then maps all fields correctly`() {
        // Given
        val response = TransferItemResponse(
            reference = "BSB20261101126781",
            transactedAt = "1793515183",
            title = "Transfer Sesama Bank Sumsel Babel",
            transferType = "BSB",
            amount = "169000.00",
            sourceAccountNumber = "19309016281",
            destinationAccountNumber = "19309016280",
            destinationName = "RESKI WINDRADIAKSA",
            status = "FAILED",
        )

        // When
        val domain = response.toDomain()

        // Then
        assertEquals("BSB20261101126781", domain.id)
        assertEquals("BSB20261101126781", domain.reference)
        assertEquals("2026-11-01", domain.dateGroupKey)
        assertEquals("1 November 2026", domain.formattedDateHeader)
        assertEquals("BSB", domain.category)
        assertEquals("Transfer Sesama Bank Sumsel Babel", domain.title)
        assertEquals("RESKI WINDRADIAKSA · 19309016280", domain.description)
        assertEquals("19309016281", domain.accountNumber)
        assertEquals(TransactionDirection.DEBIT, domain.direction)
        assertEquals(169000L, domain.amount)
        assertEquals("- Rp169,000", domain.formattedAmount)
        assertEquals("FAILED", domain.status)
        assertEquals("19309016281", domain.sourceAccount)
        assertEquals("19309016280", domain.destinationAccount)
    }

    @Test
    fun `when formatDateHeader given standard date string then formats in Indonesian locale`() {
        // Given & When & Then
        assertEquals("29 Agustus 2025", formatDateHeader("2025-08-29"))
        assertEquals("1 Januari 2025", formatDateHeader("2025-01-01"))
        assertEquals("31 Desember 2025", formatDateHeader("2025-12-31"))
    }
}
