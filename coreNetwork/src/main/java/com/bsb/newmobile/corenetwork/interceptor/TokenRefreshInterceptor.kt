package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.di.ApplicationScope
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEvent
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEventHandler
import com.bsb.newmobile.corenetwork.session.TokenRefreshResult
import com.bsb.newmobile.corenetwork.session.TokenRefresher
import com.bsb.newmobile.corenetwork.utils.isSessionExpired
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import java.io.IOException
import java.lang.reflect.Method
import javax.inject.Inject

/**
 * Renews a session the server reports as expired and repeats the request once with the new token.
 * When the session cannot be renewed it publishes [SessionExpiredEvent] so the user logs in again.
 * Only requests that carried a session Bearer token can have an expired session.
 */
class TokenRefreshInterceptor @Inject constructor(
    private val tokenRefresher: TokenRefresher,
    private val sessionExpiredEventHandler: SessionExpiredEventHandler,
    @ApplicationScope private val scope: CoroutineScope,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val accessToken = request.bearerToken() ?: return response
        val method = request.tag(Invocation::class.java)?.method()
        if (method.has<IgnoreSessionExpiry>() || !response.isSessionExpired()) return response

        // The activation token cannot be renewed, its flow has to start over
        if (method.has<ActivationAuth>()) {
            publishSessionExpired()
            return response
        }

        return when (val result = runBlocking { tokenRefresher.refresh(accessToken) }) {
            is TokenRefreshResult.Refreshed -> {
                response.close()
                val retried = chain.proceed(
                    request.newBuilder()
                        .header(AUTHORIZATION, "$BEARER_PREFIX${result.accessToken}")
                        .build()
                )
                if (retried.isSessionExpired()) publishSessionExpired()
                retried
            }

            TokenRefreshResult.Expired -> {
                publishSessionExpired()
                response
            }

            // A logout already left this session, so there is nothing to tell the user
            TokenRefreshResult.Ended -> response

            TokenRefreshResult.Failed -> {
                response.close()
                throw IOException("Failed to refresh the session")
            }
        }
    }

    private fun publishSessionExpired() {
        scope.launch { sessionExpiredEventHandler.publish(SessionExpiredEvent) }
    }

    private fun Request.bearerToken(): String? =
        header(AUTHORIZATION)
            ?.takeIf { it.startsWith(BEARER_PREFIX) }
            ?.removePrefix(BEARER_PREFIX)

    private inline fun <reified T : Annotation> Method?.has(): Boolean =
        this?.isAnnotationPresent(T::class.java) == true

    private companion object {
        const val AUTHORIZATION = "Authorization"
        const val BEARER_PREFIX = "Bearer "
    }
}
