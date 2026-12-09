package com.bsb.newmobile.corenetwork.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

/** Must stay an [IOException]: OkHttp crashes on anything else thrown from an interceptor. */
internal class NonJsonResponseIOException(val httpStatusCode: Int) :
    IOException("Unexpected non-JSON response with status $httpStatusCode")

/**
 * The API only answers JSON, so an HTML or plain text success comes from something in between,
 * e.g. a captive portal. Without this it fails later as a confusing JSON parse error. A failed
 * status is left to safeApiCall, which reports it by its status.
 *
 * Sits right inside [ConnectivityInterceptor], so the session interceptors still see the
 * original response first.
 */
class NonJsonResponseInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        val contentType = response.body?.contentType() ?: return response
        if (response.isSuccessful && contentType.type == TYPE_TEXT) {
            response.close()
            throw NonJsonResponseIOException(response.code)
        }
        return response
    }

    private companion object {
        const val TYPE_TEXT = "text"
    }
}
