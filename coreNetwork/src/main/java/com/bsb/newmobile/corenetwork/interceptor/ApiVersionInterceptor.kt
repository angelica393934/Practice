package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.corenetwork.BuildConfig
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * While payload encryption is on (`PAYLOAD_ENCRYPTION_ENABLED_<FLAVOR>` in env.properties), sends
 * each versioned call (`/v1/...`, `/v2/...`) to the API Gateway's `/v3/...` route instead. When it
 * is off, calls keep their own path.
 *
 * While `VersionHandler.VIRTUAL_ACCOUNT_DEMO_MODE` is on, virtual account calls keep their own `v1`
 * path, so they are never encrypted. Most of them are served by the mock, see [HeaderInterceptor].
 *
 * Runs before Chucker so its log shows the URL actually called, while [PayloadEncryptionInterceptor]
 * runs after Chucker so the logged bodies stay readable JSON.
 */
class ApiVersionInterceptor(
    private val isEnabled: Boolean,
    private val isVirtualAccountDemoMode: Boolean,
) : Interceptor {

    @Inject
    constructor() : this(
        isEnabled = BuildConfig.PAYLOAD_ENCRYPTION_ENABLED,
        isVirtualAccountDemoMode = BuildConfig.VIRTUAL_ACCOUNT_DEMO_MODE,
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val versionSegment = request.url.pathSegments.firstOrNull()

        val shouldRewrite = isEnabled &&
                !(isVirtualAccountDemoMode && request.url.isVirtualAccountApi()) &&
            request.method.uppercase() in PayloadEncryptionInterceptor.ENCRYPTED_METHODS &&
            versionSegment != null &&
            versionSegment != ENCRYPTED_VERSION &&
            versionSegment.matches(VERSION_SEGMENT)
        if (!shouldRewrite) return chain.proceed(request)

        val v3Url = request.url.newBuilder().setPathSegment(0, ENCRYPTED_VERSION).build()
        return chain.proceed(request.newBuilder().url(v3Url).build())
    }

    companion object {
        const val ENCRYPTED_VERSION = "v3"
        private val VERSION_SEGMENT = Regex("v\\d+")
    }
}

/** Matches `/{version}/virtual-accounts/...`. */
internal fun HttpUrl.isVirtualAccountApi(): Boolean =
    pathSegments.getOrNull(1) == "virtual-accounts"
