package com.bsb.newmobile.dashboard.data.repository

import app.cash.turbine.test
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.dashboard.data.model.response.AccountResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationItemResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationMetadataResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import com.bsb.newmobile.dashboard.data.remote.DashboardRemoteDataSource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DashboardRepositoryImplTest {

    private val remoteDataSource: DashboardRemoteDataSource = mockk()
    private lateinit var repository: DashboardRepositoryImpl

    @Before
    fun setUp() {
        repository = DashboardRepositoryImpl(remoteDataSource)
    }

    @Test
    fun `when getPrimaryAccount called then returns mapped account`() = runTest {
        // Given
        coEvery { remoteDataSource.getPrimaryAccount() } returns ApiResponse(
            success = true,
            code = "OK",
            data = AccountResponse(
                accountNumber = "198887777",
                ownerName = "Robet Davis Chaniago",
                accountType = "Tabungan",
                productName = "Tabungan Simpeda",
                currency = "IDR",
                balance = "1245000.00",
                isPrimary = true
            )
        )

        // When
        val result = repository.getPrimaryAccount()

        // Then
        assertEquals("198887777", result.accountNumber)
        assertEquals("Tabungan", result.accountType)
        assertEquals("1245000.00", result.balance)
        assertTrue(result.isPrimary)
        coVerify(exactly = 1) { remoteDataSource.getPrimaryAccount() }
    }

    @Test
    fun `when getNotifications called then returns paginated flow`() = runTest {
        // Given
        coEvery {
            remoteDataSource.getNotifications(filter = "TRANSACTION", limit = 20, skip = 0)
        } returns ApiResponse(
            success = true,
            code = "OK",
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
                    )
                ),
                metadata = NotificationMetadataResponse(
                    limit = 20,
                    skip = 0,
                    count = 1,
                )
            )
        )

        // When
        val flow = repository.getNotifications(filter = "TRANSACTION", pageSize = 20)

        // Then
        flow.test {
            val pagingData = awaitItem()
            assertNotNull(pagingData)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
