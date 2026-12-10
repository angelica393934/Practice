package com.bsb.newmobile.transaction.presentation.virtualaccount.ack

import com.bsb.newmobile.coreui.screen.ack.AckFooter
import com.bsb.newmobile.coreui.screen.ack.AckRow
import com.bsb.newmobile.coreui.screen.ack.AckSection
import com.bsb.newmobile.coreui.screen.ack.AckStatus
import com.bsb.newmobile.coreui.screen.ack.AckText
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.data.mapper.toDomain
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAdditionalInfoResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAmountsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountFailureResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecipientResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSourceAccountResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionDetailResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import com.bsb.newmobile.coreui.R as CoreUiR

class VirtualAccountAckMapperTest {

    // The backend proposal's sample
    private val response = VirtualAccountTransactionDetailResponse(
        transactionId = "TRX-VA-202612080930120001",
        referenceNumber = "BSB26120800091827",
        transactionStatus = "SUCCESS",
        transactionTime = "2026-12-08T02:30:12Z",
        sourceAccount = VirtualAccountSourceAccountResponse(
            accountName = "Tabungan Pesirah",
            accountNumberMasked = "•••• 4756",
        ),
        recipient = VirtualAccountRecipientResponse(
            serviceName = "Pajak Daerah Belitung",
            categoryName = "Pajak Daerah",
            fullVaNumber = "VA 905328000123456",
            customerName = "BUDI SANTOSO",
        ),
        amounts = VirtualAccountAmountsResponse(
            currency = "IDR",
            billAmount = 350_000,
            adminFee = 2_500,
            totalAmount = 352_500,
        ),
        additionalInfo = listOf(
            VirtualAccountAdditionalInfoResponse(label = "Jenis Pajak", value = "PBB-P2"),
            VirtualAccountAdditionalInfoResponse(label = "Masa Pajak", value = "2026"),
            VirtualAccountAdditionalInfoResponse(label = null, value = "dropped"),
        ),
    )

    @Test
    fun `given success detail then maps header and footer`() {
        val receipt = response.toDomain("requested").toAckReceipt()

        assertEquals("TRX-VA-202612080930120001", receipt.id)
        assertEquals(AckStatus.SUCCESS, receipt.status)
        assertEquals(AckText.Res(R.string.title_va_payment_success), receipt.title)
        assertEquals("08 Desember 2026 - 09:30 WIB", receipt.transactedAt)
        assertEquals("BSB26120800091827", receipt.reference)
        assertNull(receipt.failureMessage)
        assertEquals(AckText.Res(CoreUiR.string.ack_message_valid_receipt), receipt.footerNote)
        assertEquals(AckFooter.ByStatus, receipt.footer)
    }

    @Test
    fun `given success detail then maps recipient, details and sender`() {
        val sections = response.toDomain("requested").toAckReceipt().sections

        val recipient = sections[0] as AckSection.Party
        assertEquals(AckText.Res(R.string.label_va_payment_recipient), recipient.title)
        assertEquals("Pajak Daerah Belitung", recipient.name)
        assertEquals(AckText.Raw("905328000123456"), recipient.subtitle)

        val details = sections[1] as AckSection.Details
        assertEquals(
            listOf(
                AckRow.Text(AckText.Res(R.string.label_va_service_type), AckText.Raw("Pajak Daerah Belitung")),
                AckRow.Text(
                    AckText.Res(R.string.label_va_transfer_service),
                    AckText.Res(R.string.value_va_transfer_service),
                ),
                AckRow.Amount(AckText.Res(R.string.label_va_bill_amount), 350_000),
                AckRow.Amount(AckText.Res(R.string.label_va_admin_fee), 2_500),
            ),
            details.rows,
        )
        assertEquals(AckRow.Amount(AckText.Res(R.string.label_va_total_payment), 352_500), details.total)

        val sender = sections[2] as AckSection.Party
        assertEquals("TABUNGAN PESIRAH", sender.name)
        assertEquals(AckText.Res(R.string.format_va_sender_account, listOf("•••• 4756")), sender.subtitle)
    }

    @Test
    fun `given additional info then rows without a label are dropped`() {
        val info = response.toDomain("requested").toAckReceipt().additionalInfo

        assertEquals(
            listOf(
                AckRow.Text(AckText.Raw("Jenis Pajak"), AckText.Raw("PBB-P2")),
                AckRow.Text(AckText.Raw("Masa Pajak"), AckText.Raw("2026")),
            ),
            info?.rows,
        )
    }

    @Test
    fun `given no additional info then the accordion is hidden`() {
        val receipt = response.copy(additionalInfo = null).toDomain("requested").toAckReceipt()

        assertNull(receipt.additionalInfo)
    }

    @Test
    fun `given no admin fee then shows free`() {
        val receipt = response
            .copy(amounts = response.amounts?.copy(adminFee = 0))
            .toDomain("requested")
            .toAckReceipt()

        val details = receipt.sections[1] as AckSection.Details
        assertEquals(
            AckRow.Text(AckText.Res(R.string.label_va_admin_fee), AckText.Res(CoreUiR.string.ack_label_free)),
            details.rows[3],
        )
    }

    @Test
    fun `given failed detail then shows the failure message`() {
        val receipt = response
            .copy(transactionStatus = "FAILED", failure = VirtualAccountFailureResponse(message = "Gagal"))
            .toDomain("requested")
            .toAckReceipt()

        assertEquals(AckStatus.FAILED, receipt.status)
        assertEquals(AckText.Res(R.string.title_va_payment_failed), receipt.title)
        assertEquals(AckText.Raw("Gagal"), receipt.failureMessage)
    }

    @Test
    fun `given pending detail then shows in process title`() {
        val receipt = response.copy(transactionStatus = "PENDING").toDomain("requested").toAckReceipt()

        assertEquals(AckStatus.PENDING, receipt.status)
        assertEquals(AckText.Res(R.string.title_va_payment_in_process), receipt.title)
    }

    @Test
    fun `given empty detail then falls back to the requested id without crashing`() {
        val receipt = VirtualAccountTransactionDetailResponse().toDomain("TRX-REQUESTED").toAckReceipt()

        assertEquals("TRX-REQUESTED", receipt.id)
        assertEquals("", receipt.reference)
        val sender = receipt.sections[2] as AckSection.Party
        assertEquals(AckText.Res(R.string.format_va_sender_account, listOf("-")), sender.subtitle)
    }
}
