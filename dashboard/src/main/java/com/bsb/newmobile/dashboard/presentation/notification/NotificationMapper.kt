package com.bsb.newmobile.dashboard.presentation.notification

import com.bsb.newmobile.accountsummary.domain.model.formatIndonesianDate
import com.bsb.newmobile.coreui.theme.SysIcon
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import com.bsb.newmobile.dashboard.presentation.message.parseEpochToLocalDate

fun NotificationItem.toRowUi(category: NotificationCategory): NotificationRowUi {
    val date = parseEpochToLocalDate(createdAt).toString()
    return NotificationRowUi(
        id = id,
        category = category,
        title = title,
        body = body,
        isRead = isRead,
        iconRes = notificationIcon(category, title),
        reference = reference,
        dateGroupKey = date,
        dateLabel = formatIndonesianDate(date),
    )
}

// TODO(unconfirmed): replace title heuristic with API notification type field when confirmed (U11)
internal fun notificationIcon(category: NotificationCategory, title: String): Int = when (category) {
    NotificationCategory.TRANSACTION -> when {
        title.contains("top up", ignoreCase = true) -> SysIcon.wallet
        title.contains("transfer masuk", ignoreCase = true) -> SysIcon.circleArrowDownLeft
        else -> SysIcon.circleArrowUpRight
    }
    NotificationCategory.PROMO -> SysIcon.discount
    NotificationCategory.INFO -> SysIcon.infoCircle
}
