package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.eventbus.event.SessionExpiredEvent
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEventHandler
import com.bsb.newmobile.corenetwork.session.TokenRefreshResult
import com.bsb.newmobile.corenetwork.session.TokenRefresher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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
import retrofit2.Invocation
import java.io.IOException

class TokenRefreshInterceptorTest {

    private interface AnnotatedApi {
        @IgnoreSessionExpiry
        fun logout()

        @ActivationAuth
        fun createMpin()
    }

    private val tokenRefresher: TokenRefresher = mockk()
    private val sessionExpiredEventHandler: SessionExpiredEventHandler = mockk(relaxed = true)
    private val interceptor = TokenRefreshInterceptor(
        tokenRefresher,
        sessionExpiredEventHandler,
        CoroutineScope(Dispatchers.Unconfined),
    )

    private fun verifySessionExpiredPublished(times: Int) {
        coVerify(exactly = times) { sessionExpiredEventHandler.publish(SessionExpiredEvent) }
    }

    private fun request(bearer: String? = OLD_TOKEN, apiMethod: String? = null): Request =
        Request.Builder().url("https://example.com").apply {
            bearer?.let { header("Authorization", "Bearer $it") }
            apiMethod?.let {
                tag(
                    Invocation::class.java,
                    Invocation.of(AnnotatedApi::class.java.getMethod(it), emptyList<Any>())
                )
            }
        }.build()

    private fun response(request: Request, status: Int, body: String = "{}"): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(status)
            .message("message")
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()

    private fun chain(
        request: Request,
        first: Response,
        retried: Response? = null
    ): Interceptor.Chain =
        mockk {
            every { request() } returns request
            every { proceed(any()) } returnsMany listOfNotNull(first, retried)
        }

    @Test
    fun `given success response when intercept then does not refresh`() {
        val request = request()
        val response = response(request, 200)

        val result = interceptor.intercept(chain(request, response))

        assertSame(response, result)
        coVerify(exactly = 0) { tokenRefresher.refresh(any()) }
        verifySessionExpiredPublished(0)
    }

    @Test
    fun `given 401 with empty code and refresh succeeds when intercept then repeats request with new token`() {
        val request = request()
        val retried = response(request, 200)
        val chain = chain(request, response(request, 401), retried)
        coEvery { tokenRefresher.refresh(OLD_TOKEN) } returns TokenRefreshResult.Refreshed(NEW_TOKEN)
        val requests = mutableListOf<Request>()
        every { chain.proceed(capture(requests)) } returnsMany listOf(
            response(request, 401),
            retried
        )

        val result = interceptor.intercept(chain)

        assertSame(retried, result)
        assertEquals("Bearer $NEW_TOKEN", requests.last().header("Authorization"))
        verify(exactly = 2) { chain.proceed(any()) }
        verifySessionExpiredPublished(0)
    }

    @Test
    fun `given session expired code on non 401 status when intercept then refreshes`() {
        val request = request()
        val retried = response(request, 200)
        val chain = chain(request, response(request, 403, SESSION_EXPIRED_BODY), retried)
        coEvery { tokenRefresher.refresh(OLD_TOKEN) } returns TokenRefreshResult.Refreshed(NEW_TOKEN)

        val result = interceptor.intercept(chain)

        assertSame(retried, result)
    }

    @Test
    fun `given 401 with another error code when intercept then does not refresh`() {
        val request = request()
        val response = response(request, 401, """{"code":"E_AUTH_11"}""")

        val result = interceptor.intercept(chain(request, response))

        assertSame(response, result)
        coVerify(exactly = 0) { tokenRefresher.refresh(any()) }
    }

    @Test
    fun `given refresh expired when intercept then returns original response and reports expiry`() {
        val request = request()
        val response = response(request, 401, SESSION_EXPIRED_BODY)
        val chain = chain(request, response)
        coEvery { tokenRefresher.refresh(OLD_TOKEN) } returns TokenRefreshResult.Expired

        val result = interceptor.intercept(chain)

        assertSame(response, result)
        verify(exactly = 1) { chain.proceed(any()) }
        verifySessionExpiredPublished(1)
    }

    @Test
    fun `given session already ended by logout when intercept then returns original response silently`() {
        val request = request()
        val response = response(request, 401, SESSION_EXPIRED_BODY)
        val chain = chain(request, response)
        coEvery { tokenRefresher.refresh(OLD_TOKEN) } returns TokenRefreshResult.Ended

        val result = interceptor.intercept(chain)

        assertSame(response, result)
        verify(exactly = 1) { chain.proceed(any()) }
        verifySessionExpiredPublished(0)
    }

    @Test
    fun `given refresh failed when intercept then throws IOException`() {
        val request = request()
        val chain = chain(request, response(request, 401, SESSION_EXPIRED_BODY))
        coEvery { tokenRefresher.refresh(OLD_TOKEN) } returns TokenRefreshResult.Failed

        assertThrows(IOException::class.java) { interceptor.intercept(chain) }
        verify(exactly = 1) { chain.proceed(any()) }
        verifySessionExpiredPublished(0)
    }

    @Test
    fun `given retried request still expired when intercept then does not refresh again`() {
        val request = request()
        val stillExpired = response(request, 401, SESSION_EXPIRED_BODY)
        val chain = chain(request, response(request, 401, SESSION_EXPIRED_BODY), stillExpired)
        coEvery { tokenRefresher.refresh(OLD_TOKEN) } returns TokenRefreshResult.Refreshed(NEW_TOKEN)

        val result = interceptor.intercept(chain)

        assertSame(stillExpired, result)
        coVerify(exactly = 1) { tokenRefresher.refresh(any()) }
        verifySessionExpiredPublished(1)
    }

    @Test
    fun `given request without bearer token when intercept then does not refresh or report`() {
        val request = request(bearer = null)
        val response = response(request, 401)

        val result = interceptor.intercept(chain(request, response))

        assertSame(response, result)
        coVerify(exactly = 0) { tokenRefresher.refresh(any()) }
        verifySessionExpiredPublished(0)
    }

    @Test
    fun `given endpoint ignoring session expiry when intercept then does not refresh or report`() {
        val request = request(apiMethod = "logout")
        val response = response(request, 401, SESSION_EXPIRED_BODY)

        val result = interceptor.intercept(chain(request, response))

        assertSame(response, result)
        coVerify(exactly = 0) { tokenRefresher.refresh(any()) }
        verifySessionExpiredPublished(0)
    }

    @Test
    fun `given activation endpoint when intercept then reports expiry without refreshing`() {
        val request = request(apiMethod = "createMpin")
        val response = response(request, 401, SESSION_EXPIRED_BODY)

        val result = interceptor.intercept(chain(request, response))

        assertSame(response, result)
        coVerify(exactly = 0) { tokenRefresher.refresh(any()) }
        verifySessionExpiredPublished(1)
    }

    private companion object {
        const val OLD_TOKEN = "old_token"
        const val NEW_TOKEN = "new_token"
        const val SESSION_EXPIRED_BODY = """{"code":"E_AUTH_4"}"""
    }
}
