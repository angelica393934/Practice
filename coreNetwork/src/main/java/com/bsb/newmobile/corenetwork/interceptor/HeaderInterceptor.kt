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

class HeaderInterceptor(
    private val contextProvider: ContextProvider,
    private val isVirtualAccountDemoMode: Boolean,
) : Interceptor {

    @Inject
    constructor(contextProvider: ContextProvider) :
            this(contextProvider, BuildConfig.VIRTUAL_ACCOUNT_DEMO_MODE)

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
        val shouldUseMock = if (isVirtualAccountDemoMode && original.url.isVirtualAccountApi()) {
            DEMO_NON_MOCK_VIRTUAL_ACCOUNT_PATHS.none { path.endsWith(it) }
        } else {
            BuildConfig.USE_MOCK && NON_MOCK_PATHS.none { path.endsWith(it) }
        }
        val requestBuilder = original.newBuilder()

        if (deviceId.isNotEmpty()) {
            requestBuilder.header(HeaderKeys.DEVICE_ID, deviceId)
        }
        if (appVersion.isNotEmpty()) {
            requestBuilder.header(HeaderKeys.APP_VERSION, appVersion)
        }
        requestBuilder.header(HeaderKeys.MOCK, shouldUseMock.toString())

        val requiresSecurityHeaders = path.contains("/transfers") ||
                path.contains("/devices/push-token") ||
                path.contains("/auth/token/refresh")

        val requiresIdempotencyKey = path.contains("/transfers")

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
            "/auth/sessions/anonymous",
            "/auth/activation/otp",
            "/auth/activation/verify",
            "/auth/otp/resend",
            "/auth/activation/credentials",
            "/auth/activation/mpin",
            "/auth/login",
            "/auth/login-pin",
            "/auth/biometric",
            "/auth/biometric/disable",
            "/auth/logout",
            "/auth/token/refresh",
            "/profile",
            "/notifications",
            "/notifications/list",
            "/devices/push-token",
        )

        /** Virtual account calls that still reach the real backend in demo mode. */
        private val DEMO_NON_MOCK_VIRTUAL_ACCOUNT_PATHS = setOf(
            "/virtual-accounts/categories",
            "/virtual-accounts/list",
        )
    }
}
