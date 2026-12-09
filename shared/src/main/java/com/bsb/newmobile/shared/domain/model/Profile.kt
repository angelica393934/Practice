package com.bsb.newmobile.shared.domain.model

data class Profile(
    val name: String,
    val maskedPhone: String,
    val photoUrl: String,
    val biometricEnabled: Boolean,
    val loginPinEnabled: Boolean
)
