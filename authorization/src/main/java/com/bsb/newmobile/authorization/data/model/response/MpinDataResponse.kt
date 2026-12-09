package com.bsb.newmobile.authorization.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MpinDataResponse(
    @SerialName("activated")
    val activated: Boolean? = null,
    @SerialName("accessToken")
    val accessToken: String? = null,
    @SerialName("refreshToken")
    val refreshToken: String? = null,
    @SerialName("expiresIn")
    val expiresIn: Int? = null,
    @SerialName("customer")
    val customer: CustomerResponse? = null,
    @SerialName("biometricEnabled")
    val biometricEnabled: Boolean? = null,
    @SerialName("loginPinEnabled")
    val loginPinEnabled: Boolean? = null
)
