package com.bsb.newmobile.accountsummary.presentation.transactionhistory

import app.cash.turbine.test
import com.bsb.newmobile.accountsummary.MainCoroutineRule
import com.bsb.newmobile.accountsummary.domain.model.TransactionCategoryFilter
import com.bsb.newmobile.accountsummary.domain.model.TransactionDirection
import com.bsb.newmobile.accountsummary.domain.model.TransactionFilterState
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.core.error.ErrorCode
import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.exceptions.ConnectionLostException
import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.model.TransferAccountParty
import com.bsb.newmobile.shared.domain.model.TransferQuote
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCase
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import com.bsb.newmobile.shared.domain.usecase.GetTransferQuoteUseCase
import com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionHistoryViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getTransactionHistoryUseCase: GetTransactionHistoryUseCase = mockk()
    private val getAccountsUseCase: GetAccountsUseCase = mockk()
    private val getPrimaryUserAccountUseCase: GetPrimaryUserAccountUseCase = mockk()
    private val setPrimaryAccountUseCase: SetPrimaryAccountUseCase = mockk()
    private val getTransferQuoteUseCase: GetTransferQuoteUseCase = mockk()
    private val getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase = mockk()
    private val setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase = mockk()
    private val balanceVisibilityFlow = kotlinx.coroutines.flow.MutableStateFlow(false)
    private lateinit var viewModel: TransactionHistoryViewModel

    private val dummyAccounts = listOf(
        UserAccount(
            accountNumber = "1988877771",
            ownerName = "ROBET DAVIS CHANIAGO",
            accountType = "SAVINGS",
            productName = "Tabungan",
            currency = "IDR",
            balance = 1000000.0,
            formattedBalance = "Rp1,000,000.00",
            isPrimary = true,
        ),
        UserAccount(
            accountNumber = "1988877165",
            ownerName = "ROBET DAVIS CHANIAGO",
            accountType = "SAVINGS",
            productName = "Giro",
            currency = "IDR",
            balance = 21221112.0,
            formattedBalance = "Rp21,221,112.00",
            isPrimary = false,
        ),
    )

    @Before
    fun setUp() {
        balanceVisibilityFlow.value = false
        every { getBalanceVisibilityUseCase() } returns balanceVisibilityFlow
        every { setBalanceVisibilityUseCase(any()) } answers {
            balanceVisibilityFlow.value = firstArg()
        }
        coEvery { getPrimaryUserAccountUseCase() } returns Result.success(dummyAccounts.first())
        coEvery { getAccountsUseCase() } returns Result.success(dummyAccounts)
        coEvery { setPrimaryAccountUseCase(any()) } answers {
            Result.success(SetPrimaryAccountResult(accountNumber = firstArg(), isPrimary = true))
        }
        every { getTransactionHistoryUseCase(any(), any(), any(), any(), any(), any(), any()) } returns flowOf()
        viewModel = TransactionHistoryViewModel(
            getTransactionHistoryUseCase = getTransactionHistoryUseCase,
            getAccountsUseCase = getAccountsUseCase,
            getPrimaryUserAccountUseCase = getPrimaryUserAccountUseCase,
            setPrimaryAccountUseCase = setPrimaryAccountUseCase,
            getTransferQuoteUseCase = getTransferQuoteUseCase,
            getBalanceVisibilityUseCase = getBalanceVisibilityUseCase,
            setBalanceVisibilityUseCase = setBalanceVisibilityUseCase,
        )
    }

    @Test
    fun `when ViewOtherAccounts then account list loaded into state`() = runTest {
        viewModel.onIntent(TransactionHistoryIntent.LoadAccounts)
        viewModel.onIntent(TransactionHistoryIntent.ViewOtherAccounts)

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(2, state.accounts.size)
            assertEquals("1988877771", state.accountNumber)
            assertEquals("Rp1,000,000.00", state.balance)
            assertEquals("Tabungan", state.accountType)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ToggleBalanceVisibility intent then state toggles isBalanceVisible`() = runTest {
        // Given initial state isBalanceVisible is false
        assertFalse(viewModel.state.value.isBalanceVisible)

        // When
        viewModel.onIntent(TransactionHistoryIntent.ToggleBalanceVisibility)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertTrue(updatedState.isBalanceVisible)
            cancelAndIgnoreRemainingEvents()
        }

        // When toggle again
        viewModel.onIntent(TransactionHistoryIntent.ToggleBalanceVisibility)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertFalse(updatedState.isBalanceVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when CopyAccountNumber intent then emits ShowSnackBar effect`() = runTest {
        // When
        viewModel.onIntent(TransactionHistoryIntent.CopyAccountNumber("1988877771"))

        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is TransactionHistoryEffect.ShowSnackBar)
            assertEquals("Rekening Berhasil di Salin", (effect as TransactionHistoryEffect.ShowSnackBar).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when TransferFunds intent then emits NavigateToTransfer effect`() = runTest {
        // When
        viewModel.onIntent(TransactionHistoryIntent.TransferFunds)

        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertEquals(TransactionHistoryEffect.NavigateToTransfer, effect)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ViewOtherAccounts intent then opens accounts bottom sheet and loads accounts`() = runTest {
        // When
        viewModel.onIntent(TransactionHistoryIntent.ViewOtherAccounts)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertTrue(updatedState.isAccountsBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when DismissAccountsBottomSheet intent then closes accounts bottom sheet`() = runTest {
        // Given
        viewModel.onIntent(TransactionHistoryIntent.ViewOtherAccounts)
        assertTrue(viewModel.state.value.isAccountsBottomSheetVisible)

        // When
        viewModel.onIntent(TransactionHistoryIntent.DismissAccountsBottomSheet)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertFalse(updatedState.isAccountsBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when SelectPrimaryAccount succeeds then state updates primary account and shows snackbar`() = runTest {
        // When selecting the non-primary account
        viewModel.onIntent(TransactionHistoryIntent.ViewOtherAccounts)
        viewModel.onIntent(TransactionHistoryIntent.SelectPrimaryAccount("1988877165"))

        // Then effect is emitted
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is TransactionHistoryEffect.ShowSnackBar)
            assertEquals("Berhasil beralih ke rekening Tabungan •••7165", (effect as TransactionHistoryEffect.ShowSnackBar).message)
            cancelAndIgnoreRemainingEvents()
        }

        // Then state is updated
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("1988877165", state.accountNumber)
            assertEquals("Rp21,221,112.00", state.balance)
            assertEquals("Giro", state.accountType)

            // Check primary status in accounts list
            val selectedItem = state.accounts.first { it.accountNumber == "1988877165" }
            val previousItem = state.accounts.first { it.accountNumber == "1988877771" }
            assertTrue(selectedItem.isPrimary)
            assertFalse(previousItem.isPrimary)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given hosted when primary account synced then does not hit account APIs`() = runTest {
        // When
        viewModel.onIntent(
            TransactionHistoryIntent.SyncPrimaryAccount(
                TransactionHistoryAccountSource(account = dummyAccounts.first())
            )
        )

        // Then
        assertEquals(dummyAccounts.first().accountNumber, viewModel.state.value.accountNumber)
        coVerify(exactly = 0) { getPrimaryUserAccountUseCase() }
        coVerify(exactly = 0) { getAccountsUseCase() }
    }

    @Test
    fun `when ViewOtherAccounts called after account selected then preserves chosen account`() = runTest {
        // Given user selects non-primary account "1988877165"
        viewModel.onIntent(TransactionHistoryIntent.ViewOtherAccounts)
        viewModel.onIntent(TransactionHistoryIntent.SelectPrimaryAccount("1988877165"))
        assertEquals("1988877165", viewModel.state.value.accountNumber)

        // When user opens bottom sheet again (which re-loads accounts)
        viewModel.onIntent(TransactionHistoryIntent.ViewOtherAccounts)

        // Then state preserves "1988877165" as the selected account number
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("1988877165", state.accountNumber)
            assertEquals("Giro", state.accountType)
            assertEquals("1988877165", state.selectedAccount?.accountNumber)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when SelectPrimaryAccount fails then shows general error that retries the selection`() =
        runTest {
        // Given failure
        coEvery { setPrimaryAccountUseCase("1988877165") } returns Result.failure(RuntimeException("Network error"))

        // When
        viewModel.onIntent(TransactionHistoryIntent.SelectPrimaryAccount("1988877165"))

        // Then
            assertEquals(
                GeneralError(
                    ErrorCode.INTERNAL_EXCEPTION,
                    TransactionHistoryIntent.SelectPrimaryAccount("1988877165"),
                ),
                viewModel.state.value.generalError,
            )
        }

    @Test
    fun `given connection lost when SelectPrimaryAccount fails then leaves it to the connection sheet`() =
        runTest {
            coEvery { setPrimaryAccountUseCase("1988877165") } returns Result.failure(
                ConnectionLostException(null)
            )

            viewModel.onIntent(TransactionHistoryIntent.SelectPrimaryAccount("1988877165"))

            assertNull(viewModel.state.value.generalError)
        }

    @Test
    fun `given general error when DismissGeneralError then hides it`() = runTest {
        coEvery { setPrimaryAccountUseCase("1988877165") } returns Result.failure(RuntimeException("Network error"))
        viewModel.onIntent(TransactionHistoryIntent.SelectPrimaryAccount("1988877165"))

        viewModel.onIntent(TransactionHistoryIntent.DismissGeneralError)

        assertNull(viewModel.state.value.generalError)
    }

    @Test
    fun `when OpenFilterBottomSheet and DismissFilterBottomSheet then state updates visibility`() = runTest {
        // Initially bottom sheet is hidden
        assertFalse(viewModel.state.value.isFilterBottomSheetVisible)

        // When Open
        viewModel.onIntent(TransactionHistoryIntent.OpenFilterBottomSheet)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertTrue(updatedState.isFilterBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }

        // When Dismiss
        viewModel.onIntent(TransactionHistoryIntent.DismissFilterBottomSheet)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertFalse(updatedState.isFilterBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OpenDatePickerBottomSheet and DismissDatePickerBottomSheet then state updates visibility`() = runTest {
        // Initially date picker bottom sheet is hidden
        assertFalse(viewModel.state.value.isDatePickerBottomSheetVisible)

        // When Open
        viewModel.onIntent(TransactionHistoryIntent.OpenDatePickerBottomSheet)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertTrue(updatedState.isDatePickerBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }

        // When Dismiss
        viewModel.onIntent(TransactionHistoryIntent.DismissDatePickerBottomSheet)

        // Then
        viewModel.state.test {
            val updatedState = awaitItem()
            assertFalse(updatedState.isDatePickerBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ApplyFilter intent then state updates activeFilter and closes bottom sheet`() = runTest {
        val customFilter = TransactionFilterState(
            startDate = "2025-08-01",
            endDate = "2025-08-06",
            categoryFilter = TransactionCategoryFilter.INCOME,
        )

        // When
        viewModel.onIntent(TransactionHistoryIntent.OpenFilterBottomSheet)
        viewModel.onIntent(TransactionHistoryIntent.ApplyFilter(customFilter))

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(customFilter, state.activeFilter)
            assertFalse(state.isFilterBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when SelectDateRange intent then state updates dates in activeFilter and closes date picker`() = runTest {
        // When
        viewModel.onIntent(TransactionHistoryIntent.OpenDatePickerBottomSheet)
        viewModel.onIntent(TransactionHistoryIntent.SelectDateRange(startDate = "2025-08-01", endDate = "2025-08-06"))

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("2025-08-01", state.activeFilter.startDate)
            assertEquals("2025-08-06", state.activeFilter.endDate)
            assertFalse(state.isDatePickerBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ResetFilter intent then activeFilter resets to DEFAULT`() = runTest {
        // Given modified filter
        val customFilter = TransactionFilterState(
            startDate = "2025-08-01",
            endDate = "2025-08-06",
            categoryFilter = TransactionCategoryFilter.OUTCOME,
        )
        viewModel.onIntent(TransactionHistoryIntent.ApplyFilter(customFilter))
        assertFalse(viewModel.state.value.activeFilter.isDefault)

        // When
        viewModel.onIntent(TransactionHistoryIntent.ResetFilter)

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(TransactionFilterState.DEFAULT, state.activeFilter)
            assertTrue(state.activeFilter.isDefault)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickTransaction intent then emits NavigateToDetail effect`() = runTest {
        // Given
        val dummyItem = TransactionHistoryItem(
            id = "BSB123",
            transactedAt = "2025-08-29",
            dateGroupKey = "2025-08-29",
            formattedDateHeader = "29 Agustus 2025",
            category = "TRANSFER",
            categoryLabel = "Transfer",
            title = "Transfer Test",
            description = "Description",
            accountNumber = "198887777",
            direction = TransactionDirection.DEBIT,
            amount = 100000L,
            formattedAmount = "- Rp100,000",
        )

        // When
        viewModel.onIntent(TransactionHistoryIntent.ClickTransaction(dummyItem))

        // Then
        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is TransactionHistoryEffect.NavigateToDetail)
            assertEquals(dummyItem, (effect as TransactionHistoryEffect.NavigateToDetail).item)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OpenMoveBalanceAccountSelection intent then opens move balance account sheet`() = runTest {
        viewModel.onIntent(TransactionHistoryIntent.OpenMoveBalanceAccountSelection)

        viewModel.state.test {
            val updatedState = awaitItem()
            assertTrue(updatedState.isMoveBalanceAccountSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when SelectMoveBalanceAccount intent then closes account sheet and opens amount sheet`() = runTest {
        viewModel.onIntent(TransactionHistoryIntent.OpenMoveBalanceAccountSelection)
        viewModel.onIntent(TransactionHistoryIntent.SelectMoveBalanceAccount("1988877165"))

        viewModel.state.test {
            val updatedState = awaitItem()
            assertFalse(updatedState.isMoveBalanceAccountSheetVisible)
            assertTrue(updatedState.isMoveBalanceAmountSheetVisible)
            assertEquals("1988877165", updatedState.moveBalanceSelectedAccount?.accountNumber)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when SubmitMoveBalanceTransfer intent succeeds then closes amount sheet and emits NavigateToTransferMpin`() = runTest {
        val sampleQuote = TransferQuote(
            quoteId = "qt_01JB7R7VWVPSZFA7N5B07W3N0H",
            transferType = "OWN_ACCOUNT",
            serviceLabel = "Rekening Sendiri",
            executionLabel = "Segera",
            source = TransferAccountParty(accountNumber = "1988877771", name = "ROBET"),
            destination = TransferAccountParty(accountNumber = "1988877165", name = "ROBET"),
            amount = 500000L,
            fee = 0L,
            total = 500000L,
            note = "Tabungan bulanan",
        )
        coEvery { getTransferQuoteUseCase(any(), any(), any(), any(), any(), any()) } returns sampleQuote

        viewModel.onIntent(TransactionHistoryIntent.OpenMoveBalanceAccountSelection)
        viewModel.onIntent(TransactionHistoryIntent.SelectMoveBalanceAccount("1988877165"))
        viewModel.onIntent(TransactionHistoryIntent.SubmitMoveBalanceTransfer("500000"))

        viewModel.effect.test {
            val effect = awaitItem()
            assertTrue(effect is TransactionHistoryEffect.NavigateToTransferMpin)
            assertEquals("qt_01JB7R7VWVPSZFA7N5B07W3N0H", (effect as TransactionHistoryEffect.NavigateToTransferMpin).quoteId)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
