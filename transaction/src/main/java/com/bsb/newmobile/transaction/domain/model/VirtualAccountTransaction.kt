package com.bsb.newmobile.transaction.domain.model

data class VirtualAccountTransaction(
    val transactionId: String,
    val transactionStatus: String,
    /** ISO-8601 UTC time as the API sends it, e.g. 2026-12-08T02:30:12Z. */
    val transactionTime: String,
    val serviceCode: String,
    val serviceName: String,
    val categoryName: String,
    val logoUrl: String,
    /** Digits only; the API's "VA " label is stripped. */
    val vaNumber: String,
    /** The service code part of [vaNumber]. */
    val prefixCode: String,
    /** The rest of [vaNumber] after [prefixCode]. */
    val subscriberNumber: String,
    val customerName: String,
    val billAmount: Long,
    val adminFee: Long,
    val totalAmount: Long,
    val currency: String,
    val canPayAgain: Boolean,
)
