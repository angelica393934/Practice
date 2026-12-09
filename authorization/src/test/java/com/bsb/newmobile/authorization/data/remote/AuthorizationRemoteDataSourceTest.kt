package com.bsb.newmobile.authorization.data.remote

import com.bsb.newmobile.authorization.data.model.request.CreateMpinRequest
import com.bsb.newmobile.authorization.data.model.request.DeviceKeyRequest
import com.bsb.newmobile.authorization.data.model.request.EnableBiometricRequest
import com.bsb.newmobile.authorization.data.model.request.RequestActivationOtpRequest
import com.bsb.newmobile.authorization.data.model.response.BiometricDataResponse
import com.bsb.newmobile.authorization.data.model.response.CustomerResponse
import com.bsb.newmobile.authorization.data.model.response.MpinDataResponse
import com.bsb.newmobile.authorization.data.model.response.OtpDataResponse
import com.bsb.newmobile.corenetwork.model.ApiResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class AuthorizationRemoteDataSourceTest {

    private val apiClient: AuthorizationApiClient = mockk()
    private lateinit var remoteDataSource: AuthorizationRemoteDataSourceImpl

    @Before
    fun setUp() {
        remoteDataSource = AuthorizationRemoteDataSourceImpl(apiClient)
    }

    @Test
    fun `given apiClient returns success when requestActivationOtp called then returns result`() =
        runTest {
            val expectedResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = OtpDataResponse(
                    otpRef = "otp_123",
                    maskedPhone = "0812 **** 2331",
                    expiresIn = 300,
                    resendIn = 60
                )
            )
            coEvery { apiClient.requestActivationOtp(RequestActivationOtpRequest("081288782331")) } returns Response.success(
                expectedResponse
            )

            val result = remoteDataSource.requestActivationOtp("081288782331")
            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) { apiClient.requestActivationOtp(RequestActivationOtpRequest("081288782331")) }
        }

    @Test
    fun `given apiClient returns success when createMpin called then returns result`() = runTest {
        val expectedResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = MpinDataResponse(
                activated = true,
                accessToken = "token",
                refreshToken = "rt",
                expiresIn = 900,
                customer = CustomerResponse("Robet", "0813 **** 5566")
            )
        )
        coEvery { apiClient.createMpin(CreateMpinRequest("135790", DeviceKeyRequest.Default)) } returns Response.success(
            expectedResponse
        )

        val result = remoteDataSource.createMpin("135790")
        assertEquals(expectedResponse, result)
        coVerify(exactly = 1) { apiClient.createMpin(CreateMpinRequest("135790", DeviceKeyRequest.Default)) }
    }

    @Test
    fun `given apiClient returns success when enableBiometric called then returns result`() =
        runTest {
            val expectedResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = BiometricDataResponse(biometricEnabled = true)
            )
            coEvery {
                apiClient.enableBiometric(
                    any(),
                    any(),
                    any(),
                    EnableBiometricRequest(
                        "key",
                        "ES256",
                        "FACE",
                    )
                )
            } returns Response.success(expectedResponse)

            val result = remoteDataSource.enableBiometric("key", "ES256", "FACE")
            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) {
                apiClient.enableBiometric(
                    any(),
                    any(),
                    any(),
                    EnableBiometricRequest(
                        "key",
                        "ES256",
                        "FACE",
                    )
                )
            }
        }

    @Test
    fun `given apiClient returns success when disableBiometric called then returns result`() =
        runTest {
            val expectedResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = BiometricDataResponse(biometricEnabled = false)
            )
            coEvery { apiClient.disableBiometric() } returns Response.success(expectedResponse)

            val result = remoteDataSource.disableBiometric()
            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) { apiClient.disableBiometric() }
        }
}
