package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.di.ApplicationScope
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEvent
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEventHandler
import com.bsb.newmobile.corenetwork.utils.isSessionExpired
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation
import javax.inject.Inject

class ResponseInterceptor @Inject constructor(
    private val sessionExpiredEventHandler: SessionExpiredEventHandler,
    @ApplicationScope private val scope: CoroutineScope,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        // Only requests that carried a session Bearer token can have an expired session
        val hasBearerToken = request.header("Authorization")?.startsWith("Bearer ") == true
        val ignoresSessionExpiry = request.tag(Invocation::class.java)?.method()
            ?.isAnnotationPresent(IgnoreSessionExpiry::class.java) == true
        if (hasBearerToken && !ignoresSessionExpiry && response.isSessionExpired()) {
            scope.launch { sessionExpiredEventHandler.publish(SessionExpiredEvent) }
        }

        return response
    }
}
