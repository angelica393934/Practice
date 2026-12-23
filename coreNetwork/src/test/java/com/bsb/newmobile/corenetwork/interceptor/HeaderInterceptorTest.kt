package com.bsb.newmobile.corenetwork.interceptor

import android.content.Context
import com.bsb.newmobile.core.utils.ContextProvider
import com.bsb.newmobile.corenetwork.BuildConfig
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HeaderInterceptorTest {

    private val contextProvider: ContextProvider = mockk {
        every { getContext() } returns mockk<Context>(relaxed = true)
    }

    private fun intercept(
        path: String,
        method: String = "POST",
        isVirtualAccountDemoMode: Boolean = true,
    ): Request {
        val sent = slot<Request>()
        val original = Request.Builder()
            .url("https://example.test$path")
            .method(method, if (method == "GET") null else "{}".toRequestBody("application/json".toMediaType()))
            .build()
        val chain: Interceptor.Chain = mockk {
            every { request() } returns original
            every { proceed(capture(sent)) } answers {
                Response.Builder()
                    .request(sent.captured)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .build()
            }
        }
        HeaderInterceptor(contextProvider, isVirtualAccountDemoMode).intercept(chain)
        return sent.captured
    }

    @Test
    fun `when token refresh requested then security headers are added`() {
        val request = intercept("/v1/auth/token/refresh")

        assertNotNull(request.header(HeaderKeys.TIMESTAMP))
        assertNotNull(request.header(HeaderKeys.NONCE))
        assertNotNull(request.header(HeaderKeys.SIGNATURE))
        assertNull(request.header(HeaderKeys.IDEMPOTENCY_KEY))
    }

    @Test
    fun `when transfer requested then security headers and idempotency key are added`() {
        val request = intercept("/v1/transfers")

        assertNotNull(request.header(HeaderKeys.IDEMPOTENCY_KEY))
        assertNotNull(request.header(HeaderKeys.TIMESTAMP))
        assertNotNull(request.header(HeaderKeys.NONCE))
        assertNotNull(request.header(HeaderKeys.SIGNATURE))
    }

    @Test
    fun `when push token updated then security headers are added`() {
        val request = intercept("/v1/devices/push-token", "PUT")

        assertNotNull(request.header(HeaderKeys.TIMESTAMP))
        assertNotNull(request.header(HeaderKeys.NONCE))
        assertNotNull(request.header(HeaderKeys.SIGNATURE))
        assertNull(request.header(HeaderKeys.IDEMPOTENCY_KEY))
    }

    @Test
    fun `when non-mock path requested then X-Mock header is false`() {
        val request = intercept("/v1/auth/login")

        assertEquals("false", request.header(HeaderKeys.MOCK))
    }

    @Test
    fun `when virtual account requested then X-Mock header is true`() {
        listOf(
            "transactions/recent",
            "transactions/detail",
            "inquiry",
            "quote",
            "confirm",
            "saved",
            "saved/edit",
            "saved/delete",
        ).forEach { endpoint ->
            val request = intercept("/v1/virtual-accounts/$endpoint")

            assertEquals("true", request.header(HeaderKeys.MOCK))
        }
    }

    @Test
    fun `when virtual account categories or list requested then X-Mock header is false`() {
        listOf("categories", "list").forEach { endpoint ->
            val request = intercept("/v1/virtual-accounts/$endpoint")

            assertEquals("false", request.header(HeaderKeys.MOCK))
        }
    }

    @Test
    fun `when demo mode is off then virtual account X-Mock header follows USE_MOCK`() {
        listOf("categories", "list", "inquiry", "confirm").forEach { endpoint ->
            val request =
                intercept("/v1/virtual-accounts/$endpoint", isVirtualAccountDemoMode = false)

            assertEquals(BuildConfig.USE_MOCK.toString(), request.header(HeaderKeys.MOCK))
        }
    }

    @Test
    fun `when non virtual account endpoint requested then X-Mock header is false`() {
        listOf("/v2/accounts/list", "/v1/transfers", "/v2/menus").forEach { path ->
            assertEquals("false", intercept(path).header(HeaderKeys.MOCK))
        }
    }

    @Test
    fun `when other endpoint requested then security headers are not added`() {
        val request = intercept("/v1/profile", "GET")

        assertFalse(request.headers.names().contains(HeaderKeys.SIGNATURE))
        assertNull(request.header(HeaderKeys.IDEMPOTENCY_KEY))
    }
}
