package com.bsb.newmobile.dashboard.presentation.message

import com.bsb.newmobile.dashboard.data.mapper.toDomain
import com.bsb.newmobile.dashboard.data.model.response.NotificationActionResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationItemResponse
import com.bsb.newmobile.dashboard.domain.model.NotificationAction
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MessageMapperTest {

    @Test
    fun `when NotificationItemResponse toDomain called then maps all fields`() {
        val dto = NotificationItemResponse(
            id = "ntf_01J9A0",
            category = "SYSTEM",
            title = "Aplikasi Perlu Update",
            body = "Layanan Mobile Banking Anda tidak dapat digunakan...",
            isRead = true,
            createdAt = "1755565200",
            reference = null,
            action = NotificationActionResponse(
                type = "UPDATE_APP",
                label = "Perbarui Sekarang",
                url = "https://play.google.com/store/apps/details?id=id.co.banksumselbabel.mobile",
            )
        )

        val domain = dto.toDomain()

        assertEquals("ntf_01J9A0", domain.id)
        assertEquals("SYSTEM", domain.category)
        assertEquals("Aplikasi Perlu Update", domain.title)
        assertTrue(domain.isRead)
        assertEquals("1755565200", domain.createdAt)
        assertNotNull(domain.action)
        assertEquals("UPDATE_APP", domain.action?.type)
        assertEquals("Perbarui Sekarang", domain.action?.label)
    }

    @Test
    fun `when NotificationItem toUiModel called with transaction item then parses correctly`() {
        val domain = NotificationItem(
            id = "trf-BSB20250820004202",
            category = "TRANSACTION",
            title = "Transfer Berhasil",
            body = "Transfer Sesama Bank Sumsel Babel sebesar Rp500.000 berhasil.",
            isRead = false,
            createdAt = "1755638405",
            reference = "BSB20250820004202",
            action = null,
        )

        val ui = domain.toUiModel()

        assertEquals("trf-BSB20250820004202", ui.id)
        assertEquals("Transfer Berhasil", ui.title)
        assertEquals(500_000L, ui.amount)
        assertEquals(MessageStatus.SUCCESS, ui.status)
        assertEquals("BSB20250820004202", ui.destinationAccount)
        assertEquals("2025-08-20", ui.dateGroupKey)
        assertEquals("20 Agustus 2025", ui.formattedDateHeader)
    }

    @Test
    fun `when body contains failed keyword then determines FAILED status`() {
        val status = determineStatus("Transfer Gagal", "Saldo Anda tidak mencukupi")
        assertEquals(MessageStatus.FAILED, status)
    }

    @Test
    fun `when body contains in progress keyword then determines IN_PROGRESS status`() {
        val status = determineStatus("Transfer Sedang Diproses", "Mohon tunggu beberapa saat")
        assertEquals(MessageStatus.IN_PROGRESS, status)
    }

    @Test
    fun `when statusStr contains in progress variants then determines IN_PROGRESS status`() {
        val variants = listOf("PENDING", "IN_PROGRESS", "IN_PROCESS", "IN_PROSES", "PROSES", "DALAM PROSES", "DALAM_PROSES", "DI_PROSES", "DIPROSES", "PROCESSING", "WAITING")
        for (v in variants) {
            val status = determineStatus(v, "Transfer", "Detail")
            assertEquals("Failed for status string: $v", MessageStatus.IN_PROGRESS, status)
        }
    }

    @Test
    fun `when matchesFilter checked then respects date and status`() {
        val item = MessageItem(
            id = "1",
            title = "Transfer Berhasil",
            amount = 100_000L,
            status = MessageStatus.SUCCESS,
            date = LocalDate.of(2025, 8, 20),
            dateGroupKey = "2025-08-20",
        )

        // Default filter matches
        assertTrue(item.matchesFilter(MessageFilterState.DEFAULT))

        // Date range matches
        val matchingDateFilter = MessageFilterState(
            startDate = "2025-08-15",
            endDate = "2025-08-25",
        )
        assertTrue(item.matchesFilter(matchingDateFilter))

        // Date range does not match
        val nonMatchingDateFilter = MessageFilterState(
            startDate = "2025-08-01",
            endDate = "2025-08-10",
        )
        assertFalse(item.matchesFilter(nonMatchingDateFilter))

        // Status filter matches
        val matchingStatusFilter = MessageFilterState(
            statusFilter = MessageStatusFilter.SUCCESS,
        )
        assertTrue(item.matchesFilter(matchingStatusFilter))

        // Status filter does not match
        val nonMatchingStatusFilter = MessageFilterState(
            statusFilter = MessageStatusFilter.FAILED,
        )
        assertFalse(item.matchesFilter(nonMatchingStatusFilter))
    }

    @Test
    fun `toMessageItem carries isRead from transaction history`() {
        val history = com.bsb.newmobile.shared.domain.model.TransactionHistoryItem(
            id = "1",
            transactedAt = "2026-08-29",
            dateGroupKey = "2026-08-29",
            formattedDateHeader = "29 Agustus 2026",
            category = "TRANSFER",
            categoryLabel = "Transfer",
            title = "Transfer",
            description = "",
            accountNumber = "1",
            direction = com.bsb.newmobile.shared.domain.model.TransactionDirection.DEBIT,
            amount = 1L,
            formattedAmount = "Rp1",
            isRead = false,
        )

        org.junit.Assert.assertFalse(history.toMessageItem().isRead)
    }
}
