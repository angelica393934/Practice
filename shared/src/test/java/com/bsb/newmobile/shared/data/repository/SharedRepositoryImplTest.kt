package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import com.bsb.newmobile.corenetwork.session.AnonymousTokenGenerator
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.shared.data.model.response.ProfileResponse
import com.bsb.newmobile.shared.data.remote.SharedApiClient
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class SharedRepositoryImplTest {

    private val apiClient: SharedApiClient = mockk()
    private val anonymousTokenGenerator: AnonymousTokenGenerator = mockk()
    private val securedPreferenceDataStore: SecuredPreferenceDataStore = mockk(relaxed = true)
    private lateinit var repository: SharedRepositoryImpl

    @Before
    fun setUp() {
        repository =
            SharedRepositoryImpl(apiClient, anonymousTokenGenerator, securedPreferenceDataStore)
    }

    @Test
    fun `when generateAnonymousToken called then delegates to generator and maps session`() =
        runTest {
            coEvery { anonymousTokenGenerator.generate(true) } returns AnonymousSessionDataResponse(
                accessToken = "anon_6f1c2e9a4b7d40c8a1f5e3b2d9c8a7e6",
                tokenType = "Bearer",
                expiresIn = 900,
                expiredAt = "1755639300"
            )

            val result = repository.generateAnonymousToken()
            assertEquals("anon_6f1c2e9a4b7d40c8a1f5e3b2d9c8a7e6", result.accessToken)
            assertEquals("Bearer", result.tokenType)
            assertEquals(900, result.expiresIn)
            assertEquals("1755639300", result.expiredAt)
            coVerify(exactly = 1) { anonymousTokenGenerator.generate(true) }
        }

    @Test
    fun `when logout called then calls api and clears tokens`() = runTest {
        // Given
        coEvery { apiClient.logout() } returns Response.success(
            ApiResponse(
                success = true,
                code = "OK"
            )
        )

        // When
        repository.logout()

        // Then
        coVerify(exactly = 1) { apiClient.logout() }
        coVerify(exactly = 1) {
            securedPreferenceDataStore.remove(
                TokenKeys.AUTH_TOKEN,
                TokenKeys.REFRESH_TOKEN,
                TokenKeys.ACTIVATION_TOKEN
            )
        }
    }

    @Test
    fun `given logout api fails when logout called then still clears tokens and rethrows`() =
        runTest {
            // Given
            coEvery { apiClient.logout() } throws ApiException(
                httpStatusCode = 500,
                message = "Server error"
            )

            // When
            try {
                repository.logout()
                fail("Expected ApiException")
            } catch (e: ApiException) {
                // Then
                coVerify(exactly = 1) {
                    securedPreferenceDataStore.remove(
                        TokenKeys.AUTH_TOKEN,
                        TokenKeys.REFRESH_TOKEN,
                        TokenKeys.ACTIVATION_TOKEN
                    )
                }
            }
        }

    @Test
    fun `when getProfile called then returns mapped profile`() = runTest {
        // Given
        val apiResponse = ApiResponse(
            success = true,
            code = "OK",
            data = ProfileResponse(
                name = "Robet Davis Chaniago",
                maskedPhone = "0813****5566",
                photoUrl = "https://cdn.example.com/avatar.png",
                biometricEnabled = true,
                loginPinEnabled = null
            )
        )
        coEvery { apiClient.getProfile() } returns Response.success(apiResponse)

        // When
        val result = repository.getProfile()

        // Then
        assertEquals("Robet Davis Chaniago", result.name)
        assertEquals("0813****5566", result.maskedPhone)
        assertEquals("https://cdn.example.com/avatar.png", result.photoUrl)
        assertTrue(result.biometricEnabled)
        assertEquals(false, result.loginPinEnabled)
        coVerify(exactly = 1) { apiClient.getProfile() }
    }
}
