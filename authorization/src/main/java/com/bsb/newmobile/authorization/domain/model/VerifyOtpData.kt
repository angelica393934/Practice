package com.bsb.newmobile.authorization.domain.model

data class VerifyOtpData(
    val activationToken: String,
    val expiresIn: Int,
    val userId: String
)
