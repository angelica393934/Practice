package com.bsb.newmobile.corenetwork.utils

import com.bsb.newmobile.core.utils.AppJson
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.AuthErrorCode
import kotlinx.serialization.json.JsonElement
import okhttp3.Response

private const val HTTP_UNAUTHORIZED = 401
private const val MAX_PEEK_BYTES = 64 * 1024L

internal fun Response.isSessionExpired(): Boolean {
    if (isSuccessful) return false

    val errorCode = runCatching {
        AppJson.decodeFromString<ApiResponse<JsonElement>>(peekBody(MAX_PEEK_BYTES).string()).code
    }.getOrNull()

    // A 401 with another error code (e.g. wrong credentials on login) is not a session expiry
    return AuthErrorCode.fromCode(errorCode) == AuthErrorCode.SESSION_EXPIRED ||
            (code == HTTP_UNAUTHORIZED && errorCode.isNullOrBlank())
}
