package com.bsb.newmobile.dashboard.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// TODO(unconfirmed): body shape and key of the category filter are assumed to match
//  GetNotificationsRequest ("filter"); null = all categories (U2)
@Serializable
data class UnreadNotificationCountRequest(
    @SerialName("filter")
    val filter: String? = null,
)
