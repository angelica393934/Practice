package com.bsb.newmobile.authorization.domain.model

data class OtpData(
    val otpRef: String,
    val maskedPhone: String,
    val expiresIn: Int,
    val resendIn: Int
)
