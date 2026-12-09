package com.bsb.newmobile.corenetwork.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnonymousSessionDataResponse(
    @SerialName("accessToken")
    val accessToken: String? = null,
    @SerialName("tokenType")
    val tokenType: String? = null,
    @SerialName("expiresIn")
    val expiresIn: Int? = null,
    @SerialName("expiredAt")
    val expiredAt: String? = null
)
