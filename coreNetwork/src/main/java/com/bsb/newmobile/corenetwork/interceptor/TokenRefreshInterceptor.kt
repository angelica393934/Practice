package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.corenetwork.session.TokenRefreshResult
import com.bsb.newmobile.corenetwork.session.TokenRefresher
import com.bsb.newmobile.corenetwork.utils.isSessionExpired
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import java.io.IOException
import javax.inject.Inject

class TokenRefreshInterceptor @Inject constructor(
    private val tokenRefresher: TokenRefresher,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val accessToken = request.bearerToken()
        if (accessToken == null || (!request.canRenewSession()) || (!response.isSessionExpired())) {
            return response
        }

        return when (val result = runBlocking { tokenRefresher.refresh(accessToken) }) {
            is TokenRefreshResult.Refreshed -> {
                response.close()
                chain.proceed(
                    request.newBuilder()
                        .header(AUTHORIZATION, "$BEARER_PREFIX${result.accessToken}")
                        .build()
                )
            }

            TokenRefreshResult.Expired -> response

            TokenRefreshResult.Failed -> {
                response.close()
                throw IOException("Failed to refresh the session")
            }
        }
    }

    private fun Request.bearerToken(): String? =
        header(AUTHORIZATION)
            ?.takeIf { it.startsWith(BEARER_PREFIX) }
            ?.removePrefix(BEARER_PREFIX)

    private fun Request.canRenewSession(): Boolean {
        val method = tag(Invocation::class.java)?.method() ?: return true
        return !method.isAnnotationPresent(IgnoreSessionExpiry::class.java) &&
                !method.isAnnotationPresent(ActivationAuth::class.java)
    }

    private companion object {
        const val AUTHORIZATION = "Authorization"
        const val BEARER_PREFIX = "Bearer "
    }
}
