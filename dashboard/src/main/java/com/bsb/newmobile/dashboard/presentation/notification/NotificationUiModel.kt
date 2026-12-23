package com.bsb.newmobile.dashboard.presentation.notification

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory

enum class NotificationTab(@StringRes val labelRes: Int, val category: NotificationCategory) {
    TRANSAKSI(R.string.notification_tab_transaction, NotificationCategory.TRANSACTION),
    PROMO(R.string.notification_tab_promo, NotificationCategory.PROMO),
    INFO(R.string.notification_tab_info, NotificationCategory.INFO),
}

data class NotificationRowUi(
    val id: String,
    val category: NotificationCategory,
    val title: String,
    val body: String,
    val isRead: Boolean,
    @DrawableRes val iconRes: Int,
    val reference: String?,
    val dateGroupKey: String,
    val dateLabel: String,
)

sealed interface NotificationUiItem {
    val key: String

    data class Header(val dateLabel: String, val isFirst: Boolean) : NotificationUiItem {
        override val key: String = "header_$dateLabel"
    }

    data class Row(val item: NotificationRowUi) : NotificationUiItem {
        override val key: String = "item_${item.id}"
    }
}
