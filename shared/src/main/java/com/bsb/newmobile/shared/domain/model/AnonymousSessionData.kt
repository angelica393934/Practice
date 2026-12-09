package com.bsb.newmobile.shared.domain.model

data class AnonymousSessionData(
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Int,
    val expiredAt: String
)
