package com.bsb.newmobile.shared.domain.model

data class TransactionHistoryItem(
    val id: String,
    val transactedAt: String,
    val dateGroupKey: String,
    val formattedDateHeader: String,
    val category: String,
    val categoryLabel: String,
    val title: String,
    val description: String,
    val accountNumber: String,
    val direction: TransactionDirection,
    val amount: Long,
    val formattedAmount: String,
    val reference: String? = null,
    val status: String? = null,
    val sourceAccount: String? = null,
    val destinationAccount: String? = null,
    val isRead: Boolean = true,
)
