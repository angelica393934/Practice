package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.session.TokenRefreshResult
import com.bsb.newmobile.corenetwork.session.TokenRefresher
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation
import java.io.IOException
import java.lang.reflect.Method
import javax.inject.Inject

class SessionInterceptor @Inject constructor(
    private val securedPreferenceDataStore: SecuredPreferenceDataStore,
    private val tokenRefresher: TokenRefresher,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val method = originalRequest.tag(Invocation::class.java)?.method()
        if (method?.isAnnotationPresent(NoSessionAuth::class.java) == true) {
            return chain.proceed(originalRequest)
        }

        val token = if (method?.isAnnotationPresent(ActivationAuth::class.java) == true) {
            securedPreferenceDataStore.getEager(TokenKeys.ACTIVATION_TOKEN)
        } else {
            securedPreferenceDataStore.getEager(TokenKeys.AUTH_TOKEN)
                .takeUnless { it.isNullOrEmpty() }
                ?: restoreSession(method)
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

    private fun restoreSession(method: Method?): String? {
        if (method?.isAnnotationPresent(IgnoreSessionExpiry::class.java) == true) return null

        return when (val result = runBlocking { tokenRefresher.restore() }) {
            is TokenRefreshResult.Refreshed -> result.accessToken
            TokenRefreshResult.Expired -> null
            TokenRefreshResult.Failed -> throw IOException("Failed to restore the session")
        }
    }
}
