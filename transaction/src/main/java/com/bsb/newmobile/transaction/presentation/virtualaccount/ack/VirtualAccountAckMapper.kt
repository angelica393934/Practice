package com.bsb.newmobile.transaction.presentation.virtualaccount.ack

import com.bsb.newmobile.core.utils.formatTransactionDate
import com.bsb.newmobile.coreui.screen.ack.AckAdditionalInfo
import com.bsb.newmobile.coreui.screen.ack.AckFooter
import com.bsb.newmobile.coreui.screen.ack.AckReceipt
import com.bsb.newmobile.coreui.screen.ack.AckRow
import com.bsb.newmobile.coreui.screen.ack.AckSection
import com.bsb.newmobile.coreui.screen.ack.AckStatus
import com.bsb.newmobile.coreui.screen.ack.AckText
import com.bsb.newmobile.coreui.screen.ack.ackFeeRow
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail
import com.bsb.newmobile.coreui.R as CoreUiR

/** Maps a VA payment receipt into the reusable ACK, following the VA ACK design. */
fun VirtualAccountTransactionDetail.toAckReceipt(): AckReceipt {
    // TODO(unconfirmed): status vocabulary of the VA API
    val status = AckStatus.from(transactionStatus)
    return AckReceipt(
        id = transactionId,
        status = status,
        title = AckText.Res(status.titleRes()),
        transactedAt = formatTransactionDate(transactionTime),
        reference = referenceNumber,
        failureMessage = failureMessage
            .takeIf { status == AckStatus.FAILED && it.isNotBlank() }
            ?.let(AckText::Raw),
        sections = listOf(
            // The design doesn't show customerName
            AckSection.Party(
                title = AckText.Res(R.string.label_va_payment_recipient),
                name = serviceName,
                subtitle = AckText.Raw(vaNumber),
            ),
            AckSection.Details(
                title = AckText.Res(R.string.label_va_transaction_detail),
                rows = listOf(
                    // TODO(unconfirmed): with the proposed API this repeats the recipient name
                    AckRow.Text(
                        label = AckText.Res(R.string.label_va_service_type),
                        value = AckText.Raw(serviceName),
                    ),
                    AckRow.Text(
                        label = AckText.Res(R.string.label_va_transfer_service),
                        value = AckText.Res(R.string.value_va_transfer_service),
                    ),
                    AckRow.Amount(label = AckText.Res(R.string.label_va_bill_amount), amount = billAmount),
                    ackFeeRow(label = AckText.Res(R.string.label_va_admin_fee), fee = adminFee),
                ),
                total = AckRow.Amount(label = AckText.Res(R.string.label_va_total_payment), amount = totalAmount),
            ),
            // Name and masked number come from the API as they are
            AckSection.Party(
                title = AckText.Res(R.string.label_va_sender),
                name = sourceAccountName.uppercase(),
                subtitle = AckText.Res(
                    R.string.format_va_sender_account,
                    listOf(sourceAccountNumberMasked.ifBlank { "-" }),
                ),
            ),
        ),
        additionalInfo = additionalInfo
            .takeIf { it.isNotEmpty() }
            ?.let { info ->
                AckAdditionalInfo(
                    rows = info.map { AckRow.Text(AckText.Raw(it.label), AckText.Raw(it.value)) },
                )
            },
        footerNote = AckText.Res(CoreUiR.string.ack_message_valid_receipt),
        footer = AckFooter.ByStatus,
    )
}

private fun AckStatus.titleRes(): Int = when (this) {
    AckStatus.SUCCESS -> R.string.title_va_payment_success
    AckStatus.FAILED -> R.string.title_va_payment_failed
    AckStatus.PENDING -> R.string.title_va_payment_in_process
}
