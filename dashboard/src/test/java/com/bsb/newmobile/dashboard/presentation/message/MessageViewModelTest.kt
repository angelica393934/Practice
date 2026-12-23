package com.bsb.newmobile.dashboard.presentation.message

import androidx.paging.PagingData
import app.cash.turbine.test
import com.bsb.newmobile.accountsummary.domain.model.TransactionDirection
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.dashboard.MainCoroutineRule
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import com.bsb.newmobile.dashboard.domain.usecase.GetMessageUnreadCountUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetMessagesUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkMessageAsReadUseCase
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MessageViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getMessagesUseCase: GetMessagesUseCase = mockk(relaxed = true)
    private val getTransactionHistoryUseCase: GetTransactionHistoryUseCase = mockk(relaxed = true)
    private val getMessageUnreadCountUseCase: GetMessageUnreadCountUseCase = mockk()
    private val markMessageAsReadUseCase: MarkMessageAsReadUseCase = mockk()
    private lateinit var viewModel: MessageViewModel

    @Before
    fun setUp() {
        every {
            getMessagesUseCase(filter = any(), pageSize = any())
        } returns flowOf(PagingData.empty())

        every {
            getTransactionHistoryUseCase(any(), any(), any(), any(), any(), any(), any())
        } returns flowOf(PagingData.empty())

        coEvery { getMessageUnreadCountUseCase() } returns Result.success(12)
        coEvery { markMessageAsReadUseCase(any()) } returns Result.failure(IllegalStateException())

        viewModel = MessageViewModel(
            getMessagesUseCase,
            getTransactionHistoryUseCase,
            getMessageUnreadCountUseCase,
            markMessageAsReadUseCase,
        )
    }

    @Test
    fun `when initialized then default category is TRANSFER`() {
        assertEquals(MessageCategory.TRANSFER, viewModel.state.value.selectedCategory)
        assertEquals(MessageFilterState.DEFAULT, viewModel.state.value.activeFilter)
        assertFalse(viewModel.state.value.isFilterBottomSheetVisible)
        assertFalse(viewModel.state.value.isDatePickerBottomSheetVisible)
    }

    @Test
    fun `when SelectCategory payment purchase sent then state updates category`() {
        // When
        viewModel.onIntent(MessageIntent.SelectCategory(MessageCategory.PAYMENT_PURCHASE))

        // Then
        assertEquals(MessageCategory.PAYMENT_PURCHASE, viewModel.state.value.selectedCategory)
    }

    @Test
    fun `when SelectCategory with same category sent then no state change`() {
        // When
        viewModel.onIntent(MessageIntent.SelectCategory(MessageCategory.TRANSFER))

        // Then
        assertEquals(MessageCategory.TRANSFER, viewModel.state.value.selectedCategory)
    }

    @Test
    fun `when OpenFilterBottomSheet sent then sheet is visible and draft matches active`() {
        // When
        viewModel.onIntent(MessageIntent.OpenFilterBottomSheet)

        // Then
        assertTrue(viewModel.state.value.isFilterBottomSheetVisible)
        assertEquals(viewModel.state.value.activeFilter, viewModel.state.value.draftFilter)
    }

    @Test
    fun `when DismissFilterBottomSheet sent then sheet is dismissed`() {
        viewModel.onIntent(MessageIntent.OpenFilterBottomSheet)
        assertTrue(viewModel.state.value.isFilterBottomSheetVisible)

        // When
        viewModel.onIntent(MessageIntent.DismissFilterBottomSheet)

        // Then
        assertFalse(viewModel.state.value.isFilterBottomSheetVisible)
    }

    @Test
    fun `when OpenDatePickerBottomSheet sent then date picker is visible and filter sheet hidden`() {
        viewModel.onIntent(MessageIntent.OpenFilterBottomSheet)

        // When
        viewModel.onIntent(MessageIntent.OpenDatePickerBottomSheet)

        // Then
        assertFalse(viewModel.state.value.isFilterBottomSheetVisible)
        assertTrue(viewModel.state.value.isDatePickerBottomSheetVisible)
    }

    @Test
    fun `when DismissDatePickerBottomSheet sent then date picker is dismissed`() {
        viewModel.onIntent(MessageIntent.OpenDatePickerBottomSheet)
        assertTrue(viewModel.state.value.isDatePickerBottomSheetVisible)

        // When
        viewModel.onIntent(MessageIntent.DismissDatePickerBottomSheet)

        // Then
        assertFalse(viewModel.state.value.isDatePickerBottomSheetVisible)
    }

    @Test
    fun `when UpdateDraftFilter sent then draft filter is updated`() {
        val newDraft = MessageFilterState(
            statusFilter = MessageStatusFilter.SUCCESS,
        )

        // When
        viewModel.onIntent(MessageIntent.UpdateDraftFilter(newDraft))

        // Then
        assertEquals(newDraft, viewModel.state.value.draftFilter)
    }

    @Test
    fun `when ApplyFilter sent then active filter is updated and sheet dismissed`() {
        viewModel.onIntent(MessageIntent.OpenFilterBottomSheet)
        val draft = MessageFilterState(
            statusFilter = MessageStatusFilter.FAILED,
        )
        viewModel.onIntent(MessageIntent.UpdateDraftFilter(draft))

        // When
        viewModel.onIntent(MessageIntent.ApplyFilter)

        // Then
        assertEquals(draft, viewModel.state.value.activeFilter)
        assertFalse(viewModel.state.value.isFilterBottomSheetVisible)
    }

    @Test
    fun `when SelectDateRange sent then draft updated and returns to filter sheet`() {
        viewModel.onIntent(MessageIntent.OpenDatePickerBottomSheet)

        // When
        viewModel.onIntent(MessageIntent.SelectDateRange("2025-08-01", "2025-08-10"))

        // Then
        assertEquals("2025-08-01", viewModel.state.value.draftFilter.startDate)
        assertEquals("2025-08-10", viewModel.state.value.draftFilter.endDate)
        assertNull(viewModel.state.value.draftFilter.quickDateOption)
        assertFalse(viewModel.state.value.isDatePickerBottomSheetVisible)
        assertTrue(viewModel.state.value.isFilterBottomSheetVisible)
    }

    @Test
    fun `when ResetFilter sent then active filter reset to default`() {
        viewModel.onIntent(
            MessageIntent.UpdateDraftFilter(
                MessageFilterState(statusFilter = MessageStatusFilter.SUCCESS)
            )
        )
        viewModel.onIntent(MessageIntent.ApplyFilter)

        // When
        viewModel.onIntent(MessageIntent.ResetFilter)

        // Then
        assertEquals(MessageFilterState.DEFAULT, viewModel.state.value.activeFilter)
        assertEquals(MessageFilterState.DEFAULT, viewModel.state.value.draftFilter)
    }

    @Test
    fun `when ClickMessage intent sent then navigates to detail`() = runTest {
        val item = MessageItem(
            id = "trf-1",
            title = "Transfer Berhasil",
            amount = 500_000L,
            status = MessageStatus.SUCCESS,
            reference = "BSB20250820004202",
        )

        viewModel.effect.test {
            // When
            viewModel.onIntent(MessageIntent.ClickMessage(item))

            // Then
            val effect = awaitItem() as MessageEffect.NavigateToDetail
            assertEquals(item, effect.item)
            assertEquals("BSB20250820004202", effect.item.reference)
        }
    }

    @Test
    fun `when unread message clicked then it is marked read once and still navigates`() = runTest {
        val item = MessageItem(id = "trf-1", title = "Transfer", isRead = false)

        viewModel.effect.test {
            viewModel.onIntent(MessageIntent.ClickMessage(item))
            awaitItem()
            viewModel.onIntent(MessageIntent.ClickMessage(item))
            awaitItem()
        }

        assertEquals(setOf("trf-1"), viewModel.state.value.openedMessageIds)
        assertEquals(11, viewModel.state.value.transferUnreadCount)
        coVerify(exactly = 1) { markMessageAsReadUseCase("trf-1") }
    }

    @Test
    fun `when read message clicked then count is unchanged`() = runTest {
        viewModel.onIntent(MessageIntent.ClickMessage(MessageItem(id = "a", title = "t", isRead = true)))

        assertEquals(12, viewModel.state.value.transferUnreadCount)
        coVerify(exactly = 0) { markMessageAsReadUseCase(any()) }
    }

    @Test
    fun `when TRANSFER category collected then calls getTransactionHistoryUseCase`() = runTest {
        val sampleItem = TransactionHistoryItem(
            id = "trf-123",
            transactedAt = "1755638405",
            dateGroupKey = "2025-08-20",
            formattedDateHeader = "20 Agustus 2025",
            category = "TRANSFER",
            categoryLabel = "Transfer",
            title = "Transfer Sesama Bank",
            description = "Transfer ke rekening BSB",
            accountNumber = "19309005640",
            direction = TransactionDirection.DEBIT,
            amount = 500_000L,
            formattedAmount = "- Rp500,000",
            reference = "20309005624",
        )
        every {
            getTransactionHistoryUseCase(startDate = null, endDate = null, status = null)
        } returns flowOf(PagingData.from(listOf(sampleItem)))

        viewModel.messages.test {
            val pagingData = awaitItem()
            assertNotNull(pagingData)
            cancelAndIgnoreRemainingEvents()
        }

        verify { getTransactionHistoryUseCase(startDate = null, endDate = null, status = null) }
    }

    @Test
    fun `when category changed to PAYMENT_PURCHASE then calls use case with SYSTEM filter`() = runTest {
        val sampleItem = NotificationItem(
            id = "ntf-456",
            category = "SYSTEM",
            title = "Aplikasi Perlu Update",
            body = "Versi aplikasi sudah usang",
            isRead = true,
            createdAt = "1755565200",
            reference = null,
            action = null,
        )
        every {
            getMessagesUseCase(filter = "SYSTEM")
        } returns flowOf(PagingData.from(listOf(sampleItem)))

        viewModel.onIntent(MessageCategory.PAYMENT_PURCHASE.let { MessageIntent.SelectCategory(it) })

        viewModel.messages.test {
            val pagingData = awaitItem()
            assertNotNull(pagingData)
            cancelAndIgnoreRemainingEvents()
        }

        verify { getMessagesUseCase(filter = "SYSTEM") }
    }

    @Test
    fun `when Reload sent with a new signal then messages are fetched again once`() = runTest {
        viewModel.messages.test {
            awaitItem()

            // When
            viewModel.onIntent(MessageIntent.Reload(1))
            awaitItem()
            viewModel.onIntent(MessageIntent.Reload(1))

            // Then
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 2) {
            getTransactionHistoryUseCase(any(), any(), any(), any(), any(), any(), any())
        }
    }
}
