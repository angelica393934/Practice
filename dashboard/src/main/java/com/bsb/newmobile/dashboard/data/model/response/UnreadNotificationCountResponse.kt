package com.bsb.newmobile.dashboard.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UnreadNotificationCountResponse(
    @SerialName("unreadCount")
    val unreadCount: Int? = null,
)
