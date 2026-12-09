package com.bsb.newmobile.dashboard.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MenuItemResponse(
    @SerialName("code")
    val code: String? = null,
    @SerialName("label")
    val label: String? = null,
    @SerialName("enabled")
    val enabled: Boolean? = null
)
