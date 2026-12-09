package com.bsb.newmobile.dashboard.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MenuResponse(
    @SerialName("items")
    val items: List<MenuItemResponse>? = null
)
