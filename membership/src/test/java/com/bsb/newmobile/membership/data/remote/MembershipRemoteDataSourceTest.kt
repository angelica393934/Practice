package com.bsb.newmobile.membership.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.membership.data.model.request.CreateCredentialsRequest
import com.bsb.newmobile.membership.data.model.request.LoginRequest
import com.bsb.newmobile.membership.data.model.request.SetLoginPinRequest
import com.bsb.newmobile.membership.data.model.response.CreateCredentialsDataResponse
import com.bsb.newmobile.membership.data.model.response.CustomerResponse
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.model.response.SetLoginPinDataResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class MembershipRemoteDataSourceTest {

    private val apiClient: MembershipApiClient = mockk()
    private lateinit var remoteDataSource: MembershipRemoteDataSourceImpl

    @Before
    fun setUp() {
        remoteDataSource = MembershipRemoteDataSourceImpl(apiClient)
    }

    @Test
    fun `given apiClient returns success when login called then returns result`() = runTest {
        val loginReq =
            LoginRequest(method = "PASSWORD", userId = "robet01", password = "secretPassword")
        val expectedResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = LoginDataResponse(
                accessToken = "token",
                refreshToken = "rt",
                expiresIn = 900,
                customer = CustomerResponse("Robet", "0813 **** 5566")
            )
        )
        coEvery { apiClient.login(any(), any(), any(), loginReq) } returns Response.success(
            expectedResponse
        )

        val result = remoteDataSource.login(loginReq)
        assertEquals(expectedResponse, result)
        coVerify(exactly = 1) { apiClient.login(any(), any(), any(), loginReq) }
    }

    @Test
    fun `given apiClient returns success when setLoginPin called then returns result`() = runTest {
        val expectedResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = SetLoginPinDataResponse(loginPinEnabled = true)
        )
        coEvery {
            apiClient.setLoginPin(any(), any(), any(), SetLoginPinRequest("246813"))
        } returns Response.success(expectedResponse)

        val result = remoteDataSource.setLoginPin("246813")
        assertEquals(expectedResponse, result)
        coVerify(exactly = 1) {
            apiClient.setLoginPin(any(), any(), any(), SetLoginPinRequest("246813"))
        }
    }

    @Test
    fun `given apiClient returns success when createCredentials called then returns result`() =
        runTest {
            val expectedResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = CreateCredentialsDataResponse(userId = "robet01")
            )
            coEvery {
                apiClient.createCredentials(CreateCredentialsRequest("Rahasia123!"))
            } returns Response.success(expectedResponse)

            val result = remoteDataSource.createCredentials("robet01", "Rahasia123!")
            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) {
                apiClient.createCredentials(CreateCredentialsRequest("Rahasia123!"))
            }
        }
}
