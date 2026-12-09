package com.bsb.newmobile.dashboard.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.dashboard.data.model.response.AccountResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationItemResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationMetadataResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class DashboardRemoteDataSourceTest {

    private val apiClient: DashboardApiClient = mockk()
    private lateinit var remoteDataSource: DashboardRemoteDataSourceImpl

    @Before
    fun setUp() {
        remoteDataSource = DashboardRemoteDataSourceImpl(apiClient)
    }

    @Test
    fun `given apiClient returns success when getPrimaryAccount called then returns result`() =
        runTest {
            // Given
            val expectedResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = AccountResponse(accountNumber = "198887777", balance = "1245000.00")
            )
            coEvery { apiClient.getPrimaryAccount() } returns Response.success(expectedResponse)

            // When
            val result = remoteDataSource.getPrimaryAccount()

            // Then
            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) { apiClient.getPrimaryAccount() }
        }

    @Test
    fun `given apiClient returns success when getNotifications called then returns result`() =
        runTest {
            // Given
            val expectedResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = NotificationResponse(
                    unreadCount = 1,
                    items = listOf(
                        NotificationItemResponse(
                            id = "trf-BSB20250820004202",
                            category = "TRANSACTION",
                            title = "Transfer Berhasil",
                            body = "Transfer Sesama Bank Sumsel Babel sebesar Rp500.000 berhasil.",
                            isRead = false,
                            createdAt = "1755638405",
                            reference = "BSB20250820004202",
                            action = null,
                        )
                    ),
                    metadata = NotificationMetadataResponse(
                        limit = 20,
                        skip = 0,
                        count = 1,
                    )
                )
            )
            coEvery {
                apiClient.getNotifications(filter = "TRANSACTION", limit = 20, skip = 0)
            } returns Response.success(expectedResponse)

            // When
            val result = remoteDataSource.getNotifications(filter = "TRANSACTION", limit = 20, skip = 0)

            // Then
            assertEquals(expectedResponse, result)
            coVerify(exactly = 1) {
                apiClient.getNotifications(filter = "TRANSACTION", limit = 20, skip = 0)
            }
        }
}
