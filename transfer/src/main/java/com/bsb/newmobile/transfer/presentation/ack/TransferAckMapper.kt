package com.bsb.newmobile.transfer.presentation.ack

import com.bsb.newmobile.core.utils.formatTransactionDate
import com.bsb.newmobile.core.utils.removeDayPrefix
import com.bsb.newmobile.coreui.screen.ack.AckFooter
import com.bsb.newmobile.coreui.screen.ack.AckReceipt
import com.bsb.newmobile.coreui.screen.ack.AckRow
import com.bsb.newmobile.coreui.screen.ack.AckSection
import com.bsb.newmobile.coreui.screen.ack.AckStatus
import com.bsb.newmobile.coreui.screen.ack.AckText
import com.bsb.newmobile.coreui.screen.ack.ackFeeRow
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.presentation.detail.ScheduledFrequency
import com.bsb.newmobile.coreui.R as CoreUiR

/** Maps a transfer receipt into the reusable ACK: a normal transfer or a created schedule. */
fun TransferReceipt.toAckReceipt(): AckReceipt =
    if (isScheduled) toScheduledAckReceipt() else toTransferAckReceipt()

private fun TransferReceipt.toTransferAckReceipt(): AckReceipt {
    val status = AckStatus.from(status)
    return AckReceipt(
        id = reference,
        status = status,
        title = AckText.Res(status.titleRes()),
        transactedAt = formatTransactionDate(transactedAt),
        reference = reference,
        failureMessage = failureReason.takeIf { it.isNotBlank() }?.let(AckText::Raw),
        sections = listOf(
            recipientSection(),
            AckSection.Details(
                title = AckText.Res(R.string.label_transaction_detail),
                rows = listOf(
                    AckRow.Text(AckText.Res(R.string.label_transfer_service), AckText.Raw(serviceLabel)),
                    AckRow.Amount(AckText.Res(R.string.label_transfer_amount), amount),
                    ackFeeRow(AckText.Res(R.string.label_service_fee), fee),
                ),
                total = AckRow.Amount(AckText.Res(R.string.label_total_transfer), total),
            ),
            senderSection(),
        ),
        footer = AckFooter.ByStatus,
    )
}

private fun TransferReceipt.toScheduledAckReceipt(): AckReceipt {
    val isMonthly = scheduledFrequency == ScheduledFrequency.MONTHLY
    val scheduleRows = buildList {
        add(
            AckRow.Text(
                label = AckText.Res(R.string.label_frequent),
                value = AckText.Res(if (isMonthly) R.string.label_every_month else R.string.label_once),
            )
        )
        add(
            AckRow.Text(
                label = AckText.Res(R.string.label_transfer_date),
                value = if (isMonthly) {
                    AckText.Res(R.string.format_scheduled_day_of_month, listOf(scheduledDayOfMonth))
                } else {
                    AckText.Raw(scheduledDateText)
                },
            )
        )
        if (isMonthly) {
            add(AckRow.Text(AckText.Res(R.string.label_periode), AckText.Raw(scheduledRangeText)))
            add(
                AckRow.Text(
                    label = AckText.Res(R.string.label_number_of_transfers),
                    value = AckText.Res(R.string.format_transfer_times, listOf(MONTHLY_TRANSFER_COUNT)),
                )
            )
            add(AckRow.Text(AckText.Res(R.string.label_next_transfer), AckText.Raw(scheduledNextDateText)))
        }
        add(AckRow.Text(AckText.Res(R.string.label_process_time), AckText.Res(R.string.value_process_time)))
    }

    return AckReceipt(
        id = reference,
        status = AckStatus.from(status),
        title = AckText.Res(R.string.label_success_create_transfer_schedule),
        iconOverride = CoreUiR.drawable.ic_check_circle,
        transactedAt = formatTransactionDate(transactedAt),
        reference = reference,
        sections = listOf(
            recipientSection(),
            AckSection.Details(
                title = AckText.Res(R.string.label_transfer_schedule),
                rows = scheduleRows,
            ),
            AckSection.Details(
                title = AckText.Res(R.string.label_transaction_detail),
                rows = listOf(
                    AckRow.Text(
                        AckText.Res(R.string.label_transfer_service),
                        AckText.Raw(serviceLabel.ifBlank { "-" }),
                    ),
                    AckRow.Amount(AckText.Res(R.string.label_transfer_amount), amount),
                    ackFeeRow(AckText.Res(R.string.label_service_fee), fee),
                ),
                total = AckRow.Amount(
                    label = AckText.Res(
                        if (isMonthly) R.string.label_total_per_transfer else R.string.label_total_transfer
                    ),
                    amount = total,
                ),
            ),
            senderSection(),
        ),
        banners = listOf(
            AckText.Res(R.string.message_scheduled_balance_warning, listOf(scheduledDateText.removeDayPrefix())),
        ),
        footerNote = AckText.Res(R.string.message_receipt_available_in_history),
        footer = AckFooter.Scheduled,
    )
}

private fun TransferReceipt.recipientSection() = AckSection.Party(
    title = AckText.Res(R.string.label_recipient),
    name = destination.name.uppercase(),
    subtitle = AckText.Raw("${destination.bankName.ifBlank { DEFAULT_BANK_NAME }} - ${destination.accountNumber}"),
)

private fun TransferReceipt.senderSection(): AckSection.Party {
    val accountNumber = source.accountNumber
    val maskedAccountNumber = if (accountNumber.length > 4) {
        accountNumber.take(5) + "****" + accountNumber.takeLast(2)
    } else {
        accountNumber
    }
    return AckSection.Party(
        title = AckText.Res(R.string.label_sender),
        name = source.ownerName.uppercase(),
        subtitle = AckText.Raw("${source.bankName.ifBlank { DEFAULT_BANK_NAME }} - $maskedAccountNumber"),
        note = note.takeIf { it.isNotBlank() },
    )
}

private fun AckStatus.titleRes(): Int = when (this) {
    AckStatus.SUCCESS -> R.string.title_transaction_success
    AckStatus.FAILED -> R.string.title_transaction_failed
    AckStatus.PENDING -> R.string.title_transaction_in_process
}

private const val DEFAULT_BANK_NAME = "Bank Sumsel Babel"

// TODO: a monthly schedule always runs 6 times until the API sends the count
private const val MONTHLY_TRANSFER_COUNT = 6
