package com.bsb.newmobile.membership.domain.model

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val customer: Customer,
    val biometricEnabled: Boolean,
    val loginPinEnabled: Boolean
)
