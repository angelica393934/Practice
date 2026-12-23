package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.corenetwork.encryption.FakeV3Gateway
import com.bsb.newmobile.corenetwork.encryption.PayloadEncryptor
import com.bsb.newmobile.corenetwork.encryption.ServerKeyRing
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import java.io.IOException

class PayloadEncryptionInterceptorTest {

    private lateinit var gateway: FakeV3Gateway
    private lateinit var interceptor: PayloadEncryptionInterceptor
    private val sentRequest = slot<Request>()

    @Before
    fun setUp() {
        val serverKeyRing = ServerKeyRing("", "")
        gateway = FakeV3Gateway()
        gateway.register(serverKeyRing)
        interceptor = PayloadEncryptionInterceptor(PayloadEncryptor(serverKeyRing), isEnabled = true)
    }

    @Test
    fun `seals v3 POST body as raw binary octet-stream envelope`() {
        // Given
        val chain = mockChain(loginRequest()) { req -> jsonResponse(req, "{}") }

        // When
        interceptor.intercept(chain)

        // Then
        val sent = sentRequest.captured
        assertEquals(LOGIN_PATH, sent.url.encodedPath)
        assertEquals("application/octet-stream", sent.body?.contentType()?.toString())
        val envelope = sent.bodyBytes()
        assertEquals(0x03.toByte(), envelope[0])
        val opened = gateway.openRequest(envelope, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        assertEquals(LOGIN_JSON, String(opened.plainBody, Charsets.UTF_8))
    }

    @Test
    fun `adds X-Timestamp when missing and binds it into the AAD`() {
        // Given
        val request = loginRequest(timestamp = null)
        val chain = mockChain(request) { req -> jsonResponse(req, "{}") }

        // When
        interceptor.intercept(chain)

        // Then
        val sent = sentRequest.captured
        val timestamp = sent.header(HeaderKeys.TIMESTAMP)
        assertNotNull(timestamp)
        gateway.openRequest(sent.bodyBytes(), "POST", LOGIN_PATH, timestamp!!, DEVICE_ID)
    }

    @Test
    fun `opens octet-stream response into application-json`() {
        // Given
        val chain = mockChain(loginRequest()) { req -> sealedResponse(req, 200, RESPONSE_JSON) }

        // When
        val response = interceptor.intercept(chain)

        // Then
        assertEquals("application/json; charset=utf-8", response.body?.contentType()?.toString())
        assertEquals(RESPONSE_JSON, response.body?.string())
    }

    @Test
    fun `opens sealed error response bound to its http status`() {
        // Given
        val errorJson = "{\"success\":false,\"code\":\"40\"}"
        val chain = mockChain(loginRequest()) { req -> sealedResponse(req, 400, errorJson) }

        // When
        val response = interceptor.intercept(chain)

        // Then
        assertEquals(400, response.code)
        assertEquals(errorJson, response.body?.string())
    }

    @Test
    fun `passes plain JSON response through unchanged`() {
        // Given
        val gatewayError = "{\"code\":\"UNAUTHORIZED\"}"
        val chain = mockChain(loginRequest()) { req -> jsonResponse(req, gatewayError, code = 401) }

        // When
        val response = interceptor.intercept(chain)

        // Then
        assertEquals(401, response.code)
        assertEquals(gatewayError, response.body?.string())
    }

    @Test
    fun `throws IOException on corrupted octet-stream response`() {
        // Given
        val chain = mockChain(loginRequest()) { req ->
            baseResponse(req, 200)
                .body(byteArrayOf(0x03, 1, 2, 3).toResponseBody(OCTET_STREAM))
                .build()
        }

        // When / Then
        assertThrows(IOException::class.java) { interceptor.intercept(chain) }
    }

    @Test
    fun `throws IOException when X-Device-Id is missing`() {
        // Given
        val request = loginRequest().newBuilder().removeHeader(HeaderKeys.DEVICE_ID).build()
        val chain = mockChain(request) { req -> jsonResponse(req, "{}") }

        // When / Then
        assertThrows(IOException::class.java) { interceptor.intercept(chain) }
        verify(exactly = 0) { chain.proceed(any()) }
    }

    @Test
    fun `throws IOException when server key is not configured`() {
        // Given
        val unconfigured = PayloadEncryptionInterceptor(PayloadEncryptor(ServerKeyRing("", "")), isEnabled = true)
        val chain = mockChain(loginRequest()) { req -> jsonResponse(req, "{}") }

        // When / Then
        assertThrows(IOException::class.java) { unconfigured.intercept(chain) }
    }

    @Test
    fun `leaves non v3 requests untouched`() {
        // Given
        val request = Request.Builder()
            .url("https://api.bsb.com/v2/accounts/list")
            .header(HeaderKeys.DEVICE_ID, DEVICE_ID)
            .post(LOGIN_JSON.toRequestBody(JSON))
            .build()
        val chain = mockChain(request) { req -> jsonResponse(req, "{}") }

        // When
        interceptor.intercept(chain)

        // Then
        assertSame(request, sentRequest.captured)
    }

    @Test
    fun `disabled encryption sends v3 requests as plain JSON`() {
        // Given
        val disabled = PayloadEncryptionInterceptor(PayloadEncryptor(ServerKeyRing("", "")), isEnabled = false)
        val request = loginRequest()
        val chain = mockChain(request) { req -> jsonResponse(req, RESPONSE_JSON) }

        // When
        val response = disabled.intercept(chain)

        // Then
        assertSame(request, sentRequest.captured)
        assertEquals(RESPONSE_JSON, response.body?.string())
    }

    @Test
    fun `leaves GET requests untouched`() {
        // Given
        val request = Request.Builder().url("https://api.bsb.com/v3/profile").get().build()
        val chain = mockChain(request) { req -> jsonResponse(req, "{}") }

        // When
        interceptor.intercept(chain)

        // Then
        assertSame(request, sentRequest.captured)
    }

    private fun mockChain(request: Request, responseSupplier: (Request) -> Response): Interceptor.Chain =
        mockk {
            every { request() } returns request
            every { proceed(capture(sentRequest)) } answers { responseSupplier(sentRequest.captured) }
        }

    private fun loginRequest(timestamp: String? = TIMESTAMP): Request = Request.Builder()
        .url("https://api.bsb.com$LOGIN_PATH")
        .header(HeaderKeys.DEVICE_ID, DEVICE_ID)
        .apply { timestamp?.let { header(HeaderKeys.TIMESTAMP, it) } }
        .post(LOGIN_JSON.toRequestBody(JSON))
        .build()

    /** Opens the sealed request like the gateway does and answers with a sealed [json]. */
    private fun sealedResponse(req: Request, code: Int, json: String): Response {
        val opened = gateway.openRequest(req.bodyBytes(), "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        assertArrayEquals(LOGIN_JSON.toByteArray(), opened.plainBody)
        val envelope = gateway.sealResponse(
            opened.responseKey, code, LOGIN_PATH, TIMESTAMP, DEVICE_ID, json.toByteArray(),
        )
        return baseResponse(req, code).body(envelope.toResponseBody(OCTET_STREAM)).build()
    }

    private fun jsonResponse(req: Request, json: String, code: Int = 200): Response =
        baseResponse(req, code).body(json.toResponseBody(JSON)).build()

    private fun baseResponse(req: Request, code: Int): Response.Builder = Response.Builder()
        .request(req)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("status $code")

    private fun Request.bodyBytes(): ByteArray = Buffer().also { body!!.writeTo(it) }.readByteArray()

    private companion object {
        const val LOGIN_PATH = "/v3/auth/login"
        const val DEVICE_ID = "a1b2c3d4e5f60718"
        const val TIMESTAMP = "2026-11-10T06:30:00.000Z"
        const val LOGIN_JSON = "{\"method\":\"PIN\",\"pin\":\"123456\"}"
        const val RESPONSE_JSON = "{\"success\":true,\"code\":\"00\",\"data\":{\"accessToken\":\"mock-token\"}}"
        val JSON = "application/json".toMediaType()
        val OCTET_STREAM = "application/octet-stream".toMediaType()
    }
}
