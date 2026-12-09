package com.bsb.newmobile.dashboard.data.mapper

import com.bsb.newmobile.core.extensions.orFalse
import com.bsb.newmobile.dashboard.data.model.response.AccountResponse
import com.bsb.newmobile.dashboard.data.model.response.MenuItemResponse
import com.bsb.newmobile.dashboard.data.model.response.MenuResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationActionResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationItemResponse
import com.bsb.newmobile.dashboard.domain.model.Account
import com.bsb.newmobile.dashboard.domain.model.Menu
import com.bsb.newmobile.dashboard.domain.model.MenuItem
import com.bsb.newmobile.dashboard.domain.model.NotificationAction
import com.bsb.newmobile.dashboard.domain.model.NotificationItem

fun AccountResponse?.toDomain(): Account = Account(
    accountNumber = this?.accountNumber.orEmpty(),
    ownerName = this?.ownerName.orEmpty(),
    accountType = this?.accountType.orEmpty(),
    productName = this?.productName.orEmpty(),
    currency = this?.currency.orEmpty(),
    balance = this?.balance.orEmpty(),
    isPrimary = this?.isPrimary.orFalse()
)

fun MenuItemResponse?.toDomain(): MenuItem = MenuItem(
    code = this?.code.orEmpty(),
    label = this?.label.orEmpty(),
    enabled = this?.enabled.orFalse()
)

fun MenuResponse?.toDomain(): Menu = Menu(
    items = this?.items.orEmpty().map { it.toDomain() }
)

fun NotificationActionResponse?.toDomain(): NotificationAction = NotificationAction(
    type = this?.type.orEmpty(),
    label = this?.label.orEmpty(),
    url = this?.url.orEmpty(),
)

fun NotificationItemResponse?.toDomain(): NotificationItem = NotificationItem(
    id = this?.id.orEmpty(),
    category = this?.category.orEmpty(),
    title = this?.title.orEmpty(),
    body = this?.body.orEmpty(),
    isRead = this?.isRead.orFalse(),
    createdAt = this?.createdAt.orEmpty(),
    reference = this?.reference,
    action = this?.action?.toDomain(),
)
