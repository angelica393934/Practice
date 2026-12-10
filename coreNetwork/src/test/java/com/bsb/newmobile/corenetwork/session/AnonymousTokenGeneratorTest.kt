package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class AnonymousTokenGeneratorTest {

    private val apiClient: AnonymousTokenApiClient = mockk()
    private val renewalApiClient: AnonymousTokenApiClient = mockk()
    private val sessionStore: SessionStore = mockk(relaxed = true)
    private val generator = AnonymousTokenGeneratorImpl({ apiClient }, renewalApiClient, sessionStore)

    private fun success(accessToken: String? = "new_anon") = Response.success(
        ApiResponse(data = AnonymousSessionDataResponse(accessToken = accessToken))
    )

    @Before
    fun setUp() {
        coEvery { sessionStore.refreshToken() } returns null
        coEvery { sessionStore.saveAnonymous(any(), any()) } answers { firstArg() }
    }

    @Test
    fun `given leftover refresh token when generate then saves anonymous session against it`() =
        runTest {
            coEvery { sessionStore.refreshToken() } returns "old_refresh"
            coEvery { apiClient.generateAnonymousSession(any()) } returns success()

            val result = generator.generate()

            assertEquals("new_anon", result?.accessToken)
            coVerify(exactly = 1) { sessionStore.saveAnonymous("new_anon", "old_refresh") }
        }

    @Test
    fun `given no wait for connection when generate then uses call without retry`() = runTest {
        coEvery { apiClient.generateAnonymousSessionWithoutRetry(any()) } returns success()

        generator.generate(waitForConnection = false)

        coVerify(exactly = 0) { apiClient.generateAnonymousSession(any()) }
    }

    @Test
    fun `when renew then uses renewal client and returns token in use`() = runTest {
        coEvery { renewalApiClient.generateAnonymousSessionWithoutRetry(any()) } returns success()

        assertEquals("new_anon", generator.renew())

        coVerify(exactly = 0) { apiClient.generateAnonymousSessionWithoutRetry(any()) }
        coVerify(exactly = 1) { sessionStore.saveAnonymous("new_anon", null) }
    }

    @Test
    fun `given login during call when renew then returns login token`() = runTest {
        coEvery { renewalApiClient.generateAnonymousSessionWithoutRetry(any()) } returns success()
        coEvery { sessionStore.saveAnonymous("new_anon", null) } returns "login_access"

        assertEquals("login_access", generator.renew())
    }

    @Test
    fun `given empty access token when renew then passes empty token`() = runTest {
        coEvery { renewalApiClient.generateAnonymousSessionWithoutRetry(any()) } returns
                success(accessToken = null)

        assertEquals("", generator.renew())

        coVerify(exactly = 1) { sessionStore.saveAnonymous("", null) }
    }
}
