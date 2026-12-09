package com.bsb.newmobile.dashboard.presentation.message

import androidx.annotation.StringRes
import com.bsb.newmobile.dashboard.R
import java.time.LocalDate

enum class MessageCategory(@StringRes val labelRes: Int) {
    TRANSFER(R.string.message_category_transfer),
    PAYMENT_PURCHASE(R.string.message_category_payment_purchase),
}

enum class MessageStatus {
    SUCCESS,
    FAILED,
    IN_PROGRESS,
}

data class MessageActionUi(
    val type: String,
    val label: String,
    val url: String,
)

data class MessageItem(
    val id: String,
    val title: String,
    val sourceAccount: String = "-",
    val destinationAccount: String = "-",
    val amount: Long = 0L,
    val isDebit: Boolean = true,
    val status: MessageStatus = MessageStatus.SUCCESS,
    val category: String = "",
    val body: String = "",
    val isRead: Boolean = false,
    val createdAt: String = "",
    val date: LocalDate = LocalDate.now(),
    val dateGroupKey: String = "",
    val formattedDateHeader: String = "",
    val reference: String? = null,
    val action: MessageActionUi? = null,
)

sealed interface MessageUiItem {
    val key: String

    data class Header(val dateLabel: String) : MessageUiItem {
        override val key: String = "header_$dateLabel"
    }

    data class Row(val item: MessageItem) : MessageUiItem {
        override val key: String = "item_${item.id}"
    }
}

data class MessageDateGroup(
    val date: LocalDate,
    val dateLabel: String,
    val items: List<MessageItem>,
)
