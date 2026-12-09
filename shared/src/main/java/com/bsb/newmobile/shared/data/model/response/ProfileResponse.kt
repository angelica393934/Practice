package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    @SerialName("name")
    val name: String? = null,
    @SerialName("maskedPhone")
    val maskedPhone: String? = null,
    @SerialName("photoUrl")
    val photoUrl: String? = null,
    @SerialName("biometricEnabled")
    val biometricEnabled: Boolean? = null,
    @SerialName("loginPinEnabled")
    val loginPinEnabled: Boolean? = null
)
