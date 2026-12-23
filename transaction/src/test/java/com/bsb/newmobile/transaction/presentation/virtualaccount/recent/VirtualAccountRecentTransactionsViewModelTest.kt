package com.bsb.newmobile.transaction.presentation.virtualaccount.recent

import app.cash.turbine.test
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountRecentTransactionsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VirtualAccountRecentTransactionsViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getRecentTransactionsUseCase: GetVirtualAccountRecentTransactionsUseCase = mockk()

    private val transactions = listOf(
        transaction(id = "TRX-1", canPayAgain = true),
        transaction(id = "TRX-2", canPayAgain = false),
    )

    private fun createViewModel() =
        VirtualAccountRecentTransactionsViewModel(getRecentTransactionsUseCase)

    @Test
    fun `when initialized and load succeeds then shows transactions`() = runTest {
        coEvery { getRecentTransactionsUseCase() } returns transactions

        val state = createViewModel().state.value

        assertEquals(transactions, state.transactions)
        assertFalse(state.isLoading)
        assertFalse(state.isError)
        assertFalse(state.isEmptyState)
    }

    @Test
    fun `when load returns empty list then shows empty state`() = runTest {
        coEvery { getRecentTransactionsUseCase() } returns emptyList()

        val state = createViewModel().state.value

        assertTrue(state.isEmptyState)
        assertFalse(state.isError)
    }

    @Test
    fun `when load fails then shows error state`() = runTest {
        coEvery { getRecentTransactionsUseCase() } throws IllegalStateException("boom")

        val state = createViewModel().state.value

        assertTrue(state.isError)
        assertFalse(state.isLoading)
        assertFalse(state.isEmptyState)
    }

    @Test
    fun `when retry after failure then loads transactions again`() = runTest {
        coEvery { getRecentTransactionsUseCase() } throws IllegalStateException("boom") andThen transactions
        val viewModel = createViewModel()

        viewModel.onIntent(VirtualAccountRecentTransactionsIntent.LoadTransactions)

        assertEquals(transactions, viewModel.state.value.transactions)
        assertFalse(viewModel.state.value.isError)
        coVerify(exactly = 2) { getRecentTransactionsUseCase() }
    }

    @Test
    fun `when any transaction clicked then emits NavigateToReceipt`() = runTest {
        coEvery { getRecentTransactionsUseCase() } returns transactions
        val viewModel = createViewModel()

        viewModel.effect.test {
            // One can be paid again and one can't; both respond to the tap
            transactions.forEach { transaction ->
                viewModel.onIntent(
                    VirtualAccountRecentTransactionsIntent.ClickTransaction(
                        transaction
                    )
                )

                val effect =
                    awaitItem() as VirtualAccountRecentTransactionsEffect.NavigateToReceipt
                assertEquals(transaction, effect.transaction)
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun transaction(id: String, canPayAgain: Boolean) = VirtualAccountTransaction(
        transactionId = id,
        transactionStatus = "SUCCESS",
        transactionTime = "2026-12-08T02:30:12Z",
        serviceCode = "VA_PBB_PALEMBANG",
        serviceName = "PBB Palembang",
        categoryName = "Pajak Daerah",
        logoUrl = "",
        vaNumber = "9045800000123457",
        prefixCode = "90458",
        subscriberNumber = "00000123457",
        customerName = "BUDI SANTOSO",
        billAmount = 350_000,
        adminFee = 2_500,
        totalAmount = 352_500,
        currency = "IDR",
        canPayAgain = canPayAgain,
    )
}
