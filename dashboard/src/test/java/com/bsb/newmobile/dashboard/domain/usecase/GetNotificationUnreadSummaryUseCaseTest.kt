package com.bsb.newmobile.dashboard.domain.usecase

import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationUnreadSummary
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetNotificationUnreadSummaryUseCaseTest {

    private val repository: DashboardRepository = mockk()

    @Test
    fun `a failed category counts as zero without hiding the others`() = runTest {
        coEvery { repository.getUnreadNotificationCount(NotificationCategory.TRANSACTION) } returns Result.success(2)
        coEvery { repository.getUnreadNotificationCount(NotificationCategory.PROMO) } returns
            Result.failure(IllegalStateException())
        coEvery { repository.getUnreadNotificationCount(NotificationCategory.INFO) } returns Result.success(5)

        val summary = GetNotificationUnreadSummaryUseCaseImpl(repository)()

        assertEquals(NotificationUnreadSummary(transaction = 2, promo = 0, info = 5), summary)
    }
}
