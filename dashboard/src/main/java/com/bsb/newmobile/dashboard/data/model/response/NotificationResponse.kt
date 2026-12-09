package com.bsb.newmobile.dashboard.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificationResponse(
    @SerialName("unreadCount")
    val unreadCount: Int? = null,
    @SerialName("items")
    val items: List<NotificationItemResponse>? = null,
    @SerialName("metadata")
    val metadata: NotificationMetadataResponse? = null,
)

@Serializable
data class NotificationItemResponse(
    @SerialName("id")
    val id: String? = null,
    @SerialName("category")
    val category: String? = null,
    @SerialName("title")
    val title: String? = null,
    @SerialName("body")
    val body: String? = null,
    @SerialName("isRead")
    val isRead: Boolean? = null,
    @SerialName("createdAt")
    val createdAt: String? = null,
    @SerialName("reference")
    val reference: String? = null,
    @SerialName("action")
    val action: NotificationActionResponse? = null,
)

@Serializable
data class NotificationActionResponse(
    @SerialName("type")
    val type: String? = null,
    @SerialName("label")
    val label: String? = null,
    @SerialName("url")
    val url: String? = null,
)

@Serializable
data class NotificationMetadataResponse(
    @SerialName("limit")
    val limit: Int? = null,
    @SerialName("skip")
    val skip: Int? = null,
    @SerialName("count")
    val count: Int? = null,
)

