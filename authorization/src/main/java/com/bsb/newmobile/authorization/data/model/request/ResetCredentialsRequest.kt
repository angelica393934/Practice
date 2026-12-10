package com.bsb.newmobile.authorization.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class ResetCredentialsRequest(
    val type: String,
    val phoneNumber: String,
    val deviceId: String,
    val newValue: String
)
