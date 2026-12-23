package com.bsb.newmobile.coreui.screen.ack

import app.cash.turbine.test
import com.bsb.newmobile.coreui.MainCoroutineRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AckViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val receipt = AckReceipt(
        id = "TRX-1",
        status = AckStatus.SUCCESS,
        title = AckText.Raw("Pembayaran Berhasil"),
        transactedAt = "08 Desember 2026 - 09:30 WIB",
        reference = "BSB1",
        sections = emptyList(),
    )

    private val loadedIds = mutableListOf<String>()
    private var failure: Throwable? = null
    private val viewModel = AckViewModel { id ->
        loadedIds += id
        failure?.let { throw it }
        receipt.copy(id = id)
    }

    @Test
    fun `when LoadReceipt then receipt loaded in state`() = runTest {
        viewModel.onIntent(AckIntent.LoadReceipt("TRX-1"))

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals("TRX-1", state.id)
        assertEquals("TRX-1", state.receipt?.id)
        assertNull(state.errorMessage)
    }

    @Test
    fun `given strategy fails when LoadReceipt then error state and toast`() = runTest {
        failure = IllegalStateException("network down")

        viewModel.effect.test {
            viewModel.onIntent(AckIntent.LoadReceipt("TRX-1"))

            val effect = awaitItem() as AckEffect.ShowToast
            assertEquals("network down", effect.message)
            assertEquals("network down", viewModel.state.value.errorMessage)
            assertFalse(viewModel.state.value.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickRecheckStatus then loads the same id again`() = runTest {
        viewModel.onIntent(AckIntent.LoadReceipt("TRX-1"))
        viewModel.onIntent(AckIntent.ClickRecheckStatus)

        assertEquals(listOf("TRX-1", "TRX-1"), loadedIds)
    }

    @Test
    fun `given nothing loaded when ClickRecheckStatus then does not load`() = runTest {
        viewModel.onIntent(AckIntent.ClickRecheckStatus)

        assertTrue(loadedIds.isEmpty())
    }

    @Test
    fun `when ClickSaveReceipt then emits SaveReceipt effect`() = runTest {
        viewModel.onIntent(AckIntent.LoadReceipt("TRX-1"))

        viewModel.effect.test {
            viewModel.onIntent(AckIntent.ClickSaveReceipt)

            val effect = awaitItem() as AckEffect.SaveReceipt
            assertEquals("TRX-1", effect.receipt.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickShareReceipt then emits ShareReceipt effect`() = runTest {
        viewModel.onIntent(AckIntent.LoadReceipt("TRX-1"))

        viewModel.effect.test {
            viewModel.onIntent(AckIntent.ClickShareReceipt)

            val effect = awaitItem() as AckEffect.ShareReceipt
            assertEquals("TRX-1", effect.receipt.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given no receipt when ClickSaveReceipt then emits nothing`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(AckIntent.ClickSaveReceipt)

            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickBackToHome then emits NavigateToHome effect`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(AckIntent.ClickBackToHome)

            assertTrue(awaitItem() is AckEffect.NavigateToHome)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickPayAgain then emits NavigateToPayAgain effect`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(AckIntent.ClickPayAgain)

            assertTrue(awaitItem() is AckEffect.NavigateToPayAgain)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickScheduledList then emits NavigateToScheduledList effect`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(AckIntent.ClickScheduledList)

            assertTrue(awaitItem() is AckEffect.NavigateToScheduledList)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given raw status values then maps to ack status`() {
        assertEquals(AckStatus.FAILED, AckStatus.from("gagal"))
        assertEquals(AckStatus.PENDING, AckStatus.from(" in_process "))
        assertEquals(AckStatus.SUCCESS, AckStatus.from("SUCCESS"))
        assertEquals(AckStatus.SUCCESS, AckStatus.from(null))
    }
}
