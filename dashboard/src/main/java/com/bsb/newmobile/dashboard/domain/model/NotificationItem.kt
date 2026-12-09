package com.bsb.newmobile.dashboard.domain.model

data class NotificationItem(
    val id: String,
    val category: String,
    val title: String,
    val body: String,
    val isRead: Boolean,
    val createdAt: String,
    val reference: String?,
    val action: NotificationAction?,
)

data class NotificationAction(
    val type: String,
    val label: String,
    val url: String,
)

