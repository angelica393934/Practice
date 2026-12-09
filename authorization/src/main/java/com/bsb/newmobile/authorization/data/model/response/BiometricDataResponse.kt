package com.bsb.newmobile.authorization.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BiometricDataResponse(
    @SerialName("biometricEnabled")
    val biometricEnabled: Boolean? = null
)
