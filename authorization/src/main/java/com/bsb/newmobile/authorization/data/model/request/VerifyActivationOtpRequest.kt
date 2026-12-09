package com.bsb.newmobile.authorization.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifyActivationOtpRequest(
    @SerialName("otpRef")
    val otpRef: String,
    @SerialName("otp")
    val otp: String
)
