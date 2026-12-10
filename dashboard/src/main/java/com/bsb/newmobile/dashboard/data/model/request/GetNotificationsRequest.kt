package com.bsb.newmobile.dashboard.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class GetNotificationsRequest(
    val filter: String = "ALL",
    val limit: Int = 20,
    val skip: Int = 0
)
