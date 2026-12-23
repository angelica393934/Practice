package com.bsb.newmobile.dashboard.presentation.notification

import androidx.paging.PagingData
import app.cash.turbine.test
import com.bsb.newmobile.dashboard.MainCoroutineRule
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationUnreadSummary
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationUnreadSummaryUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationsUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkAllNotificationsAsReadUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkNotificationAsReadUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NotificationViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getNotifications: GetNotificationsUseCase = mockk()
    private val getSummary: GetNotificationUnreadSummaryUseCase = mockk()
    private val markRead: MarkNotificationAsReadUseCase = mockk()
    private val markAll: MarkAllNotificationsAsReadUseCase = mockk()
    private lateinit var viewModel: NotificationViewModel

    @Before
    fun setUp() {
        every { getNotifications(any()) } returns flowOf(PagingData.empty())
        coEvery { getSummary() } returns NotificationUnreadSummary(transaction = 3, promo = 2, info = 1)
        coEvery { markRead(any()) } returns Result.success(Unit)
        viewModel = NotificationViewModel(getNotifications, getSummary, markRead, markAll)
    }

    private fun row(category: NotificationCategory) = NotificationRowUi(
        id = "n1",
        category = category,
        title = "t",
        body = "b",
        isRead = false,
        iconRes = 0,
        reference = "REF1",
        dateGroupKey = "2026-08-29",
        dateLabel = "29 Agustus 2026",
    )

    @Test
    fun `transaction click marks read and opens transfer ack`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(NotificationIntent.ClickNotification(row(NotificationCategory.TRANSACTION)))

            assertEquals(NotificationEffect.NavigateToTransferAck("REF1"), awaitItem())
        }
        assertEquals(2, viewModel.state.value.unreadSummary.transaction)
        coVerify { markRead("n1") }
    }

    @Test
    fun `promo click marks read without navigating`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(NotificationIntent.ClickNotification(row(NotificationCategory.PROMO)))

            expectNoEvents()
        }
        assertEquals(1, viewModel.state.value.unreadSummary.promo)
    }

    @Test
    fun `mark all clears only the selected tab`() = runTest {
        coEvery { markAll(NotificationCategory.PROMO) } returns Result.success(Unit)
        viewModel.onIntent(NotificationIntent.SelectTab(NotificationTab.PROMO))

        viewModel.onIntent(NotificationIntent.MarkAllAsRead)

        assertEquals(NotificationUnreadSummary(transaction = 3, promo = 0, info = 1), viewModel.state.value.unreadSummary)
    }

    @Test
    fun `mark all failure keeps the count and reports it`() = runTest {
        coEvery { markAll(any()) } returns Result.failure(IllegalStateException())

        viewModel.effect.test {
            viewModel.onIntent(NotificationIntent.MarkAllAsRead)

            assertEquals(NotificationEffect.ShowMarkAllFailed, awaitItem())
        }
        assertEquals(3, viewModel.state.value.unreadSummary.transaction)
    }
}
