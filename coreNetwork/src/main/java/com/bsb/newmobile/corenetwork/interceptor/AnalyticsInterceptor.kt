package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.analytics.Analytics
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import java.io.IOException
import javax.inject.Inject

/**
 * Logs every API call as a breadcrumb (success/fail, status code, duration).
 * Must be the first interceptor so it sees the final outcome, including token refresh retries.
 */
class AnalyticsInterceptor @Inject constructor(
    private val analytics: Analytics,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val endpoint = request.endpointTemplate()
        val startMs = System.currentTimeMillis()

        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            analytics.trackApiCall(
                endpoint = endpoint,
                method = request.method,
                isSuccess = false,
                statusCode = null,
                durationMs = System.currentTimeMillis() - startMs,
                error = e.javaClass.simpleName,
            )
            throw e
        }

        analytics.trackApiCall(
            endpoint = endpoint,
            method = request.method,
            isSuccess = response.isSuccessful,
            statusCode = response.code,
            durationMs = System.currentTimeMillis() - startMs,
        )
        return response
    }

    // Use the Retrofit path template (e.g. "account/{accountNo}") so no path params or PII are logged
    private fun Request.endpointTemplate(): String {
        val template = tag(Invocation::class.java)?.method()?.annotations?.firstNotNullOfOrNull {
            when (it) {
                is GET -> it.value
                is POST -> it.value
                is PUT -> it.value
                is PATCH -> it.value
                is DELETE -> it.value
                else -> null
            }
        }
        return template?.takeIf { it.isNotBlank() } ?: url.encodedPath
    }
}
