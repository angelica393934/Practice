package com.bsb.newmobile.shared.data.model.request

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class PushFcmTokenRequest(
    @SerialName("pushToken")
    val pushToken: String,
    @SerialName("platform")
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val platform: String = "ANDROID",
    @SerialName("permissionGranted")
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val permissionGranted: Boolean = true,
)

