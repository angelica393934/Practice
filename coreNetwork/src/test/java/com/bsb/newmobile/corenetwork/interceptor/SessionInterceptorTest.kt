package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.corenetwork.session.SessionStore
import com.bsb.newmobile.corenetwork.session.TokenRefreshResult
import com.bsb.newmobile.corenetwork.session.TokenRefresher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.Invocation
import java.io.IOException

class SessionInterceptorTest {

    private interface AnnotatedApi {
        @NoSessionAuth
        fun generateAnonymousSession()

        @IgnoreSessionExpiry
        fun logout()

        @ActivationAuth
        fun createMpin()
    }

    private val sessionStore: SessionStore = mockk()
    private val tokenRefresher: TokenRefresher = mockk()
    private val interceptor = SessionInterceptor(sessionStore, tokenRefresher)
    private val sentRequest = slot<Request>()

    @Before
    fun setUp() {
        coEvery { sessionStore.accessToken() } returns null
        coEvery { sessionStore.activationToken() } returns null
    }

    private fun chain(apiMethod: String? = null): Interceptor.Chain {
        val request = Request.Builder().url("https://example.com").apply {
            apiMethod?.let {
                tag(
                    Invocation::class.java,
                    Invocation.of(AnnotatedApi::class.java.getMethod(it), emptyList<Any>())
                )
            }
        }.build()
        return mockk {
            every { request() } returns request
            every { proceed(capture(sentRequest)) } answers {
                Response.Builder()
                    .request(firstArg())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("message")
                    .build()
            }
        }
    }

    @Test
    fun `given stored token when intercept then sends it without restoring`() {
        coEvery { sessionStore.accessToken() } returns TOKEN

        interceptor.intercept(chain())

        assertEquals("Bearer $TOKEN", sentRequest.captured.header("Authorization"))
        coVerify(exactly = 0) { tokenRefresher.restore() }
    }

    @Test
    fun `given no stored token when intercept then sends restored token`() {
        coEvery { tokenRefresher.restore() } returns TokenRefreshResult.Refreshed(TOKEN)

        interceptor.intercept(chain())

        assertEquals("Bearer $TOKEN", sentRequest.captured.header("Authorization"))
    }

    @Test
    fun `given empty stored token when intercept then restores`() {
        coEvery { sessionStore.accessToken() } returns ""
        coEvery { tokenRefresher.restore() } returns TokenRefreshResult.Refreshed(TOKEN)

        interceptor.intercept(chain())

        assertEquals("Bearer $TOKEN", sentRequest.captured.header("Authorization"))
    }

    @Test
    fun `given restore expired when intercept then sends request without token`() {
        coEvery { tokenRefresher.restore() } returns TokenRefreshResult.Expired

        interceptor.intercept(chain())

        assertNull(sentRequest.captured.header("Authorization"))
    }

    @Test
    fun `given restore failed when intercept then throws IOException without sending`() {
        coEvery { tokenRefresher.restore() } returns TokenRefreshResult.Failed
        val chain = chain()

        assertThrows(IOException::class.java) { interceptor.intercept(chain) }
        verify(exactly = 0) { chain.proceed(any()) }
    }

    @Test
    fun `given no session auth endpoint when intercept then does not restore`() {
        interceptor.intercept(chain(apiMethod = "generateAnonymousSession"))

        coVerify(exactly = 0) { tokenRefresher.restore() }
    }

    @Test
    fun `given endpoint ignoring session expiry when intercept then does not restore`() {
        interceptor.intercept(chain(apiMethod = "logout"))

        coVerify(exactly = 0) { tokenRefresher.restore() }
    }

    @Test
    fun `given activation endpoint when intercept then sends activation token`() {
        coEvery { sessionStore.activationToken() } returns "activation"

        interceptor.intercept(chain(apiMethod = "createMpin"))

        assertEquals("Bearer activation", sentRequest.captured.header("Authorization"))
    }

    @Test
    fun `given activation endpoint without token when intercept then does not restore`() {
        interceptor.intercept(chain(apiMethod = "createMpin"))

        coVerify(exactly = 0) { tokenRefresher.restore() }
    }

    private companion object {
        const val TOKEN = "token"
    }
}
