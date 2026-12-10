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

class SharedRemoteDataSourceTest {

    private val apiClient: SharedApiClient = mockk()
    private lateinit var remoteDataSource: SharedRemoteDataSourceImpl

    @Before
    fun setUp() {
        remoteDataSource = SharedRemoteDataSourceImpl(apiClient)
    }

    @Test
    fun `given apiClient returns success when updatePushToken called then returns ApiResponse`() =
        runTest {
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

            val result = remoteDataSource.updatePushToken(request)

            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) { apiClient.updatePushToken(request) }
        }

    @Test
    fun `given apiClient returns error when updatePushToken called then throws ApiException`() =
        runTest {
            val request = PushFcmTokenRequest(
                pushToken = "sample_fcm_token_123",
                platform = "ANDROID",
                permissionGranted = true,
            )
            coEvery { apiClient.updatePushToken(request) } returns Response.error(
                400,
                "Bad Request".toResponseBody(null),
            )

            assertThrows(ApiException::class.java) {
                kotlinx.coroutines.runBlocking {
                    remoteDataSource.updatePushToken(request)
                }
            }
            coVerify(exactly = 1) { apiClient.updatePushToken(request) }
        }
}
