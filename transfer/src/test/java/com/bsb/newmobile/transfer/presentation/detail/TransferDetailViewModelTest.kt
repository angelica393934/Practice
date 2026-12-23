package com.bsb.newmobile.transfer.presentation.detail

import app.cash.turbine.test
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.shared.domain.usecase.GetTransferQuoteUseCase
import com.bsb.newmobile.transfer.MainCoroutineRule
import com.bsb.newmobile.transfer.data.repository.MockTransferServices
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.domain.model.TransferService
import com.bsb.newmobile.transfer.domain.model.TransferServiceStatus
import com.bsb.newmobile.transfer.domain.usecase.GetTempRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetTransferServicesUseCase
import com.bsb.newmobile.transfer.domain.usecase.IsTransferOtpRequiredUseCase
import com.bsb.newmobile.transfer.domain.usecase.RequestTransferOtpUseCase
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServiceCatalog
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
    private val isTransferOtpRequiredUseCase: IsTransferOtpRequiredUseCase = mockk()
    private val requestTransferOtpUseCase: RequestTransferOtpUseCase = mockk()
    private val getTransferServicesUseCase: GetTransferServicesUseCase = mockk()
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

    private val interbankRecipient = mockTempRecipient.copy(bankCode = "014", bankName = "Bank BCA")

    private val inhouseService = TransferService(
        serviceCode = TransferServiceCatalog.CODE_INHOUSE,
        fee = 0L,
        minAmount = 10_000L,
        maxAmount = 50_000_000L,
        availableMaxAmount = 50_000_000L,
    )

    private val mockServices = listOf(
        TransferService(serviceCode = TransferServiceCatalog.CODE_ONLINE, fee = 6_500L, minAmount = 10_000L, maxAmount = 50_000_000L),
        TransferService(serviceCode = TransferServiceCatalog.CODE_BI_FAST, fee = 2_500L, minAmount = 10_000L, maxAmount = 250_000_000L),
    )

    @Before
    fun setUp() {
        coEvery { getTempRecipientUseCase() } returns mockTempRecipient
        coEvery { getTransferQuoteUseCase(any(), any(), any(), any(), any(), any()) } returns mockQuote
        coEvery { getAccountsUseCase() } returns Result.success(listOf(mockAccount))
        coEvery { isTransferOtpRequiredUseCase(any()) } returns false
        coEvery { getTransferServicesUseCase(any(), any()) } returns Result.success(listOf(inhouseService))
        coEvery { getTransferServicesUseCase("INTERBANK", "014") } returns Result.success(mockServices)
        viewModel = createViewModel()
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
            assertEquals("qt_01", state.confirmation?.quote?.quoteId)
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

            val vm = createViewModel()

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

    private fun createViewModel() = TransferDetailViewModel(
        getTempRecipientUseCase,
        getTransferQuoteUseCase,
        getAccountsUseCase,
        isTransferOtpRequiredUseCase,
        requestTransferOtpUseCase,
        getTransferServicesUseCase,
    )

    @Test
    fun `given otp not required when ExecuteTransfer then does not request otp`() = runTest {
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        viewModel.effect.test {
            viewModel.onIntent(TransferDetailIntent.ExecuteTransfer)

            assertTrue(awaitItem() is TransferDetailEffect.NavigateToMpin)
            cancelAndIgnoreRemainingEvents()
        }
        coVerify(exactly = 0) { requestTransferOtpUseCase(any()) }
    }

    @Test
    fun `given otp required when ExecuteTransfer then requests otp and navigates to otp`() = runTest {
        val session = OtpSession(otpRef = "otp_ref_1", maskedPhone = "**** 2331", expiresIn = 180, resendIn = 170)
        coEvery { isTransferOtpRequiredUseCase(mockQuote) } returns true
        coEvery { requestTransferOtpUseCase("qt_01") } returns session
        viewModel.initAlias("Yahya Alias")
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        viewModel.effect.test {
            viewModel.onIntent(TransferDetailIntent.ExecuteTransfer)

            assertEquals(
                TransferDetailEffect.NavigateToOtp(session, "qt_01", "Yahya Alias"),
                awaitItem()
            )
            cancelAndIgnoreRemainingEvents()
        }
        assertFalse(viewModel.state.value.isConfirmationSheetVisible)
        assertFalse(viewModel.state.value.isExecutingTransfer)
    }

    @Test
    fun `given otp request fails when ExecuteTransfer then shows error and stays on confirmation`() = runTest {
        coEvery { isTransferOtpRequiredUseCase(mockQuote) } returns true
        coEvery { requestTransferOtpUseCase("qt_01") } throws Exception("OTP gagal dikirim")
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        viewModel.effect.test {
            viewModel.onIntent(TransferDetailIntent.ExecuteTransfer)

            assertEquals(TransferDetailEffect.ShowToast("OTP gagal dikirim"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals("OTP gagal dikirim", viewModel.state.value.errorMessage)
        assertFalse(viewModel.state.value.isExecutingTransfer)
    }
    @Test
    fun `when initialized then defaults to same bank and uses INHOUSE fee and limits`() {
        val state = viewModel.state.value
        assertFalse(state.isInterbank)
        assertEquals(listOf("INHOUSE"), state.transferServices.map { it.code })
        assertEquals(0L, state.transferFee)
        assertEquals(10_000L, state.minTransferAmount)
        assertEquals(50_000_000L, state.maxTransferAmount)
    }

    @Test
    fun `when initInterbank true then uses services from api and selects the first one`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        viewModel = createViewModel()

        viewModel.initInterbank(true)

        val state = viewModel.state.value
        assertTrue(state.isInterbank)
        assertEquals(listOf("ONLINE", "BI_FAST"), state.transferServices.map { it.code })
        assertTrue(state.transferServices.all { it.status == TransferServiceStatus.AVAILABLE })
        assertEquals("Transfer Online", state.selectedTransferService?.name)
        assertEquals(6_500L, state.transferFee)
        coVerify(exactly = 1) { getTransferServicesUseCase("INTERBANK", "014") }
    }

    @Test
    fun `given services request fails when interbank then shows general error and default limits`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        coEvery { getTransferServicesUseCase(any(), any()) } returns Result.failure(Exception("boom"))
        viewModel = createViewModel()
        // Same-bank failure is silent
        assertNull(viewModel.state.value.generalError)

        viewModel.initInterbank(true)

        val state = viewModel.state.value
        assertTrue(state.transferServices.isEmpty())
        assertNull(state.selectedTransferService)
        assertEquals(0L, state.transferFee)
        assertEquals(DEFAULT_MIN_TRANSFER_AMOUNT, state.minTransferAmount)
        assertEquals(DEFAULT_MAX_TRANSFER_AMOUNT, state.maxTransferAmount)
        assertTrue(state.generalError != null)

        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        coVerify(exactly = 0) { getTransferQuoteUseCase(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `given matching account numbers at different banks when RequestQuote then requests interbank quote`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient.copy(accountNumber = mockAccount.accountNumber)
        viewModel = createViewModel()
        viewModel.initInterbank(true)

        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        assertFalse(viewModel.state.value.isSameAccountError)
        coVerify(exactly = 1) {
            getTransferQuoteUseCase("INTERBANK", mockAccount.accountNumber, interbankRecipient.inquiryId, null, "500000", "")
        }
    }

    @Test
    fun `given selected RTGS service and matching quote then confirmation shows its fee and total`() = runTest {
        val rtgs = TransferService(
            serviceCode = TransferServiceCatalog.CODE_BI_RTGS,
            fee = 30_000L,
            minAmount = 100_000_000L,
            maxAmount = 1_000_000_000L,
        )
        val amount = 125_000_000L
        val quote = mockQuote.copy(
            transferType = interbankRecipient.bankCode,
            serviceLabel = "BI-RTGS",
            amount = amount,
            fee = rtgs.fee,
            total = amount + rtgs.fee,
        )
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        coEvery { getTransferServicesUseCase("INTERBANK", "014") } returns Result.success(mockServices + rtgs)
        coEvery { getAccountsUseCase() } returns Result.success(listOf(mockAccount.copy(balance = 500_000_000.0)))
        coEvery { getTransferQuoteUseCase(any(), any(), any(), any(), any(), any()) } returns quote
        viewModel = createViewModel()
        viewModel.initInterbank(true)
        val selectedService = viewModel.state.value.transferServices.first { it.code == rtgs.serviceCode }
        viewModel.onIntent(TransferDetailIntent.SelectTransferService(selectedService))

        viewModel.onIntent(TransferDetailIntent.UpdateAmount(amount.toString()))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        val confirmation = checkNotNull(viewModel.state.value.confirmation)
        assertEquals("BI-RTGS", confirmation.serviceLabel)
        assertEquals(30_000L, confirmation.fee)
        assertEquals(125_030_000L, confirmation.total)
        assertTrue(confirmation.matchesQuote)
    }

    @Test
    fun `given interbank quote with different fee then shows selected fee and blocks transfer`() = runTest {
        val quote = mockQuote.copy(transferType = "014", serviceLabel = "Transfer Online")
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        coEvery { getTransferQuoteUseCase(any(), any(), any(), any(), any(), any()) } returns quote
        viewModel = createViewModel()
        viewModel.initInterbank(true)

        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        val confirmation = checkNotNull(viewModel.state.value.confirmation)
        assertEquals(6_500L, confirmation.fee)
        assertEquals(506_500L, confirmation.total)
        assertEquals(quote, confirmation.quote)
        assertFalse(confirmation.matchesQuote)

        viewModel.effect.test {
            viewModel.onIntent(TransferDetailIntent.ExecuteTransfer)
            expectNoEvents()
        }
    }

    @Test
    fun `given daily limit below max when RequestQuote above it then shows max error with remaining amount`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        coEvery { getTransferServicesUseCase("INTERBANK", "014") } returns Result.success(
            listOf(mockServices[1].copy(availableMaxAmount = 50_000_000L))
        )
        coEvery { getAccountsUseCase() } returns Result.success(listOf(mockAccount.copy(balance = 500_000_000.0)))
        viewModel = createViewModel()
        viewModel.initInterbank(true)
        assertEquals(50_000_000L, viewModel.state.value.maxTransferAmount)

        viewModel.onIntent(TransferDetailIntent.UpdateAmount("60000000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        assertEquals("Nilai maksimal transfer adalah Rp 50.000.000", viewModel.state.value.quoteErrorMessage)
        assertFalse(viewModel.state.value.isConfirmationSheetVisible)
    }

    @Test
    fun `given service minimum above amount when RequestQuote then shows service minimum`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        coEvery { getTransferServicesUseCase("INTERBANK", "014") } returns Result.success(
            listOf(TransferService(serviceCode = "BI_RTGS", fee = 30_000L, minAmount = 100_000_000L, maxAmount = 1_000_000_000L))
        )
        viewModel = createViewModel()
        viewModel.initInterbank(true)

        viewModel.onIntent(TransferDetailIntent.UpdateAmount("500000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)

        assertEquals("Nilai minimal transfer adalah Rp 100.000.000", viewModel.state.value.quoteErrorMessage)
    }

    @Test
    fun `when selecting another service then max limit follows it and old amount error clears`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        coEvery { getAccountsUseCase() } returns Result.success(listOf(mockAccount.copy(balance = 500_000_000.0)))
        viewModel = createViewModel()
        viewModel.initInterbank(true)
        viewModel.onIntent(TransferDetailIntent.UpdateAmount("60000000"))
        viewModel.onIntent(TransferDetailIntent.RequestQuote)
        assertTrue(viewModel.state.value.quoteErrorMessage != null)

        val biFast = viewModel.state.value.transferServices.first { it.code == "BI_FAST" }
        viewModel.onIntent(TransferDetailIntent.SelectTransferService(biFast))

        assertEquals(250_000_000L, viewModel.state.value.maxTransferAmount)
        assertNull(viewModel.state.value.quoteErrorMessage)
        assertTrue(viewModel.state.value.isTransferValid)
    }

    @Test
    fun `when ClickScheduledTransfer then shows coming soon sheet and DismissComingSoonSheet hides it`() {
        viewModel.onIntent(TransferDetailIntent.ClickScheduledTransfer)
        assertTrue(viewModel.state.value.isComingSoonSheetVisible)

        viewModel.onIntent(TransferDetailIntent.DismissComingSoonSheet)
        assertFalse(viewModel.state.value.isComingSoonSheetVisible)
    }

    @Test
    fun `when ClickChangeTransferService then opens sheet and Dismiss closes it`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        viewModel = createViewModel()
        viewModel.initInterbank(true)

        viewModel.onIntent(TransferDetailIntent.ClickChangeTransferService)
        assertTrue(viewModel.state.value.isTransferServiceSheetVisible)

        viewModel.onIntent(TransferDetailIntent.DismissTransferServiceSheet)
        assertFalse(viewModel.state.value.isTransferServiceSheetVisible)
    }

    @Test
    fun `given available service when SelectTransferService then selects it and closes sheet`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        viewModel = createViewModel()
        viewModel.initInterbank(true)
        viewModel.onIntent(TransferDetailIntent.ClickChangeTransferService)
        val biFast = viewModel.state.value.transferServices.first { it.code == "BI_FAST" }

        viewModel.onIntent(TransferDetailIntent.SelectTransferService(biFast))

        assertEquals(biFast, viewModel.state.value.selectedTransferService)
        assertEquals(2_500L, viewModel.state.value.transferFee)
        assertFalse(viewModel.state.value.isTransferServiceSheetVisible)
    }

    @Test
    fun `given coming soon or maintenance service when SelectTransferService then selection is unchanged`() {
        coEvery { getTempRecipientUseCase() } returns interbankRecipient
        coEvery { getTransferServicesUseCase("INTERBANK", "014") } returns Result.success(MockTransferServices.interbank)
        viewModel = createViewModel()
        viewModel.initInterbank(true)
        viewModel.onIntent(TransferDetailIntent.ClickChangeTransferService)
        val unavailable = viewModel.state.value.transferServices.filterNot { it.isSelectable }
        assertEquals(listOf("BI_RTGS", "BI_FAST"), unavailable.map { it.code })

        unavailable.forEach { viewModel.onIntent(TransferDetailIntent.SelectTransferService(it)) }

        assertEquals("ONLINE", viewModel.state.value.selectedTransferServiceCode)
        assertTrue(viewModel.state.value.isTransferServiceSheetVisible)
    }
}
