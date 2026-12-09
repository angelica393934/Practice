package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserAccountListResponse(
    @SerialName("items")
    val items: List<UserAccountItemResponse>? = null,
)
