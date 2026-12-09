package com.bsb.newmobile.authorization.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EnableBiometricRequest(
    @SerialName("publicKey")
    val publicKey: String,
    @SerialName("keyAlgorithm")
    val keyAlgorithm: String,
    @SerialName("biometricType")
    val biometricType: String,
)
