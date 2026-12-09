package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class DeviceRemoteDataSourceTest {

    private val apiClient: DeviceApiClient = mockk()
    private lateinit var remoteDataSource: DeviceRemoteDataSourceImpl

    @Before
    fun setUp() {
        remoteDataSource = DeviceRemoteDataSourceImpl(apiClient)
    }

    @Test
    fun `given apiClient returns success when updatePushToken called then returns ApiResponse`() =
        runTest {
            // Given
            val request = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_123",
                platform = "ANDROID",
                permissionGranted = true,
            )
            val expectedResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = PushFcmTokenResponse(registered = true),
            )
            coEvery { apiClient.updatePushToken(request) } returns Response.success(expectedResponse)

            // When
            val result = remoteDataSource.updatePushToken(request)

            // Then
            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) { apiClient.updatePushToken(request) }
        }

    @Test
    fun `given apiClient returns error when updatePushToken called then throws ApiException`() =
        runTest {
            // Given
            val request = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_123",
                platform = "ANDROID",
                permissionGranted = true,
            )
            coEvery { apiClient.updatePushToken(request) } returns Response.error(
                400,
                "Bad Request".toResponseBody(null),
            )

            // When & Then
            assertThrows(ApiException::class.java) {
                kotlinx.coroutines.runBlocking {
                    remoteDataSource.updatePushToken(request)
                }
            }
            coVerify(exactly = 1) { apiClient.updatePushToken(request) }
        }
}

