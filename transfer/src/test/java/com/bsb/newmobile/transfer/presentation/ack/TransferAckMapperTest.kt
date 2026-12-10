package com.bsb.newmobile.transfer.presentation.ack

import com.bsb.newmobile.coreui.screen.ack.AckFooter
import com.bsb.newmobile.coreui.screen.ack.AckRow
import com.bsb.newmobile.coreui.screen.ack.AckSection
import com.bsb.newmobile.coreui.screen.ack.AckStatus
import com.bsb.newmobile.coreui.screen.ack.AckText
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.presentation.detail.ScheduledFrequency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import com.bsb.newmobile.coreui.R as CoreUiR

class TransferAckMapperTest {

    private val receipt = TransferReceipt(
        reference = "BSB20250820004202",
        status = "SUCCESS",
        statusLabel = "Berhasil",
        transactedAt = "2025-08-20T04:20:00+07:00",
        transferType = "BSB",
        serviceLabel = "Transfer Sesama",
        source = TransferAccountParty(accountNumber = "1930912345677", ownerName = "Robet", bankName = ""),
        destination = TransferAccountParty(name = "Muhammad Yahya", bankName = "Bank Sumselbabel", accountNumber = "1988877999"),
        amount = 500_000L,
        fee = 2_500L,
        total = 502_500L,
    )

    @Test
    fun `given success transfer then maps header`() {
        val ack = receipt.toAckReceipt()

        assertEquals("BSB20250820004202", ack.id)
        assertEquals(AckStatus.SUCCESS, ack.status)
        assertEquals(AckText.Res(R.string.title_transaction_success), ack.title)
        assertNull(ack.iconOverride)
        assertEquals("20 Agustus 2025 - 04:20 WIB", ack.transactedAt)
        assertNull(ack.failureMessage)
        assertNull(ack.footerNote)
        assertTrue(ack.banners.isEmpty())
        assertEquals(AckFooter.ByStatus, ack.footer)
    }

    @Test
    fun `given success transfer then maps recipient, details and sender`() {
        val sections = receipt.toAckReceipt().sections

        val recipient = sections[0] as AckSection.Party
        assertEquals("MUHAMMAD YAHYA", recipient.name)
        assertEquals(AckText.Raw("Bank Sumselbabel - 1988877999"), recipient.subtitle)

        val details = sections[1] as AckSection.Details
        assertEquals(
            listOf(
                AckRow.Text(AckText.Res(R.string.label_transfer_service), AckText.Raw("Transfer Sesama")),
                AckRow.Amount(AckText.Res(R.string.label_transfer_amount), 500_000L),
                AckRow.Amount(AckText.Res(R.string.label_service_fee), 2_500L),
            ),
            details.rows,
        )
        assertEquals(AckRow.Amount(AckText.Res(R.string.label_total_transfer), 502_500L), details.total)

        val sender = sections[2] as AckSection.Party
        assertEquals("ROBET", sender.name)
        assertEquals(AckText.Raw("Bank Sumsel Babel - 19309****77"), sender.subtitle)
        assertNull(sender.note)
    }

    @Test
    fun `given no fee then shows free`() {
        val details = receipt.copy(fee = 0L).toAckReceipt().sections[1] as AckSection.Details

        assertEquals(
            AckRow.Text(AckText.Res(R.string.label_service_fee), AckText.Res(CoreUiR.string.ack_label_free)),
            details.rows[2],
        )
    }

    @Test
    fun `given a note then the sender shows it`() {
        val sender = receipt.copy(note = "Bayar kos").toAckReceipt().sections[2] as AckSection.Party

        assertEquals("Bayar kos", sender.note)
    }

    @Test
    fun `given failed transfer then shows the failure reason`() {
        val ack = receipt.copy(status = "FAILED", failureReason = "Ditolak").toAckReceipt()

        assertEquals(AckStatus.FAILED, ack.status)
        assertEquals(AckText.Res(R.string.title_transaction_failed), ack.title)
        assertEquals(AckText.Raw("Ditolak"), ack.failureMessage)
    }

    @Test
    fun `given pending transfer then shows in process title`() {
        val ack = receipt.copy(status = "PENDING").toAckReceipt()

        assertEquals(AckStatus.PENDING, ack.status)
        assertEquals(AckText.Res(R.string.title_transaction_in_process), ack.title)
    }

    @Test
    fun `given monthly schedule then maps the schedule layout`() {
        val ack = receipt.copy(
            isScheduled = true,
            scheduledFrequency = ScheduledFrequency.MONTHLY,
            scheduledDayOfMonth = 25,
            scheduledDateText = "Kamis, 25 Desember 2026",
            scheduledRangeText = "Des 2026 - Mei 2027",
            scheduledNextDateText = "25 Desember 2026",
        ).toAckReceipt()

        assertEquals(AckText.Res(R.string.label_success_create_transfer_schedule), ack.title)
        assertEquals(CoreUiR.drawable.ic_check_circle, ack.iconOverride)
        assertEquals(AckFooter.Scheduled, ack.footer)
        assertEquals(AckText.Res(R.string.message_receipt_available_in_history), ack.footerNote)
        assertEquals(
            listOf(AckText.Res(R.string.message_scheduled_balance_warning, listOf("25 Desember 2026"))),
            ack.banners,
        )
        assertEquals(4, ack.sections.size)

        val schedule = ack.sections[1] as AckSection.Details
        assertEquals(AckText.Res(R.string.label_transfer_schedule), schedule.title)
        assertEquals(
            listOf(
                AckRow.Text(AckText.Res(R.string.label_frequent), AckText.Res(R.string.label_every_month)),
                AckRow.Text(
                    AckText.Res(R.string.label_transfer_date),
                    AckText.Res(R.string.format_scheduled_day_of_month, listOf(25)),
                ),
                AckRow.Text(AckText.Res(R.string.label_periode), AckText.Raw("Des 2026 - Mei 2027")),
                AckRow.Text(
                    AckText.Res(R.string.label_number_of_transfers),
                    AckText.Res(R.string.format_transfer_times, listOf(6)),
                ),
                AckRow.Text(AckText.Res(R.string.label_next_transfer), AckText.Raw("25 Desember 2026")),
                AckRow.Text(AckText.Res(R.string.label_process_time), AckText.Res(R.string.value_process_time)),
            ),
            schedule.rows,
        )
        assertNull(schedule.total)

        val details = ack.sections[2] as AckSection.Details
        assertEquals(AckText.Res(R.string.label_total_per_transfer), details.total?.label)
    }

    @Test
    fun `given one-time schedule then shows the date and the plain total label`() {
        val ack = receipt.copy(
            isScheduled = true,
            scheduledFrequency = ScheduledFrequency.ONCE,
            scheduledDateText = "Kamis, 25 Desember 2026",
        ).toAckReceipt()

        val schedule = ack.sections[1] as AckSection.Details
        assertEquals(
            listOf(
                AckRow.Text(AckText.Res(R.string.label_frequent), AckText.Res(R.string.label_once)),
                AckRow.Text(AckText.Res(R.string.label_transfer_date), AckText.Raw("Kamis, 25 Desember 2026")),
                AckRow.Text(AckText.Res(R.string.label_process_time), AckText.Res(R.string.value_process_time)),
            ),
            schedule.rows,
        )
        val details = ack.sections[2] as AckSection.Details
        assertEquals(AckText.Res(R.string.label_total_transfer), details.total?.label)
    }
}
