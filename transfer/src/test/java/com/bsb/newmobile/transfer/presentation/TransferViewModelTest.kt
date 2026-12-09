package com.bsb.newmobile.transfer.presentation

import app.cash.turbine.test
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.transfer.MainCoroutineRule
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.domain.usecase.DeleteSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetRecentRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.InquireRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveTempRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.UpdateSavedRecipientAliasUseCase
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
class TransferViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getRecentRecipientsUseCase: GetRecentRecipientsUseCase = mockk()
    private val getSavedRecipientsUseCase: GetSavedRecipientsUseCase = mockk()
    private val updateSavedRecipientAliasUseCase: UpdateSavedRecipientAliasUseCase = mockk()
    private val deleteSavedRecipientsUseCase: DeleteSavedRecipientsUseCase = mockk()
    private val inquireRecipientUseCase: InquireRecipientUseCase = mockk()
    private val saveTempRecipientUseCase: SaveTempRecipientUseCase = mockk()
    private lateinit var viewModel: TransferViewModel

    private val mockRecipients = listOf(
        TransferRecipient(
            name = "Muhammad Yahya",
            bankCode = "BSB",
            bankName = "Bank Sumselbabel",
            accountNumber = "1988877771",
            lastTransferAt = "2025-08-20T04:20:00+07:00",
            nameInitials = "MY"
        )
    )

    private val mockSavedRecipients = listOf(
        TransferRecipient(
            name = "Mustofa Ibrahim",
            bankCode = "MANDIRI",
            bankName = "Bank Mandiri",
            accountNumber = "176619726561521",
            nameInitials = "MI"
        )
    )

    @Before
    fun setUp() {
        coEvery { getRecentRecipientsUseCase() } returns mockRecipients
        coEvery { getSavedRecipientsUseCase() } returns mockSavedRecipients
    }

    private fun createViewModel() {
        viewModel = TransferViewModel(
            getRecentRecipientsUseCase,
            getSavedRecipientsUseCase,
            updateSavedRecipientAliasUseCase,
            deleteSavedRecipientsUseCase,
            inquireRecipientUseCase,
            saveTempRecipientUseCase,
        )
    }

    @Test
    fun `given initial load when viewModel created then state emits success with recipients`() = runTest {
        // Given
        coEvery { getRecentRecipientsUseCase() } returns mockRecipients
        coEvery { getSavedRecipientsUseCase() } returns mockSavedRecipients

        // When
        createViewModel()

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertTrue(state.recipientsState is ScreenState.Success)
            val data = (state.recipientsState as ScreenState.Success).data
            assertEquals(mockRecipients, data)
            assertEquals(TransferTab.RECENT, state.selectedTab)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given error on load when LoadRecentRecipients then state emits error without toast`() =
        runTest {
        // Given
        val errorMessage = "Network failure"
        coEvery { getRecentRecipientsUseCase() } throws RuntimeException(errorMessage)
        coEvery { getSavedRecipientsUseCase() } returns mockSavedRecipients

        // When
        createViewModel()

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertTrue(state.recipientsState is ScreenState.Error)
            assertEquals(errorMessage, (state.recipientsState as ScreenState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }

        viewModel.effect.test {
            expectNoEvents()
        }
    }

    @Test
    fun `when SelectTab SAVED then state updates selectedTab`() = runTest {
        // Given
        createViewModel()

        // When
        viewModel.onIntent(TransferIntent.SelectTab(TransferTab.SAVED))

        // Then
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(TransferTab.SAVED, state.selectedTab)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when SelectRecipient then state updates selectedRecipient and effect NavigateToTransferDetail emitted`() = runTest {
        // Given
        val recipient = mockRecipients.first()
        val inquiry = RecipientInquiry(
            inquiryId = "inq_123",
            name = recipient.name,
            initials = recipient.nameInitials,
            bankCode = recipient.bankCode,
            bankName = recipient.bankName,
            accountNumber = recipient.accountNumber,
        )
        coEvery { inquireRecipientUseCase(recipient.bankCode, recipient.accountNumber) } returns inquiry
        coEvery { saveTempRecipientUseCase(any()) } returns Unit

        createViewModel()

        // When
        viewModel.effect.test {
            viewModel.onIntent(TransferIntent.SelectRecipient(recipient))

            // Then
            val effect = awaitItem() as TransferEffect.NavigateToTransferDetail
            assertEquals(recipient, effect.recipient)
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(recipient, viewModel.state.value.selectedRecipient)
    }

    @Test
    fun `given E_TRF_3 when SelectRecipient then shows transfer error bottom sheet without navigating`() =
        runTest {
            // Given
            val recipient = mockRecipients.first()
            val errorMessage = "Tidak Dapat Kirim ke Rekening Ini"
            coEvery {
                inquireRecipientUseCase(
                    recipient.bankCode,
                    recipient.accountNumber
                )
            } throws ApiException(
                httpStatusCode = 400,
                code = "E_TRF_3",
                message = errorMessage
            )

            createViewModel()

            // When
            viewModel.effect.test {
                viewModel.onIntent(TransferIntent.SelectRecipient(recipient))

                // Then
                expectNoEvents()
            }

            assertEquals(errorMessage, viewModel.state.value.transferErrorBottomSheetMessage)
            assertFalse(viewModel.state.value.isSelectingRecipient)

            viewModel.onIntent(TransferIntent.DismissTransferErrorBottomSheet)
            assertEquals(null, viewModel.state.value.transferErrorBottomSheetMessage)
        }

    @Test
    fun `when ClickTransferNow then effect NavigateToNewTransfer emitted`() = runTest {
        // Given
        createViewModel()

        // When
        viewModel.effect.test {
            viewModel.onIntent(TransferIntent.ClickTransferNow)

            // Then
            val effect = awaitItem()
            assertTrue(effect is TransferEffect.NavigateToNewTransfer)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given recent and saved empty when viewModel created then effect SkipToNewTransfer emitted`() =
        runTest {
            // Given
            coEvery { getRecentRecipientsUseCase() } returns emptyList()
            coEvery { getSavedRecipientsUseCase() } returns emptyList()

            // When
            createViewModel()

            // Then
            viewModel.effect.test {
                assertEquals(TransferEffect.SkipToNewTransfer, awaitItem())
                expectNoEvents()
            }
        }

    @Test
    fun `given only recent empty when viewModel created then no effect emitted`() = runTest {
        // Given
        coEvery { getRecentRecipientsUseCase() } returns emptyList()

        // When
        createViewModel()

        // Then
        viewModel.effect.test {
            expectNoEvents()
        }
    }

    @Test
    fun `given only saved empty when viewModel created then no effect emitted`() = runTest {
        // Given
        coEvery { getSavedRecipientsUseCase() } returns emptyList()

        // When
        createViewModel()

        // Then
        viewModel.effect.test {
            expectNoEvents()
        }
    }

    @Test
    fun `given recent empty and saved load fails when viewModel created then no skip emitted`() =
        runTest {
            // Given
            coEvery { getRecentRecipientsUseCase() } returns emptyList()
            coEvery { getSavedRecipientsUseCase() } throws RuntimeException("Network failure")

            // When
            createViewModel()

            // Then
            viewModel.effect.test {
                expectNoEvents()
            }
        }

    @Test
    fun `when ClickBack then effect NavigateBack emitted`() = runTest {
        // Given
        createViewModel()

        // When
        viewModel.effect.test {
            viewModel.onIntent(TransferIntent.ClickBack)

            // Then
            val effect = awaitItem()
            assertTrue(effect is TransferEffect.NavigateBack)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ClickEditRecipient then opens edit sheet with recipient alias as default aliasInput`() = runTest {
        // Given
        createViewModel()
        val recipientWithAlias = TransferRecipient(
            name = "Mustofa Ibrahim",
            bankCode = "MANDIRI",
            bankName = "Bank Mandiri",
            accountNumber = "176619726561521",
            nameInitials = "MI",
            alias = "Mustofa Alias",
        )

        // When
        viewModel.onIntent(TransferIntent.ClickEditRecipient(recipientWithAlias))

        // Then
        val state = viewModel.state.value
        assertTrue(state.isEditBottomSheetVisible)
        assertEquals(recipientWithAlias, state.editingRecipient)
        assertEquals("Mustofa Alias", state.aliasInput)
    }

    @Test
    fun `given duplicate alias when SaveRecipientAlias then sets aliasErrorMessage and does not update alias`() = runTest {
        // Given
        createViewModel()
        val editingRecipient = mockSavedRecipients.first()
        val duplicateAlias = "Existing Alias"
        val existingSavedRecipient = TransferRecipient(
            id = "other_id",
            name = "Other Recipient",
            bankCode = "BCA",
            bankName = "Bank BCA",
            accountNumber = "999888777",
            alias = duplicateAlias,
        )
        coEvery { getSavedRecipientsUseCase(query = duplicateAlias) } returns listOf(existingSavedRecipient)

        viewModel.onIntent(TransferIntent.ClickEditRecipient(editingRecipient))

        // When
        viewModel.onIntent(TransferIntent.SaveRecipientAlias(editingRecipient.id, duplicateAlias))

        // Then
        val state = viewModel.state.value
        assertEquals("Nama alias sudah digunakan, coba lagi menggunakan nama yang lain.", state.aliasErrorMessage)
        assertFalse(state.isUpdatingAlias)
    }

    @Test
    fun `given unique alias when SaveRecipientAlias then updates alias successfully`() = runTest {
        // Given
        createViewModel()
        val editingRecipient = mockSavedRecipients.first()
        val newAlias = "New Unique Alias"
        coEvery { getSavedRecipientsUseCase(query = newAlias) } returns emptyList()
        coEvery { updateSavedRecipientAliasUseCase(editingRecipient.id, newAlias) } returns true

        viewModel.onIntent(TransferIntent.ClickEditRecipient(editingRecipient))

        // When
        viewModel.onIntent(TransferIntent.SaveRecipientAlias(editingRecipient.id, newAlias))

        // Then
        val state = viewModel.state.value
        assertEquals(null, state.aliasErrorMessage)
        assertFalse(state.isEditBottomSheetVisible)
    }
}
