package com.bsb.newmobile.authorization.domain.model

data class MpinData(
    val activated: Boolean,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val customer: Customer,
    val biometricEnabled: Boolean,
    val loginPinEnabled: Boolean
)
