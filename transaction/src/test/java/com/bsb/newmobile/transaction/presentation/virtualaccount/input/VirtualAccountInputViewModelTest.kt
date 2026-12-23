package com.bsb.newmobile.transaction.presentation.virtualaccount.input

import app.cash.turbine.test
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedRecipientState
import com.bsb.newmobile.transaction.domain.usecase.InquireVirtualAccountUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VirtualAccountInputViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val inquireVirtualAccountUseCase: InquireVirtualAccountUseCase = mockk()
    private lateinit var viewModel: VirtualAccountInputViewModel

    private val sampleService = VirtualAccountInputService(
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = "Pajak Daerah Belitung",
        logoUrl = "https://cdn.example.com/va.png",
        prefixCode = "90532",
        subscriberNumberMinLength = 10,
        subscriberNumberMaxLength = 10,
    )

    @Before
    fun setUp() {
        viewModel = VirtualAccountInputViewModel(inquireVirtualAccountUseCase)
    }

    @Test
    fun `initialize from saved list prefills subscriber number and forwards savedRecipientId on checkVa`() = runTest {
        val inquiry = sampleInquiry(isAlreadySaved = true)
        coEvery {
            inquireVirtualAccountUseCase(
                serviceCode = "VA_PAJAK_BELITUNG",
                prefixCode = "90532",
                subscriberNumber = "8000123456",
                savedRecipientId = "SAV-883920",
            )
        } returns inquiry

        viewModel.onIntent(
            VirtualAccountInputIntent.Initialize(
                service = sampleService,
                subscriberNumber = "8000123456",
                savedRecipientId = "SAV-883920",
            )
        )

        assertTrue(viewModel.state.value.isInitialized)
        assertTrue(viewModel.state.value.isFormValid)
        assertEquals("8000123456", viewModel.state.value.subscriberNumber)
        assertEquals("SAV-883920", viewModel.state.value.savedRecipientId)

        viewModel.onIntent(VirtualAccountInputIntent.CheckVa)
        runCurrent()

        assertTrue(viewModel.state.value.isDetailSheetVisible)
        assertEquals(inquiry, viewModel.state.value.inquiry)
        assertFalse(viewModel.state.value.isSaveAvailable)
        coVerify(exactly = 1) {
            inquireVirtualAccountUseCase(
                serviceCode = "VA_PAJAK_BELITUNG",
                prefixCode = "90532",
                subscriberNumber = "8000123456",
                savedRecipientId = "SAV-883920",
            )
        }
    }

    @Test
    fun `editing subscriber number after saved prefill clears savedRecipientId`() = runTest {
        val inquiry = sampleInquiry(isAlreadySaved = false)
        coEvery {
            inquireVirtualAccountUseCase(
                serviceCode = "VA_PAJAK_BELITUNG",
                prefixCode = "90532",
                subscriberNumber = "8000123459",
                savedRecipientId = null,
            )
        } returns inquiry

        viewModel.onIntent(
            VirtualAccountInputIntent.Initialize(
                service = sampleService,
                subscriberNumber = "8000123456",
                savedRecipientId = "SAV-883920",
            )
        )
        viewModel.onIntent(VirtualAccountInputIntent.UpdateSubscriberNumber("8000123459"))

        assertEquals("8000123459", viewModel.state.value.subscriberNumber)
        assertNull(viewModel.state.value.savedRecipientId)

        viewModel.onIntent(VirtualAccountInputIntent.CheckVa)
        runCurrent()

        coVerify(exactly = 1) {
            inquireVirtualAccountUseCase(
                serviceCode = "VA_PAJAK_BELITUNG",
                prefixCode = "90532",
                subscriberNumber = "8000123459",
                savedRecipientId = null,
            )
        }
    }

    @Test
    fun `manual initialization sends null savedRecipientId on checkVa`() = runTest {
        val inquiry = sampleInquiry(isAlreadySaved = false)
        coEvery {
            inquireVirtualAccountUseCase(
                serviceCode = "VA_PAJAK_BELITUNG",
                prefixCode = "90532",
                subscriberNumber = "8000123456",
                savedRecipientId = null,
            )
        } returns inquiry

        viewModel.onIntent(VirtualAccountInputIntent.Initialize(service = sampleService))
        viewModel.onIntent(VirtualAccountInputIntent.UpdateSubscriberNumber("8000123456"))
        viewModel.onIntent(VirtualAccountInputIntent.CheckVa)
        runCurrent()

        assertNull(viewModel.state.value.savedRecipientId)
        coVerify(exactly = 1) {
            inquireVirtualAccountUseCase(
                serviceCode = "VA_PAJAK_BELITUNG",
                prefixCode = "90532",
                subscriberNumber = "8000123456",
                savedRecipientId = null,
            )
        }
    }

    @Test
    fun `confirmPayment sends null alias when recipient is already saved`() = runTest {
        val inquiry = sampleInquiry(isAlreadySaved = true)
        coEvery {
            inquireVirtualAccountUseCase(any(), any(), any(), any())
        } returns inquiry

        viewModel.onIntent(
            VirtualAccountInputIntent.Initialize(
                service = sampleService,
                subscriberNumber = "8000123456",
                savedRecipientId = "SAV-883920",
            )
        )
        viewModel.onIntent(VirtualAccountInputIntent.CheckVa)
        runCurrent()
        viewModel.onIntent(VirtualAccountInputIntent.ToggleSave(true))
        viewModel.onIntent(VirtualAccountInputIntent.UpdateAliasName("Alias Baru"))

        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountInputIntent.ConfirmPayment)
            assertEquals(
                VirtualAccountInputEffect.NavigateToPaymentConfirmation(
                    inquiry = inquiry,
                    alias = null,
                ),
                awaitItem(),
            )
        }
    }

    private fun sampleInquiry(isAlreadySaved: Boolean) = VirtualAccountInquiry(
        inquiryId = "INQ-1",
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = "Pajak Daerah Belitung",
        fullVaNumber = "905328000123456",
        customerName = "BUDI SANTOSO",
        savedRecipient = VirtualAccountSavedRecipientState(
            isAlreadySaved = isAlreadySaved,
            savedRecipientId = "SAV-883920".takeIf { isAlreadySaved },
            savedAlias = "Pajak Rumah Belitung".takeIf { isAlreadySaved },
            currentSavedCount = 3,
            maxSavedLimit = 20,
            canSaveMore = true,
        ),
    )
}
