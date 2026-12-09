package com.bsb.newmobile.membership.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    @SerialName("method")
    val method: String,
    @SerialName("userId")
    val userId: String? = null,
    @SerialName("password")
    val password: String? = null,
    @SerialName("pin")
    val pin: String? = null,
    @SerialName("timestamp")
    val timestamp: String? = null,
    @SerialName("nonce")
    val nonce: String? = null,
    @SerialName("signature")
    val signature: String? = null
)
