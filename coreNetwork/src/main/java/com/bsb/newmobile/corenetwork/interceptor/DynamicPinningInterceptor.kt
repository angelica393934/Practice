package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.analytics.Analytics
import com.bsb.newmobile.corenetwork.helper.ssl.DynamicSSLProvider
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import javax.inject.Inject
import javax.net.ssl.SSLPeerUnverifiedException

/**
 * Must stay a network interceptor: it needs the TLS handshake, and it runs before the request is
 * written. An OkHttpClient's own CertificatePinner is fixed at build time, so checking here lets
 * rotated pins apply without a restart, including on pooled connections.
 */
class DynamicPinningInterceptor @Inject constructor(
    private val dynamicSSLProvider: DynamicSSLProvider,
    private val analytics: Analytics,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val handshake = chain.connection()?.handshake()
        val pinner = dynamicSSLProvider.getCertificatePinnerSync()

        if (handshake != null && pinner != null) {
            try {
                pinner.check(request.url.host, handshake.peerCertificates)
            } catch (e: SSLPeerUnverifiedException) {
                Timber.e(e, "Certificate pinning failed for ${request.url.host}")
                analytics.trackNonFatalException(e, mapOf(PARAM_HOST to request.url.host))
                throw e
            }
        }
        return chain.proceed(request)
    }

    private companion object {
        const val PARAM_HOST = "host"
    }
}
