package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import com.bsb.newmobile.shared.data.remote.DeviceRemoteDataSource
import com.bsb.newmobile.shared.domain.repository.DeviceRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DeviceRepositoryImplTest {

    private val remoteDataSource: DeviceRemoteDataSource = mockk()
    private lateinit var repository: DeviceRepository

    @Before
    fun setUp() {
        repository = DeviceRepositoryImpl(remoteDataSource)
    }

    @Test
    fun `given remoteDataSource returns success when updatePushToken with request then returns success Result`() =
        runTest {
            // Given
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

            // When
            val result = repository.updatePushToken(request)

            // Then
            assertTrue(result.isSuccess)
            val domain = result.getOrNull()
            assertEquals(true, domain?.registered)
            coVerify(exactly = 1) { remoteDataSource.updatePushToken(request) }
        }

    @Test
    fun `given remoteDataSource returns success when updatePushToken with parameters then returns success Result`() =
        runTest {
            // Given
            val expectedRequest = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_456",
                platform = "ANDROID",
                permissionGranted = true,
            )
            val apiResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = PushFcmTokenResponse(registered = true),
            )
            coEvery { remoteDataSource.updatePushToken(expectedRequest) } returns apiResponse

            // When
            val result = repository.updatePushToken(
                pushToken = "sample_fcm_token_456",
                platform = "ANDROID",
                permissionGranted = true,
            )

            // Then
            assertTrue(result.isSuccess)
            val domain = result.getOrNull()
            assertEquals(true, domain?.registered)
            coVerify(exactly = 1) { remoteDataSource.updatePushToken(expectedRequest) }
        }

    @Test
    fun `given remoteDataSource throws ApiException when updatePushToken called then returns failure Result`() =
        runTest {
            // Given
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

            // When
            val result = repository.updatePushToken(request)

            // Then
            assertFalse(result.isSuccess)
            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is ApiException)
            coVerify(exactly = 1) { remoteDataSource.updatePushToken(request) }
        }

    @Test
    fun `given remoteDataSource throws CancellationException when updatePushToken called then rethrows exception`() =
        runTest {
            // Given
            val request = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_123",
                platform = "ANDROID",
                permissionGranted = true,
            )
            coEvery { remoteDataSource.updatePushToken(request) } throws CancellationException("Job was cancelled")

            // When & Then
            assertThrows(CancellationException::class.java) {
                kotlinx.coroutines.runBlocking {
                    repository.updatePushToken(request)
                }
            }
            coVerify(exactly = 1) { remoteDataSource.updatePushToken(request) }
        }
}

