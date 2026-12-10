package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.corenetwork.session.SessionStore
import com.bsb.newmobile.corenetwork.session.TokenRefreshResult
import com.bsb.newmobile.corenetwork.session.TokenRefresher
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation
import java.io.IOException
import java.lang.reflect.Method
import javax.inject.Inject

class SessionInterceptor @Inject constructor(
    private val sessionStore: SessionStore,
    private val tokenRefresher: TokenRefresher,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val method = originalRequest.tag(Invocation::class.java)?.method()
        if (method?.isAnnotationPresent(NoSessionAuth::class.java) == true) {
            return chain.proceed(originalRequest)
        }

        // Reads the stored tokens, not an in-memory copy, so a token saved just before is sent
        val token = runBlocking {
            if (method?.isAnnotationPresent(ActivationAuth::class.java) == true) {
                sessionStore.activationToken()
            } else {
                sessionStore.accessToken().takeUnless { it.isNullOrEmpty() }
                    ?: restoreSession(method)
            }
        }

        val request = if (!token.isNullOrEmpty()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(request)
    }

    private suspend fun restoreSession(method: Method?): String? {
        if (method?.isAnnotationPresent(IgnoreSessionExpiry::class.java) == true) return null

        return when (val result = tokenRefresher.restore()) {
            is TokenRefreshResult.Refreshed -> result.accessToken
            TokenRefreshResult.Expired, TokenRefreshResult.Ended -> null
            TokenRefreshResult.Failed -> throw IOException("Failed to restore the session")
        }
    }
}
