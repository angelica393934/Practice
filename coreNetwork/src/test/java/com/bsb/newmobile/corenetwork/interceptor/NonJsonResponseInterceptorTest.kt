package com.bsb.newmobile.corenetwork.interceptor

import io.mockk.every
import io.mockk.mockk
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class NonJsonResponseInterceptorTest {

    private val request = Request.Builder().url("https://example.com").build()

    private fun chainReturning(response: Response): Interceptor.Chain = mockk {
        every { request() } returns request
        every { proceed(any()) } returns response
    }

    private fun response(code: Int, contentType: String) = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("")
        .body("body".toResponseBody(contentType.toMediaType()))
        .build()

    @Test
    fun `given JSON response when intercept then returns response`() {
        // Given
        val response = response(200, "application/json")

        // When
        val result = NonJsonResponseInterceptor().intercept(chainReturning(response))

        // Then
        assertSame(response, result)
    }

    @Test
    fun `given HTML success when intercept then throws NonJsonResponseIOException with status`() {
        // Given
        val response = response(200, "text/html; charset=utf-8")

        // When
        val thrown = assertThrows(NonJsonResponseIOException::class.java) {
            NonJsonResponseInterceptor().intercept(chainReturning(response))
        }

        // Then
        assertEquals(200, thrown.httpStatusCode)
    }

    @Test
    fun `given plain text success when intercept then throws NonJsonResponseIOException`() {
        // Given
        val response = response(200, "text/plain")

        // When / Then
        assertThrows(NonJsonResponseIOException::class.java) {
            NonJsonResponseInterceptor().intercept(chainReturning(response))
        }
    }

    @Test
    fun `given HTML gateway error when intercept then leaves it to its status`() {
        // Given
        val response = response(502, "text/html")

        // When
        val result = NonJsonResponseInterceptor().intercept(chainReturning(response))

        // Then
        assertSame(response, result)
    }
}
