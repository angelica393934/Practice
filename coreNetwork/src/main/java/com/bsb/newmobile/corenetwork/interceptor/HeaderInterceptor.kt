package com.bsb.newmobile.corenetwork.interceptor

import android.provider.Settings
import com.bsb.newmobile.core.utils.ContextProvider
import com.bsb.newmobile.corenetwork.BuildConfig
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class HeaderInterceptor @Inject constructor(
    private val contextProvider: ContextProvider,
) : Interceptor {

    private val deviceId by lazy {
        runCatching {
            Settings.Secure.getString(
                contextProvider.getContext().contentResolver,
                Settings.Secure.ANDROID_ID
            ).orEmpty()
        }.getOrDefault("")
    }

    private val appVersion by lazy {
        runCatching {
            val context = contextProvider.getContext()
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        }.getOrDefault("")
    }

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = mapHeaders(chain.request())
        return chain.proceed(request)
    }

    private fun mapHeaders(original: Request): Request {
        val path = original.url.encodedPath
        val shouldUseMock = BuildConfig.USE_MOCK && (path !in NON_MOCK_PATHS)
        val requestBuilder = original.newBuilder()

        if (deviceId.isNotEmpty()) {
            requestBuilder.header(HeaderKeys.DEVICE_ID, deviceId)
        }
        if (appVersion.isNotEmpty()) {
            requestBuilder.header(HeaderKeys.APP_VERSION, appVersion)
        }
        requestBuilder.header(HeaderKeys.MOCK, shouldUseMock.toString())

        val method = original.method
        val isPost = method.equals("POST", ignoreCase = true)
        val isPut = method.equals("PUT", ignoreCase = true)

        val requiresSecurityHeaders = (isPost && path.contains("/v1/transfers")) ||
            (isPut && path.contains("/v1/devices/push-token")) ||
            (isPost && path.contains("/v1/auth/token/refresh"))

        val requiresIdempotencyKey = isPost && path.contains("/v1/transfers")

        if (requiresIdempotencyKey) {
            requestBuilder.header(HeaderKeys.IDEMPOTENCY_KEY, UUID.randomUUID().toString())
        }

        if (requiresSecurityHeaders) {
            val signature = UUID.randomUUID().toString().replace("-", "")
            requestBuilder.header(HeaderKeys.TIMESTAMP, Instant.now().toString())
            requestBuilder.header(HeaderKeys.NONCE, UUID.randomUUID().toString())
            requestBuilder.header(HeaderKeys.SIGNATURE, signature)
        }

        return requestBuilder.build()
    }

    companion object {
        private val NON_MOCK_PATHS = setOf(
            "/v1/auth/sessions/anonymous",
            "/v1/auth/activation/otp",
            "/v1/auth/activation/verify",
            "/v1/auth/otp/resend",
            "/v1/auth/activation/credentials",
            "/v1/auth/activation/mpin",
            "/v1/auth/login",
            "/v1/auth/login-pin",
            "/v1/auth/biometric",
            "/v1/auth/logout",
            "/v1/auth/token/refresh",
            "/v1/profile",
            "/v1/notifications",
            "/v1/devices/push-token",
        )
    }
}
