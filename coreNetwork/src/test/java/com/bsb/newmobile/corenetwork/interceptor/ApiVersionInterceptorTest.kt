package com.bsb.newmobile.corenetwork.interceptor

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ApiVersionInterceptorTest {

    private val sentRequest = slot<Request>()

    @Test
    fun `enabled sends v1 request to v3`() {
        // Given
        val request = postRequest("https://api.bsb.com/v1/auth/login")

        // When
        interceptor(isEnabled = true).intercept(mockChain(request))

        // Then
        assertEquals("/v3/auth/login", sentRequest.captured.url.encodedPath)
    }

    @Test
    fun `enabled sends v2 request to v3 and keeps the rest of the url`() {
        // Given
        val request = postRequest("https://api.bsb.com/v2/accounts/list?page=1")

        // When
        interceptor(isEnabled = true).intercept(mockChain(request))

        // Then
        assertEquals("https://api.bsb.com/v3/accounts/list?page=1", sentRequest.captured.url.toString())
        assertEquals(request.header("X-Device-Id"), sentRequest.captured.header("X-Device-Id"))
    }

    @Test
    fun `disabled keeps the original version path`() {
        // Given
        val request = postRequest("https://api.bsb.com/v1/auth/login")

        // When
        interceptor(isEnabled = false).intercept(mockChain(request))

        // Then
        assertSame(request, sentRequest.captured)
    }

    @Test
    fun `leaves v3 and unversioned paths untouched`() {
        listOf("https://api.bsb.com/v3/auth/login", "https://api.bsb.com/health").forEach { url ->
            // Given
            val request = postRequest(url)

            // When
            interceptor(isEnabled = true).intercept(mockChain(request))

            // Then
            assertSame(request, sentRequest.captured)
        }
    }

    @Test
    fun `demo mode keeps virtual account requests on v1`() {
        // Given
        val request = postRequest("https://api.bsb.com/v1/virtual-accounts/saved/edit")

        // When
        interceptor(isEnabled = true).intercept(mockChain(request))

        // Then
        assertSame(request, sentRequest.captured)
    }

    @Test
    fun `without demo mode virtual account requests go to v3`() {
        // Given
        val request = postRequest("https://api.bsb.com/v1/virtual-accounts/saved/edit")

        // When
        interceptor(
            isEnabled = true,
            isVirtualAccountDemoMode = false
        ).intercept(mockChain(request))

        // Then
        assertEquals("/v3/virtual-accounts/saved/edit", sentRequest.captured.url.encodedPath)
    }

    @Test
    fun `leaves GET requests untouched`() {
        // Given
        val request = Request.Builder().url("https://api.bsb.com/v1/profile").get().build()

        // When
        interceptor(isEnabled = true).intercept(mockChain(request))

        // Then
        assertSame(request, sentRequest.captured)
    }

    private fun interceptor(isEnabled: Boolean, isVirtualAccountDemoMode: Boolean = true) =
        ApiVersionInterceptor(isEnabled, isVirtualAccountDemoMode)

    private fun postRequest(url: String): Request = Request.Builder()
        .url(url)
        .header("X-Device-Id", "a1b2c3d4e5f60718")
        .post("{}".toRequestBody("application/json".toMediaType()))
        .build()

    private fun mockChain(request: Request): Interceptor.Chain = mockk {
        every { request() } returns request
        every { proceed(capture(sentRequest)) } answers {
            Response.Builder()
                .request(sentRequest.captured)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("{}".toResponseBody("application/json".toMediaType()))
                .build()
        }
    }
}
