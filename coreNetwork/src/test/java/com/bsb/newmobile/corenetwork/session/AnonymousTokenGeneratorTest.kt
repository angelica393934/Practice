package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class AnonymousTokenGeneratorTest {

    private val apiClient: AnonymousTokenApiClient = mockk()
    private val renewalApiClient: AnonymousTokenApiClient = mockk()
    private val dataStore: SecuredPreferenceDataStore = mockk(relaxed = true)
    private val generator = AnonymousTokenGeneratorImpl({ apiClient }, renewalApiClient, dataStore)

    private fun success(accessToken: String? = "new_anon") = Response.success(
        ApiResponse(data = AnonymousSessionDataResponse(accessToken = accessToken))
    )

    @Before
    fun setUp() {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        every { dataStore.observeOrNull(TokenKeys.AUTH_TOKEN) } returns flowOf("new_anon")
        every { dataStore.observeOrNull(TokenKeys.REFRESH_TOKEN) } returns flowOf(null)
    }

    @Test
    fun `given leftover refresh token when generate then removes it and saves access token`() =
        runTest {
            every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns "old_refresh"
            coEvery { apiClient.generateAnonymousSession(any()) } returns success()

            generator.generate()

            coVerify(exactly = 1) { dataStore.remove(TokenKeys.REFRESH_TOKEN) }
            coVerify(exactly = 1) { dataStore.save(TokenKeys.AUTH_TOKEN, "new_anon") }
        }

    @Test
    fun `given no wait for connection when generate then uses call without retry`() = runTest {
        coEvery { apiClient.generateAnonymousSessionWithoutRetry(any()) } returns success()

        generator.generate(waitForConnection = false)

        coVerify(exactly = 0) { apiClient.generateAnonymousSession(any()) }
    }

    @Test
    fun `when renew then uses renewal client and removes refresh token`() = runTest {
        coEvery { renewalApiClient.generateAnonymousSessionWithoutRetry(any()) } returns success()

        assertEquals("new_anon", generator.renew())

        coVerify(exactly = 0) { apiClient.generateAnonymousSessionWithoutRetry(any()) }
        coVerify(exactly = 1) { dataStore.remove(TokenKeys.REFRESH_TOKEN) }
    }

    @Test
    fun `given login during call when renew then keeps login tokens`() = runTest {
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns "login_access"
        coEvery { renewalApiClient.generateAnonymousSessionWithoutRetry(any()) } coAnswers {
            every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns "login_refresh"
            success()
        }

        assertEquals("login_access", generator.renew())

        coVerify(exactly = 0) { dataStore.remove(TokenKeys.REFRESH_TOKEN) }
        coVerify(exactly = 0) { dataStore.save(TokenKeys.AUTH_TOKEN, any()) }
    }

    @Test
    fun `given empty access token when renew then keeps stored tokens`() = runTest {
        coEvery { renewalApiClient.generateAnonymousSessionWithoutRetry(any()) } returns
                success(accessToken = null)

        assertEquals("", generator.renew())

        coVerify(exactly = 0) { dataStore.save(TokenKeys.AUTH_TOKEN, any()) }
    }
}
