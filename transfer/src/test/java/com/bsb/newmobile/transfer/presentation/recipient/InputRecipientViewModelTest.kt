package com.bsb.newmobile.transfer.presentation.recipient

import app.cash.turbine.test
import com.bsb.newmobile.transfer.MainCoroutineRule
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.domain.usecase.GetSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.InquireRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveTempRecipientUseCase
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
class InputRecipientViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val inquireRecipientUseCase: InquireRecipientUseCase = mockk()
    private val saveTempRecipientUseCase: SaveTempRecipientUseCase = mockk(relaxed = true)
    private val getSavedRecipientsUseCase: GetSavedRecipientsUseCase = mockk(relaxed = true)
    private lateinit var viewModel: InputRecipientViewModel

    private val mockInquiry = RecipientInquiry(
        inquiryId = "inq_01JB76WWGSXCA6JANCTXV3XHYY",
        name = "MUHAMMAD YAHYA",
        initials = "MY",
        bankCode = "BSB",
        bankName = "Bank Sumselbabel",
        accountNumber = "1988877999",
        expiresIn = 300,
    )

    @Before
    fun setUp() {
        coEvery { inquireRecipientUseCase(any(), any()) } returns mockInquiry
        coEvery { getSavedRecipientsUseCase(any()) } returns emptyList()
        viewModel = InputRecipientViewModel(
            inquireRecipientUseCase,
            saveTempRecipientUseCase,
            getSavedRecipientsUseCase,
        )
    }

    @Test
    fun `given bank and account number when CheckAccount then inquiry succeeds and bottom sheet opens`() = runTest {
        val bank = Bank("BSB", "Bank Sumselbabel")
        viewModel.onIntent(InputRecipientIntent.SelectBank(bank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("1988877999"))

        assertTrue(viewModel.state.value.isFormValid)

        viewModel.onIntent(InputRecipientIntent.CheckAccount)

        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertTrue(state.isBottomSheetVisible)
            assertEquals("MUHAMMAD YAHYA", state.inquiryResult?.name)
            assertEquals("MUHAMMAD YAHYA", state.aliasName)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given BSB bank when account number updated then limits to 11 digits`() = runTest {
        val bsbBank = Bank("BSB", "Bank Sumselbabel", isSameBank = true)
        viewModel.onIntent(InputRecipientIntent.SelectBank(bsbBank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("12345678901234567890"))
        assertEquals("12345678901", viewModel.state.value.accountNumber)
    }

    @Test
    fun `given other bank when account number updated then does not limit to 11 digits`() = runTest {
        val otherBank = Bank("014", "Bank BCA", isSameBank = false)
        viewModel.onIntent(InputRecipientIntent.SelectBank(otherBank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("12345678901234567890"))
        assertEquals("12345678901234567890", viewModel.state.value.accountNumber)
    }

    @Test
    fun `when account number pasted with name or newlines then filters digits`() = runTest {
        val otherBank = Bank("014", "Bank BCA", isSameBank = false)
        viewModel.onIntent(InputRecipientIntent.SelectBank(otherBank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("1988877771123\nMuhammad Yahya"))
        assertEquals("1988877771123", viewModel.state.value.accountNumber)
    }

    @Test
    fun `when toggle save recipient then updates isSaveRecipientChecked`() = runTest {
        viewModel.onIntent(InputRecipientIntent.ToggleSaveRecipient(true))
        assertTrue(viewModel.state.value.isSaveRecipientChecked)

        viewModel.onIntent(InputRecipientIntent.UpdateAliasName("Yahya Pribadi"))
        assertEquals("Yahya Pribadi", viewModel.state.value.aliasName)
    }

    @Test
    fun `when confirm recipient then saves to temp recipient and navigates to transfer detail`() = runTest {
        val bank = Bank("BSB", "Bank Sumselbabel")
        viewModel.onIntent(InputRecipientIntent.SelectBank(bank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("1988877999"))
        viewModel.onIntent(InputRecipientIntent.CheckAccount)

        viewModel.effect.test {
            viewModel.onIntent(InputRecipientIntent.ConfirmRecipient)

            val effect = awaitItem() as InputRecipientEffect.NavigateToTransferDetail
            assertEquals(null, effect.alias)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify { saveTempRecipientUseCase(any()) }
        assertFalse(viewModel.state.value.isBottomSheetVisible)
    }

    @Test
    fun `when confirm recipient with save recipient checked then passes trimmed alias to transfer detail`() =
        runTest {
        val bank = Bank("BSB", "Bank Sumselbabel")
        viewModel.onIntent(InputRecipientIntent.SelectBank(bank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("1988877999"))
        viewModel.onIntent(InputRecipientIntent.CheckAccount)
        viewModel.onIntent(InputRecipientIntent.ToggleSaveRecipient(true))
            viewModel.onIntent(InputRecipientIntent.UpdateAliasName(" Yahya Alias "))

        viewModel.effect.test {
            viewModel.onIntent(InputRecipientIntent.ConfirmRecipient)

            val effect = awaitItem() as InputRecipientEffect.NavigateToTransferDetail
            assertEquals("Yahya Alias", effect.alias)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given error code with E_TRF exception when CheckAccount then shows transfer error bottom sheet with api message`() = runTest {
        val bank = Bank("BSB", "Bank Sumselbabel")
        val apiErrorMessage = "Nomor Rekening Tidak Ditemukan"
        coEvery { inquireRecipientUseCase(any(), any()) } throws com.bsb.newmobile.core.exceptions.ApiException(
            httpStatusCode = 400,
            code = "E_TRF_2",
            message = apiErrorMessage
        )

        viewModel.onIntent(InputRecipientIntent.SelectBank(bank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("1988877999"))
        viewModel.onIntent(InputRecipientIntent.CheckAccount)

        viewModel.state.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals(apiErrorMessage, state.transferErrorBottomSheetMessage)
            cancelAndIgnoreRemainingEvents()
        }

        viewModel.onIntent(InputRecipientIntent.DismissTransferErrorBottomSheet)
        assertEquals(null, viewModel.state.value.transferErrorBottomSheetMessage)
    }

    @Test
    fun `when confirm recipient with duplicate alias then shows duplicate alias error`() = runTest {
        val bank = Bank("BSB", "Bank Sumselbabel")
        viewModel.onIntent(InputRecipientIntent.SelectBank(bank))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("1988877999"))
        viewModel.onIntent(InputRecipientIntent.CheckAccount)
        viewModel.onIntent(InputRecipientIntent.ToggleSaveRecipient(true))
        viewModel.onIntent(InputRecipientIntent.UpdateAliasName("Existing Alias"))

        coEvery { getSavedRecipientsUseCase("Existing Alias") } returns listOf(
            com.bsb.newmobile.transfer.domain.model.TransferRecipient(
                name = "Existing Beneficiary",
                bankCode = "BSB",
                bankName = "Bank Sumselbabel",
                accountNumber = "12345678",
                alias = "Existing Alias",
            )
        )

        viewModel.onIntent(InputRecipientIntent.ConfirmRecipient)

        viewModel.state.test {
            val state = awaitItem()
            assertEquals("Nama alias sudah digunakan, coba lagi menggunakan nama yang lain.", state.aliasErrorMessage)
            assertTrue(state.isBottomSheetVisible)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given saved account when CheckAccount then toggle is off and alias is autofilled`() =
        runTest {
            mockSavedAccount()

            viewModel.onIntent(InputRecipientIntent.ToggleSaveRecipient(true))
            checkAccount()

            assertFalse(viewModel.state.value.isSaveRecipientChecked)

            viewModel.onIntent(InputRecipientIntent.ToggleSaveRecipient(true))

            assertEquals("Yahya Pribadi", viewModel.state.value.aliasName)
        }

    @Test
    fun `given saved account with unchanged alias when confirm then passes no alias and no duplicate error`() =
        runTest {
            mockSavedAccount()
            coEvery { getSavedRecipientsUseCase("Yahya Pribadi") } returns listOf(savedRecipient)
            checkAccount()
            viewModel.onIntent(InputRecipientIntent.ToggleSaveRecipient(true))

            viewModel.effect.test {
                viewModel.onIntent(InputRecipientIntent.ConfirmRecipient)

                val effect = awaitItem() as InputRecipientEffect.NavigateToTransferDetail
                assertEquals(null, effect.alias)
                cancelAndIgnoreRemainingEvents()
            }

            assertEquals(null, viewModel.state.value.aliasErrorMessage)
            coVerify { saveTempRecipientUseCase(any()) }
        }

    private val savedRecipient = com.bsb.newmobile.transfer.domain.model.TransferRecipient(
        name = "MUHAMMAD YAHYA",
        bankCode = "BSB",
        bankName = "Bank Sumselbabel",
        accountNumber = "1988877999",
        alias = "Yahya Pribadi",
    )

    private fun mockSavedAccount() {
        coEvery { inquireRecipientUseCase(any(), any()) } returns mockInquiry.copy(isSaved = true)
        coEvery { getSavedRecipientsUseCase("1988877999") } returns listOf(savedRecipient)
    }

    private fun checkAccount() {
        viewModel.onIntent(InputRecipientIntent.SelectBank(Bank("BSB", "Bank Sumselbabel")))
        viewModel.onIntent(InputRecipientIntent.UpdateAccountNumber("1988877999"))
        viewModel.onIntent(InputRecipientIntent.CheckAccount)
    }
}
