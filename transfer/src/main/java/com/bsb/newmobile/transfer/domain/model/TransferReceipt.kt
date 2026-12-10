package com.bsb.newmobile.transfer.domain.model

import com.bsb.newmobile.transfer.presentation.detail.ScheduledFrequency

data class TransferReceipt(
    val reference: String,
    val status: String,
    val statusLabel: String,
    val transactedAt: String,
    val transferType: String,
    val serviceLabel: String,
    val source: TransferAccountParty,
    val destination: TransferAccountParty,
    val amount: Long,
    val fee: Long,
    val total: Long,
    val note: String = "",
    val failureReason: String = "",
    val isScheduled: Boolean = false,
    val scheduledFrequency: ScheduledFrequency = ScheduledFrequency.ONCE,
    val scheduledDayOfMonth: Int = 0,
    val scheduledDateText: String = "",
    val scheduledStartMonthText: String? = "",
    val scheduledEndMonthText: String? = "",
    val scheduledRangeText: String = "",
    val scheduledNextDateText: String = "",
)

