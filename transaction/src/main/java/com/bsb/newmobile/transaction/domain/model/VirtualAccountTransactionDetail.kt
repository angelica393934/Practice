package com.bsb.newmobile.transaction.domain.model

/** The receipt of one VA payment, shown on the VA ACK. */
data class VirtualAccountTransactionDetail(
    val transactionId: String,
    val referenceNumber: String,
    val transactionStatus: String,
    /** ISO-8601 UTC time as the API sends it, e.g. 2026-12-08T02:30:12Z. */
    val transactionTime: String,
    val sourceAccountName: String,
    /** Masked by the API, shown as is. */
    val sourceAccountNumberMasked: String,
    val serviceName: String,
    val categoryName: String,
    /** Digits only; the API's "VA " label is stripped. */
    val vaNumber: String,
    val customerName: String,
    val billAmount: Long,
    val adminFee: Long,
    val totalAmount: Long,
    val currency: String,
    val additionalInfo: List<VirtualAccountAdditionalInfo>,
    val failureMessage: String,
)

data class VirtualAccountAdditionalInfo(
    val label: String,
    val value: String,
)
