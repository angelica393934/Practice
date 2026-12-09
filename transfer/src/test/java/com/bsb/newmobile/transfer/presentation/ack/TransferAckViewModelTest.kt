package com.bsb.newmobile.transfer.presentation.ack

import app.cash.turbine.test
import com.bsb.newmobile.transfer.MainCoroutineRule
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.usecase.GetTransferReceiptUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveRecentRecipientUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransferAckViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getTransferReceiptUseCase: GetTransferReceiptUseCase = mockk()
    private val saveRecentRecipientUseCase: SaveRecentRecipientUseCase = mockk(relaxed = true)
    private lateinit var viewModel: TransferAckViewModel

    private val mockReceipt = TransferReceipt(
        reference = "BSB20250820004202",
        status = "SUCCESS",
        statusLabel = "Berhasil",
        transactedAt = "2025-08-20T04:20:00+07:00",
        transferType = "BSB",
        serviceLabel = "Transfer Sesama",
        source = TransferAccountParty(accountNumber = "1988877771", ownerName = "ROBET"),
        destination = TransferAccountParty(name = "MUHAMMAD YAHYA", bankName = "Bank Sumselbabel", accountNumber = "1988877999"),
        amount = 500000L,
        fee = 0L,
        total = 500000L,
    )

    @Before
    fun setUp() {
        coEvery { getTransferReceiptUseCase(any()) } returns mockReceipt
        viewModel = TransferAckViewModel(getTransferReceiptUseCase, saveRecentRecipientUseCase)
    }

    @Test
    fun `when LoadReceipt then receipt loaded in state`() = runTest {
        viewModel.onIntent(TransferAckIntent.LoadReceipt("BSB20250820004202"))

        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals("BSB20250820004202", state.receipt?.reference)
            assertEquals(500000L, state.receipt?.total)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given success receipt when LoadReceipt then saves recent recipient`() = runTest {
        viewModel.onIntent(TransferAckIntent.LoadReceipt("BSB20250820004202"))

        coVerify(exactly = 1) { saveRecentRecipientUseCase(mockReceipt) }
    }

    @Test
    fun `given pending receipt when LoadReceipt then does not save recent recipient`() = runTest {
        coEvery { getTransferReceiptUseCase(any()) } returns mockReceipt.copy(status = "PENDING")

        viewModel.onIntent(TransferAckIntent.LoadReceipt("BSB20250820004202"))

        coVerify(exactly = 0) { saveRecentRecipientUseCase(any()) }
    }

    @Test
    fun `given failed receipt when LoadReceipt then does not save recent recipient`() = runTest {
        coEvery { getTransferReceiptUseCase(any()) } returns mockReceipt.copy(status = "FAILED")

        viewModel.onIntent(TransferAckIntent.LoadReceipt("BSB20250820004202"))

        coVerify(exactly = 0) { saveRecentRecipientUseCase(any()) }
    }

    @Test
    fun `given saving recent recipient fails when LoadReceipt then receipt is still loaded`() =
        runTest {
            coEvery { saveRecentRecipientUseCase(any()) } throws IllegalStateException("db error")

            viewModel.onIntent(TransferAckIntent.LoadReceipt("BSB20250820004202"))

            assertEquals("BSB20250820004202", viewModel.state.value.receipt?.reference)
            assertEquals(null, viewModel.state.value.errorMessage)
        }

    @Test
    fun `when ToggleExpanded then toggles isExpanded in state`() = runTest {
        assertFalse(viewModel.state.value.isExpanded)
        viewModel.onIntent(TransferAckIntent.ToggleExpanded)
        assertTrue(viewModel.state.value.isExpanded)
    }

    @Test
    fun `when ClickSaveReceipt then emits SaveReceipt effect`() = runTest {
        viewModel.onIntent(TransferAckIntent.LoadReceipt("BSB20250820004202"))

        viewModel.effect.test {
            viewModel.onIntent(TransferAckIntent.ClickSaveReceipt)

            val effect = awaitItem() as TransferAckEffect.SaveReceipt
            assertEquals("BSB20250820004202", effect.receipt.reference)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickShareReceipt then emits ShareReceipt effect`() = runTest {
        viewModel.onIntent(TransferAckIntent.LoadReceipt("BSB20250820004202"))

        viewModel.effect.test {
            viewModel.onIntent(TransferAckIntent.ClickShareReceipt)

            val effect = awaitItem() as TransferAckEffect.ShareReceipt
            assertEquals("BSB20250820004202", effect.receipt.reference)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickBackToHome then emits NavigateToHome effect`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(TransferAckIntent.ClickBackToHome)

            val effect = awaitItem()
            assertTrue(effect is TransferAckEffect.NavigateToHome)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

