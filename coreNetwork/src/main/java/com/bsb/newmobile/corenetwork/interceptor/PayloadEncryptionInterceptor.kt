package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.corenetwork.BuildConfig
import com.bsb.newmobile.corenetwork.encryption.PayloadEncryptor
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.io.IOException
import java.time.Instant
import javax.inject.Inject

/** Must stay an [IOException]: OkHttp crashes on anything else thrown from an interceptor. */
class SecureChannelException(message: String, cause: Throwable? = null) :
    IOException("BSBError.secureChannelFailed: $message", cause)

/**
 * Seals request bodies for the API Gateway `/v3` routes and opens their responses.
 *
 * - Switched by `PAYLOAD_ENCRYPTION_ENABLED_<FLAVOR>` in env.properties. When off, every request
 *   goes to its own `v1`/`v2` path as plain JSON.
 * - When on, `/v3/...` requests are sealed. [ApiVersionInterceptor] moves the `v1`/`v2`
 *   calls there first; anything else passes through as plain JSON.
 * - The request body is sent as the raw binary envelope with `application/octet-stream`.
 * - `X-Device-Id` (set by [HeaderInterceptor]) and `X-Timestamp` are bound into the AAD, so
 *   `X-Device-Id` is mandatory and `X-Timestamp` is added when missing.
 * - Only `application/octet-stream` responses are decrypted. Others, e.g. JSON errors raised
 *   by the gateway itself, pass through unchanged.
 *
 * Must sit after [TokenRefreshInterceptor] so a retried request is sealed again with a fresh
 * ephemeral key and nonce instead of replaying the first envelope, and after Chucker so the
 * logged bodies stay readable.
 */
class PayloadEncryptionInterceptor(
    private val payloadEncryptor: PayloadEncryptor,
    private val isEnabled: Boolean,
) : Interceptor {

    @Inject
    constructor(payloadEncryptor: PayloadEncryptor) :
        this(payloadEncryptor, BuildConfig.PAYLOAD_ENCRYPTION_ENABLED)

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val method = originalRequest.method.uppercase()
        val path = originalRequest.url.encodedPath

        if (!isEnabled || method !in ENCRYPTED_METHODS || !path.startsWith(V3_PATH_PREFIX)) {
            return chain.proceed(originalRequest)
        }

        val deviceId = originalRequest.header(HeaderKeys.DEVICE_ID)
            ?.takeIf { it.isNotBlank() }
            ?: throw SecureChannelException("${HeaderKeys.DEVICE_ID} header is required for $path")
        val timestamp = originalRequest.header(HeaderKeys.TIMESTAMP) ?: Instant.now().toString()

        val sealedRequest = try {
            payloadEncryptor.encryptRequest(
                body = originalRequest.readBodyBytes(),
                method = method,
                path = path,
                timestamp = timestamp,
                deviceId = deviceId,
            )
        } catch (e: Exception) {
            throw SecureChannelException(e.message ?: "Failed to seal request", e)
        }

        val sealedHttpRequest = originalRequest.newBuilder()
            .header(HeaderKeys.TIMESTAMP, timestamp)
            .method(method, sealedRequest.envelope.toRequestBody(OCTET_STREAM))
            .build()

        val response = try {
            chain.proceed(sealedHttpRequest)
        } catch (e: IOException) {
            sealedRequest.responseKey.fill(0)
            throw e
        }

        val responseBody = response.body
        if (responseBody == null || !responseBody.contentType().isOctetStream()) {
            sealedRequest.responseKey.fill(0)
            return response
        }

        val envelope = responseBody.use { it.bytes() }
        if (envelope.isEmpty()) {
            sealedRequest.responseKey.fill(0)
            return response.newBuilder()
                .body(envelope.toResponseBody(responseBody.contentType()))
                .build()
        }

        val plainBytes = try {
            payloadEncryptor.decryptResponse(
                envelope = envelope,
                responseKey = sealedRequest.responseKey,
                keyId = sealedRequest.keyId,
                httpStatus = response.code,
                path = path,
                timestamp = timestamp,
                deviceId = deviceId,
            )
        } catch (e: Exception) {
            throw SecureChannelException(e.message ?: "Failed to open response", e)
        }

        return response.newBuilder()
            .removeHeader(CONTENT_LENGTH)
            .header(CONTENT_TYPE, JSON.toString())
            .body(plainBytes.toResponseBody(JSON))
            .build()
    }

    private fun Request.readBodyBytes(): ByteArray {
        val requestBody = body ?: return ByteArray(0)
        return Buffer().also(requestBody::writeTo).readByteArray()
    }

    private fun MediaType?.isOctetStream(): Boolean =
        this != null && type == OCTET_STREAM.type && subtype == OCTET_STREAM.subtype

    companion object {
        private const val V3_PATH_PREFIX = "/${ApiVersionInterceptor.ENCRYPTED_VERSION}/"
        private const val CONTENT_TYPE = "Content-Type"
        private const val CONTENT_LENGTH = "Content-Length"
        internal val ENCRYPTED_METHODS = setOf("POST", "PUT", "PATCH")
        private val OCTET_STREAM = "application/octet-stream".toMediaType()
        private val JSON = "application/json; charset=utf-8".toMediaType()
    }
}
