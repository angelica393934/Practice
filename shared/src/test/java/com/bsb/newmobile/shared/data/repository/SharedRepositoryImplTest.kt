package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import com.bsb.newmobile.corenetwork.session.AnonymousTokenGenerator
import com.bsb.newmobile.corenetwork.session.SessionStore
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.response.ProfileResponse
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse
import com.bsb.newmobile.shared.data.remote.SharedRemoteDataSource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class SharedRepositoryImplTest {

    private val remoteDataSource: SharedRemoteDataSource = mockk()
    private val anonymousTokenGenerator: AnonymousTokenGenerator = mockk()
    private val securedPreferenceDataStore: SecuredPreferenceDataStore = mockk(relaxed = true)
    private lateinit var repository: SharedRepositoryImpl

    @Before
    fun setUp() {
        repository =
            SharedRepositoryImpl(remoteDataSource, anonymousTokenGenerator, sessionStore)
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
    fun `when logout called then calls remoteDataSource and clears tokens`() = runTest {
        // Given
        coEvery { remoteDataSource.logout() } returns ApiResponse(
            success = true,
            code = "OK"
        )

        // When
        repository.logout()

        // Then
        coVerify(exactly = 1) { remoteDataSource.logout() }
        coVerify(exactly = 1) {
            sessionStore.clear()
        }
    }

    @Test
    fun `given logout api fails when logout called then still clears tokens and rethrows`() =
        runTest {
            // Given
            coEvery { remoteDataSource.logout() } throws ApiException(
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
                    sessionStore.clear()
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
        coEvery { remoteDataSource.getProfile() } returns apiResponse

        // When
        val result = repository.getProfile()

        // Then
        assertEquals("Robet Davis Chaniago", result.name)
        assertEquals("0813****5566", result.maskedPhone)
        assertEquals("https://cdn.example.com/avatar.png", result.photoUrl)
        assertTrue(result.biometricEnabled)
        assertEquals(false, result.loginPinEnabled)
        coVerify(exactly = 1) { remoteDataSource.getProfile() }
    }

    @Test
    fun `when getAccounts succeeds then returns domain accounts`() = runTest {
        val mockResponse = BaseResponse(
            data = UserAccountListResponse(
                items = listOf(
                    UserAccountItemResponse(
                        accountNumber = "1988877771",
                        ownerName = "ROBET DAVIS CHANIAGO",
                        accountType = "SAVINGS",
                        productName = "Simpeda",
                        currency = "IDR",
                        balance = "1245000.00",
                        isPrimary = true,
                    )
                )
            )
        )
        coEvery { remoteDataSource.getAccounts() } returns mockResponse

        val result = repository.getAccounts()

        assertTrue(result.isSuccess)
        val accounts = result.getOrNull()
        assertEquals(1, accounts?.size)
        assertEquals("1988877771", accounts?.first()?.accountNumber)
        assertTrue(accounts?.first()?.isPrimary == true)
    }

    @Test
    fun `when setPrimaryAccount succeeds then returns domain result`() = runTest {
        val mockResponse = BaseResponse(
            data = SetPrimaryAccountResponse(
                accountNumber = "1988877165",
                isPrimary = true,
            )
        )
        coEvery { remoteDataSource.setPrimaryAccount("1988877165") } returns mockResponse

        val result = repository.setPrimaryAccount("1988877165")

        assertTrue(result.isSuccess)
        val data = result.getOrNull()
        assertEquals("1988877165", data?.accountNumber)
        assertTrue(data?.isPrimary == true)
    }

    @Test
    fun `isBalanceVisible defaults to false and setBalanceVisible updates state`() = runTest {
        assertFalse(repository.isBalanceVisible.value)

        repository.setBalanceVisible(true)
        assertTrue(repository.isBalanceVisible.value)

        repository.setBalanceVisible(false)
        assertFalse(repository.isBalanceVisible.value)
    }

    @Test
    fun `given remoteDataSource returns success when updatePushToken with request then returns success Result`() =
        runTest {
            val request = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_123",
                platform = "ANDROID",
                permissionGranted = true,
            )
            val apiResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = PushFcmTokenResponse(registered = true),
            )
            coEvery { remoteDataSource.updatePushToken(request) } returns apiResponse

            val result = repository.updatePushToken(request)

            assertTrue(result.isSuccess)
            val domain = result.getOrNull()
            assertEquals(true, domain?.registered)
            coVerify(exactly = 1) { remoteDataSource.updatePushToken(request) }
        }

    @Test
    fun `given remoteDataSource throws ApiException when updatePushToken called then returns failure Result`() =
        runTest {
            val request = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_123",
                platform = "ANDROID",
                permissionGranted = true,
            )
            coEvery { remoteDataSource.updatePushToken(request) } throws ApiException(
                code = "E400",
                message = "Invalid token",
                httpStatusCode = 400,
            )

            val result = repository.updatePushToken(request)

            assertFalse(result.isSuccess)
            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is ApiException)
            coVerify(exactly = 1) { remoteDataSource.updatePushToken(request) }
        }

    @Test
    fun `given remoteDataSource throws CancellationException when updatePushToken called then rethrows exception`() =
        runTest {
            val request = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_123",
                platform = "ANDROID",
                permissionGranted = true,
            )
            coEvery { remoteDataSource.updatePushToken(request) } throws CancellationException("Job was cancelled")

            assertThrows(CancellationException::class.java) {
                kotlinx.coroutines.runBlocking {
                    repository.updatePushToken(request)
                }
            }
            coVerify(exactly = 1) { remoteDataSource.updatePushToken(request) }
        }
}
