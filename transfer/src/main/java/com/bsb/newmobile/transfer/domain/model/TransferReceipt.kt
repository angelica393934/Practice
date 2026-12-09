package com.bsb.newmobile.transfer.domain.model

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
)

