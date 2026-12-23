package com.bsb.newmobile.shared.domain.model

data class TransferQuote(
    val quoteId: String,
    val transferType: String,
    val serviceLabel: String,
    val executionLabel: String,
    val source: TransferAccountParty,
    val destination: TransferAccountParty,
    val amount: Long,
    val fee: Long,
    val total: Long,
    val note: String = "",
    val expiresIn: Int = 300,
    val isOtpRequired: Boolean = false,
)
