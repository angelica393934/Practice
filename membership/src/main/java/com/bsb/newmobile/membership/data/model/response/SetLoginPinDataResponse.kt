package com.bsb.newmobile.membership.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SetLoginPinDataResponse(
    @SerialName("loginPinEnabled")
    val loginPinEnabled: Boolean? = null
)
