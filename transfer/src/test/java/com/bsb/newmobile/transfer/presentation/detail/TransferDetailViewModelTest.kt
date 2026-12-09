package com.bsb.newmobile.transfer.presentation.detail

import app.cash.turbine.test
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.usecase.GetTransferQuoteUseCase
import com.bsb.newmobile.transfer.MainCoroutineRule
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.domain.usecase.GetTempRecipientUseCase
import io.mockk.coEvery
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
class TransferDetailViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getTempRecipientUseCase: GetTempRecipientUseCase = mockk()
    private val getTransferQuoteUseCase: GetTransferQuoteUseCase = mockk()
    private val getAccountsUseCase: com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase = mockk(relaxed = true)
    private lateinit var viewModel: TransferDetailViewModel

    private val mockTempRecipient = TempRecipient(
        inquiryId = "inq_01",
        name = "MUHAMMAD YAHYA",
        bankCode = "BSB",
        bankName = "Bank Sumselbabel",
        accountNumber = "1988877999",
    )

    private val mockQuote = TransferQuote(
        quoteId = "qt_01",
        transferType = "BSB",
        serviceLabel = "Transfer Sesama",
        executionLabel = "Segera",
        source = TransferAccountParty(accountNumber = "1988877771", productName = "Simpeda", ownerName = "ROBET"),
        destination = TransferAccountParty(name = "MUHAMMAD YAHYA", bankName = "Bank Sumselbabel", accountNumber = "1988877999"),
        amount = 500000L,
        fee = 0L,
        total = 500000L,
    )

    private val mockAccount = UserAccount(
        accountNumber = "1988877771",
        ownerName = "ROBET",
        accountType = "SAVINGS",
        productName = "Simpeda",
        balance = 1_000_000.0,
        isPrimary = true,
    )

    @Before
    fun setUp() {
        coEvery { getTempRecipientUseCase() } returns mockTempRecipient
        coEvery { getTransferQuoteUseCase(any(), any(), any(), any(), any(), any()) } returns mockQuote
        coEvery { getAccountsUseCase() } returns Result.success(listOf(mockAccount))
        viewModel = TransferDetailViewModel(getTempRecipientUseCase, getTransferQuoteUseCase, getAccountsUseCase)
    }

    @Test
    fun `when initialized then loads temp recipient from datastore`() = runTest {
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("MUHAMMAD YAHYA", state.recipient?.name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given empty amount when RequestQuote then sets isAmountEmptyError to true`() = runTest {
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        viewModel.state.test {
            val state = awaitItem()
            assertTrue(state.isAmountEmptyError)
            assertFalse(state.isConfirmationSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given empty amount error when UpdateAmount then clears isAmountEmptyError`() = runTest {
        viewModel.onIntent(TransferDetailIntent.RequestQuote)
        assertTrue(viewModel.state.value.isAmountEmptyError)

        viewModel.onIntent(TransferDetailIntent.UpdateAmount("50000"))

        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isAmountEmptyError)
            assertEquals("50000", state.amount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given amount greater than 10000 when RequestQuote then confirmation sheet opens`() = runTest {
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        assertTrue(viewModel.state.value.isTransferValid)

        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isLoadingQuote)
            assertTrue(state.isConfirmationSheetVisible)
            assertEquals("qt_01", state.quote?.quoteId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given quote fails when RequestQuote then sets quoteErrorMessage without toast`() =
        runTest {
            coEvery {
                getTransferQuoteUseCase(
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
                )
            } throws Exception("Saldo tidak cukup")
            viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))

            viewModel.effect.test {
                viewModel.onIntent(TransferDetailIntent.RequestQuote)

                expectNoEvents()
                cancelAndIgnoreRemainingEvents()
            }

            assertEquals("Saldo tidak cukup", viewModel.state.value.quoteErrorMessage)
            assertFalse(viewModel.state.value.isLoadingQuote)
            assertFalse(viewModel.state.value.isConfirmationSheetVisible)
        }

    @Test
    fun `given quote error when UpdateAmount then clears quoteErrorMessage`() = runTest {
        coEvery {
            getTransferQuoteUseCase(
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } throws Exception("Saldo tidak cukup")
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)
        assertEquals("Saldo tidak cukup", viewModel.state.value.quoteErrorMessage)

        viewModel.onIntent(TransferDetailIntent.UpdateAmount("600000"))

        assertEquals(null, viewModel.state.value.quoteErrorMessage)
    }

    @Test
    fun `when ExecuteTransfer then dismisses sheet and navigates to mpin`() = runTest {
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        viewModel.effect.test {
            viewModel.onIntent(TransferDetailIntent.ExecuteTransfer)

            val effect = awaitItem() as TransferDetailEffect.NavigateToMpin
            assertEquals("qt_01", effect.quoteId)
            assertEquals(null, effect.alias)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given alias when ExecuteTransfer then navigates to mpin with alias`() = runTest {
        viewModel.initAlias("Yahya Alias")
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        viewModel.effect.test {
            viewModel.onIntent(TransferDetailIntent.ExecuteTransfer)

            val effect = awaitItem() as TransferDetailEffect.NavigateToMpin
            assertEquals("Yahya Alias", effect.alias)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickChangeRecipient then emits NavigateToInputRecipient effect with filled amount, note and sourceAccountNumber`() =
        runTest {
            viewModel.onIntent(TransferDetailIntent.UpdateAmount("50000"))
            viewModel.onIntent(TransferDetailIntent.UpdateNote("Bayar kos"))

            viewModel.effect.test {
                viewModel.onIntent(TransferDetailIntent.ClickChangeRecipient)

                assertEquals(
                    TransferDetailEffect.NavigateToInputRecipient(
                        amount = "50000",
                        note = "Bayar kos",
                        sourceAccountNumber = "1988877771",
                    ),
                    awaitItem(),
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `when note exceeds 35 characters then truncates to 35 characters`() = runTest {
        viewModel.onIntent(TransferDetailIntent.UpdateNote("Transfer pembayaran kontrakan bulan Januari 2025"))
        assertEquals("Transfer pembayaran kontrakan bulan", viewModel.state.value.note)
    }

    @Test
    fun `when note contains newlines then replaces newlines with space and truncates`() = runTest {
        viewModel.onIntent(TransferDetailIntent.UpdateNote("Transfer\npembayaran kontrakan\nJanuari 2025"))
        assertEquals("Transfer pembayaran kontrakan Janua", viewModel.state.value.note)
    }

    @Test
    fun `when restoreDraft then refills amount, note, and source account only once`() = runTest {
        val account2 = mockAccount.copy(accountNumber = "1988877999", isPrimary = false)
        coEvery { getAccountsUseCase() } returns Result.success(listOf(mockAccount, account2))

        viewModel.restoreDraft(
            amount = "50000",
            note = "Bayar kos",
            sourceAccountNumber = "1988877999"
        )
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("75000"))
        viewModel.restoreDraft(
            amount = "50000",
            note = "Bayar kos",
            sourceAccountNumber = "1988877999"
        )

        assertEquals("75000", viewModel.state.value.amount)
        assertEquals("Bayar kos", viewModel.state.value.note)
        assertEquals("1988877999", viewModel.state.value.selectedSourceAccount?.accountNumber)
    }

    @Test
    fun `when Refresh then reloads accounts and sets isRefreshing to false when finished`() = runTest {
        val mockAccount = com.bsb.newmobile.shared.domain.model.UserAccount(
            accountNumber = "123456",
            ownerName = "ROBET",
            accountType = "Savings",
            productName = "Tabungan",
            formattedBalance = "Rp1.000.000",
            isPrimary = true,
        )
        coEvery { getAccountsUseCase() } returns Result.success(listOf(mockAccount))

        viewModel.onIntent(TransferDetailIntent.Refresh)

        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isRefreshing)
            assertEquals("123456", state.selectedSourceAccount?.accountNumber)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given non transferable primary account when Refresh then defaults to first transferable account`() =
        runTest {
            val primaryAccount = com.bsb.newmobile.shared.domain.model.UserAccount(
                accountNumber = "123456",
                ownerName = "ROBET",
                accountType = "Savings",
                productName = "Tabungan Berjangka",
                isPrimary = true,
                isTransferable = false,
            )
            val otherAccount = primaryAccount.copy(
                accountNumber = "654321",
                productName = "Tabungan",
                isPrimary = false,
                isTransferable = true,
            )
            coEvery { getAccountsUseCase() } returns Result.success(
                listOf(
                    primaryAccount,
                    otherAccount
                )
            )

            viewModel.onIntent(TransferDetailIntent.Refresh)

            viewModel.state.test {
                val state = awaitItem()
                assertEquals("654321", state.selectedSourceAccount?.accountNumber)
                assertEquals("654321", state.sourceAccount?.accountNumber)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `given recipient and source account with same account number when RequestQuote then sets isSameAccountError to true`() =
        runTest {
            val sameAccountRecipient = mockTempRecipient.copy(accountNumber = "1988877771")
            coEvery { getTempRecipientUseCase() } returns sameAccountRecipient

            val vm = TransferDetailViewModel(
                getTempRecipientUseCase,
                getTransferQuoteUseCase,
                getAccountsUseCase
            )

            vm.state.test {
                val state = awaitItem()
                assertTrue(state.isSourceAccountSameAsDestination)
                assertFalse(state.isSameAccountError)
                cancelAndIgnoreRemainingEvents()
            }

            vm.onIntent(TransferDetailIntent.UpdateAmount("500000"))
            vm.onIntent(TransferDetailIntent.RequestQuote)

            vm.state.test {
                val state = awaitItem()
                assertTrue(state.isSameAccountError)
                assertFalse(state.isConfirmationSheetVisible)
                assertFalse(state.isLoadingQuote)
                cancelAndIgnoreRemainingEvents()
            }

            vm.onIntent(TransferDetailIntent.UpdateAmount("600000"))
            assertTrue(vm.state.value.isSameAccountError)
        }

    @Test
    fun `given amount less than 10000 when RequestQuote then sets quoteErrorMessage for minimum transfer`() =
        runTest {
            viewModel.onIntent(TransferDetailIntent.UpdateAmount("5000"))
            viewModel.onIntent(TransferDetailIntent.RequestQuote)

            assertEquals("Nilai minimal transfer adalah Rp 10.000", viewModel.state.value.quoteErrorMessage)
            assertFalse(viewModel.state.value.isConfirmationSheetVisible)
        }

    @Test
    fun `given amount greater than balance when RequestQuote then sets quoteErrorMessage for insufficient balance`() =
        runTest {
            viewModel.onIntent(TransferDetailIntent.UpdateAmount("2000000"))
            viewModel.onIntent(TransferDetailIntent.RequestQuote)

            assertEquals("Saldo pada Rekening Sumber Anda tidak mencukupi", viewModel.state.value.quoteErrorMessage)
            assertFalse(viewModel.state.value.isConfirmationSheetVisible)
        }
}
