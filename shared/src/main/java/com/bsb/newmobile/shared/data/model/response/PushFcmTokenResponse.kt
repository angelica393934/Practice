package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PushFcmTokenResponse(
    @SerialName("registered")
    val registered: Boolean? = null,
)

