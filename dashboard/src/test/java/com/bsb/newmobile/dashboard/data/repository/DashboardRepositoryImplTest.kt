package com.bsb.newmobile.dashboard.data.repository

import app.cash.turbine.test
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.dashboard.data.model.request.UnreadNotificationCountRequest
import com.bsb.newmobile.dashboard.data.model.response.NotificationItemResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationMetadataResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import com.bsb.newmobile.dashboard.data.model.response.UnreadNotificationCountResponse
import com.bsb.newmobile.dashboard.data.remote.DashboardRemoteDataSource
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
    fun `unread count sends category as filter and maps the response`() = runTest {
        coEvery {
            remoteDataSource.getUnreadNotificationCount(UnreadNotificationCountRequest("PROMO"))
        } returns ApiResponse(success = true, code = "OK", data = UnreadNotificationCountResponse(2))

        assertEquals(2, repository.getUnreadNotificationCount(NotificationCategory.PROMO).getOrNull())
    }

    @Test
    fun `unread count without category or data is zero`() = runTest {
        coEvery {
            remoteDataSource.getUnreadNotificationCount(UnreadNotificationCountRequest(null))
        } returns ApiResponse(success = true, code = "OK", data = null)

        assertEquals(0, repository.getUnreadNotificationCount().getOrNull())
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
