package com.bsb.newmobile.transaction.domain.model

data class VirtualAccountQuote(
    val inquiryId: String,
    val quoteId: String,
    val checkoutExpiresAt: String = "",
    val idempotencyKey: String = "",
    val billUnchanged: Boolean = true,
    val billAmount: Long,
    val adminFee: Long,
    val totalAmount: Long,
    val sourceAccountNumberMasked: String = "",
)