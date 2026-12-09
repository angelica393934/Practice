package com.bsb.newmobile.accountsummary.presentation.transactionhistory

import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem

sealed interface TransactionHistoryUiItem {
    val key: String

    data class Header(val dateText: String) : TransactionHistoryUiItem {
        override val key: String = "header_$dateText"
    }

    data class Row(val item: TransactionHistoryItem) : TransactionHistoryUiItem {
        override val key: String = "item_${item.id}"
    }
}

