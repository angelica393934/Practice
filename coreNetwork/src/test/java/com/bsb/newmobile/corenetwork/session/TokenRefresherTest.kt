package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.request.RefreshTokenRequest
import com.bsb.newmobile.corenetwork.model.response.RefreshTokenDataResponse
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class TokenRefresherTest {

    private val apiClient: RefreshTokenApiClient = mockk()
    private val dataStore: SecuredPreferenceDataStore = mockk(relaxed = true)
    private val anonymousTokenGenerator: AnonymousTokenGenerator = mockk()
    private val refresher = TokenRefresherImpl(apiClient, anonymousTokenGenerator, dataStore)

    @Before
    fun setUp() {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns "old_refresh"
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns "old_access"
        every { dataStore.observeOrNull(TokenKeys.AUTH_TOKEN) } returns flowOf("new_access")
    }

    private fun success(
        accessToken: String? = "new_access",
        refreshToken: String? = "new_refresh"
    ) =
        Response.success(
            ApiResponse(
                data = RefreshTokenDataResponse(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    expiresIn = 900
                )
            )
        )

    private fun error(status: Int) = Response.error<ApiResponse<RefreshTokenDataResponse>>(
        status,
        "{}".toResponseBody("application/json".toMediaType())
    )

    @Test
    fun `given valid refresh token when refresh then saves new tokens`() = runTest {
        coEvery { apiClient.refreshToken(RefreshTokenRequest("old_refresh")) } returns success()

        val result = refresher.refresh("old_access")

        assertEquals(TokenRefreshResult.Refreshed("new_access"), result)
        coVerify(exactly = 1) { dataStore.save(TokenKeys.AUTH_TOKEN, "new_access") }
        coVerify(exactly = 1) { dataStore.save(TokenKeys.REFRESH_TOKEN, "new_refresh") }
    }

    @Test
    fun `given no rotated refresh token when refresh then keeps stored refresh token`() = runTest {
        coEvery { apiClient.refreshToken(any()) } returns success(refreshToken = null)

        refresher.refresh("old_access")

        coVerify(exactly = 0) { dataStore.save(TokenKeys.REFRESH_TOKEN, any()) }
    }

    @Test
    fun `given no refresh token when refresh then renews anonymous token`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        coEvery { anonymousTokenGenerator.renew() } returns "new_anon"

        val result = refresher.refresh("old_access")

        assertEquals(TokenRefreshResult.Refreshed("new_anon"), result)
        coVerify(exactly = 0) { apiClient.refreshToken(any()) }
    }

    @Test
    fun `given no refresh token and empty anonymous token when refresh then expired`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        coEvery { anonymousTokenGenerator.renew() } returns ""

        assertEquals(TokenRefreshResult.Expired, refresher.refresh("old_access"))
    }

    @Test
    fun `given no connection when renewing anonymous token then failed`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        coEvery { anonymousTokenGenerator.renew() } throws IOException("no route")

        assertEquals(TokenRefreshResult.Failed, refresher.refresh("old_access"))
    }

    @Test
    fun `given session cleared by logout when refresh then expired without new anonymous token`() =
        runTest {
            every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
            every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns null

            assertEquals(TokenRefreshResult.Expired, refresher.refresh("old_access"))
            coVerify(exactly = 0) { anonymousTokenGenerator.renew() }
            coVerify(exactly = 0) { apiClient.refreshToken(any()) }
        }

    @Test
    fun `given anonymous token already renewed when refresh then does not renew again`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns "new_anon"

        assertEquals(TokenRefreshResult.Refreshed("new_anon"), refresher.refresh("old_access"))
        coVerify(exactly = 0) { anonymousTokenGenerator.renew() }
    }

    @Test
    fun `given token already renewed when refresh then returns stored token without calling api`() =
        runTest {
            every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns "renewed_access"

            val result = refresher.refresh("old_access")

            assertEquals(TokenRefreshResult.Refreshed("renewed_access"), result)
            coVerify(exactly = 0) { apiClient.refreshToken(any()) }
        }

    @Test
    fun `given concurrent refreshes when refresh then calls api once`() = runTest {
        val storedAccessToken = MutableStateFlow("old_access")
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } answers { storedAccessToken.value }
        every { dataStore.observeOrNull(TokenKeys.AUTH_TOKEN) } returns storedAccessToken
        coEvery { dataStore.save(TokenKeys.AUTH_TOKEN, any()) } answers {
            storedAccessToken.value = secondArg()
        }
        coEvery { apiClient.refreshToken(any()) } coAnswers {
            delay(100)
            success()
        }

        val results = List(3) { async { refresher.refresh("old_access") } }.map { it.await() }

        results.forEach { assertEquals(TokenRefreshResult.Refreshed("new_access"), it) }
        coVerify(exactly = 1) { apiClient.refreshToken(any()) }
    }

    @Test
    fun `given logout during refresh when refresh then does not save tokens`() = runTest {
        coEvery { apiClient.refreshToken(any()) } coAnswers {
            every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
            success()
        }

        val result = refresher.refresh("old_access")

        assertEquals(TokenRefreshResult.Expired, result)
        coVerify(exactly = 0) { dataStore.save(TokenKeys.AUTH_TOKEN, any()) }
    }

    @Test
    fun `given empty access token when refresh then expired`() = runTest {
        coEvery { apiClient.refreshToken(any()) } returns success(accessToken = null)

        assertEquals(TokenRefreshResult.Expired, refresher.refresh("old_access"))
    }

    @Test
    fun `given client error when refresh then expired`() = runTest {
        coEvery { apiClient.refreshToken(any()) } returns error(401)

        assertEquals(TokenRefreshResult.Expired, refresher.refresh("old_access"))
    }

    @Test
    fun `given rate limit when refresh then failed`() = runTest {
        coEvery { apiClient.refreshToken(any()) } returns error(429)

        assertEquals(TokenRefreshResult.Failed, refresher.refresh("old_access"))
    }

    @Test
    fun `given server error when refresh then failed`() = runTest {
        coEvery { apiClient.refreshToken(any()) } returns error(500)

        assertEquals(TokenRefreshResult.Failed, refresher.refresh("old_access"))
    }

    @Test
    fun `given network failure when refresh then failed`() = runTest {
        coEvery { apiClient.refreshToken(any()) } throws IOException("no route")

        assertEquals(TokenRefreshResult.Failed, refresher.refresh("old_access"))
    }

    @Test
    fun `given no tokens when restore then renews anonymous token`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns null
        coEvery { anonymousTokenGenerator.renew() } returns "new_anon"

        assertEquals(TokenRefreshResult.Refreshed("new_anon"), refresher.restore())
    }

    @Test
    fun `given session already restored when restore then does not renew again`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns "new_anon"

        assertEquals(TokenRefreshResult.Refreshed("new_anon"), refresher.restore())
        coVerify(exactly = 0) { anonymousTokenGenerator.renew() }
    }

    @Test
    fun `given leftover refresh token without access token when restore then renews anonymous token`() =
        runTest {
            every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns null
            coEvery { anonymousTokenGenerator.renew() } returns "new_anon"

            assertEquals(TokenRefreshResult.Refreshed("new_anon"), refresher.restore())
            coVerify(exactly = 0) { apiClient.refreshToken(any()) }
        }

    @Test
    fun `given no connection when restore then failed`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns null
        coEvery { anonymousTokenGenerator.renew() } throws IOException("no route")

        assertEquals(TokenRefreshResult.Failed, refresher.restore())
    }

    @Test
    fun `given restore failed when restore again then renews anonymous token`() = runTest {
        every { dataStore.getEager(TokenKeys.REFRESH_TOKEN) } returns null
        every { dataStore.getEager(TokenKeys.AUTH_TOKEN) } returns null
        coEvery { anonymousTokenGenerator.renew() } throws IOException("no route") andThen "new_anon"

        assertEquals(TokenRefreshResult.Failed, refresher.restore())
        assertEquals(TokenRefreshResult.Refreshed("new_anon"), refresher.restore())
    }
}
