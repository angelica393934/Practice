package com.bsb.newmobile.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    @SerialName("payload")
    val payload: T? = null,
    @SerialName("data")
    val data: T? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("success")
    val success: Boolean? = null,
    @SerialName("timeStamp")
    val timeStamp: String? = null,
    @SerialName("correlationId")
    val correlationId: String? = null,
    @SerialName("token")
    val token: TokenResponse? = null,
    @SerialName("errors")
    val errors: ErrorResponse? = null,
) {
    val result: T?
        get() = data ?: payload
}

@Serializable
data class TokenResponse(
    @SerialName("accessToken")
    val accessToken: String?,
    @SerialName("accessTokenIat")
    val accessTokenCrt: Long,
    @SerialName("accessTokenExp")
    val accessTokenExp: Long,
    @SerialName("refreshToken")
    val refreshToken: String?,
    @SerialName("refreshTokenIat")
    val refreshTokenCrt: Long,
    @SerialName("refreshTokenExp")
    val refreshTokenExp: Long,
)
