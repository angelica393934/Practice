package com.bsb.newmobile.transaction.presentation.virtualaccount.saved

import androidx.paging.PagingData
import app.cash.turbine.test
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.usecase.DeleteVirtualAccountSavedUseCase
import com.bsb.newmobile.transaction.domain.usecase.EditVirtualAccountSavedUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountSavedListUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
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
class VirtualAccountSavedListViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getVirtualAccountSavedListUseCase: GetVirtualAccountSavedListUseCase = mockk()
    private val editVirtualAccountSavedUseCase: EditVirtualAccountSavedUseCase = mockk()
    private val deleteVirtualAccountSavedUseCase: DeleteVirtualAccountSavedUseCase = mockk()
    private lateinit var viewModel: VirtualAccountSavedListViewModel

    private val debounceMillis = VirtualAccountSavedListViewModel.SEARCH_DEBOUNCE.inWholeMilliseconds

    @Before
    fun setUp() {
        every { getVirtualAccountSavedListUseCase(any()) } returns flowOf(PagingData.from(listOf(savedItem())))
        coEvery { editVirtualAccountSavedUseCase(any(), any()) } answers {
            savedItem().copy(alias = secondArg())
        }
        coEvery { deleteVirtualAccountSavedUseCase(any()) } just Runs
        viewModel = VirtualAccountSavedListViewModel(
            getVirtualAccountSavedListUseCase = getVirtualAccountSavedListUseCase,
            editVirtualAccountSavedUseCase = editVirtualAccountSavedUseCase,
            deleteVirtualAccountSavedUseCase = deleteVirtualAccountSavedUseCase,
        )
    }

    private fun TestScope.collectSavedItems() {
        backgroundScope.launch { viewModel.savedItems.collect {} }
        runCurrent()
    }

    @Test
    fun `when collected initially then loads saved list with an empty keyword`() = runTest {
        collectSavedItems()

        verify(exactly = 1) { getVirtualAccountSavedListUseCase("") }
    }

    @Test
    fun `when typing then query updates at once and keyword only after debounce`() = runTest {
        collectSavedItems()

        viewModel.onIntent(VirtualAccountSavedListIntent.QueryChanged("Pajak"))
        advanceTimeBy(debounceMillis - 1)

        assertEquals("Pajak", viewModel.state.value.query)
        assertEquals("", viewModel.state.value.keyword)
        verify(exactly = 0) { getVirtualAccountSavedListUseCase("Pajak") }

        advanceTimeBy(2)

        assertEquals("Pajak", viewModel.state.value.keyword)
        verify(exactly = 1) { getVirtualAccountSavedListUseCase("Pajak") }
    }

    @Test
    fun `when typing quickly then only the last trimmed query is searched`() = runTest {
        collectSavedItems()

        viewModel.onIntent(VirtualAccountSavedListIntent.QueryChanged("Paj"))
        advanceTimeBy(debounceMillis / 2)
        viewModel.onIntent(VirtualAccountSavedListIntent.QueryChanged("Pajak"))
        advanceTimeBy(debounceMillis / 2)
        viewModel.onIntent(VirtualAccountSavedListIntent.QueryChanged("Pajak Rumah "))
        advanceTimeBy(debounceMillis + 1)

        assertEquals("Pajak Rumah", viewModel.state.value.keyword)
        verify(exactly = 0) { getVirtualAccountSavedListUseCase("Paj") }
        verify(exactly = 0) { getVirtualAccountSavedListUseCase("Pajak") }
        verify(exactly = 1) { getVirtualAccountSavedListUseCase("Pajak Rumah") }
    }

    @Test
    fun `when submitting search then keyword applies without waiting`() = runTest {
        collectSavedItems()

        viewModel.onIntent(VirtualAccountSavedListIntent.QueryChanged("90532"))
        viewModel.onIntent(VirtualAccountSavedListIntent.SubmitSearch)
        runCurrent()

        assertEquals("90532", viewModel.state.value.keyword)
        verify(exactly = 1) { getVirtualAccountSavedListUseCase("90532") }
    }

    @Test
    fun `when clearing query then resets keyword at once and drops pending search`() = runTest {
        collectSavedItems()
        viewModel.onIntent(VirtualAccountSavedListIntent.QueryChanged("Pajak"))

        viewModel.onIntent(VirtualAccountSavedListIntent.ClearQuery)
        advanceTimeBy(debounceMillis + 1)

        assertEquals("", viewModel.state.value.query)
        assertEquals("", viewModel.state.value.keyword)
        verify(exactly = 0) { getVirtualAccountSavedListUseCase("Pajak") }
    }

    @Test
    fun `when ClickEdit dispatched then opens sheet with current alias and save disabled`() {
        val item = savedItem()

        viewModel.onIntent(VirtualAccountSavedListIntent.ClickEdit(item))

        val state = viewModel.state.value
        assertEquals(item, state.editingItem)
        assertEquals(item.alias, state.editAliasInput)
        assertFalse(state.isEditSaveEnabled)
    }

    @Test
    fun `when UpdateEditAlias dispatched then enables save only for non-blank changed alias`() {
        val item = savedItem()
        viewModel.onIntent(VirtualAccountSavedListIntent.ClickEdit(item))

        viewModel.onIntent(VirtualAccountSavedListIntent.UpdateEditAlias("   "))
        assertFalse(viewModel.state.value.isEditSaveEnabled)

        viewModel.onIntent(VirtualAccountSavedListIntent.UpdateEditAlias("  ${item.alias}  "))
        assertFalse(viewModel.state.value.isEditSaveEnabled)

        viewModel.onIntent(VirtualAccountSavedListIntent.UpdateEditAlias("Pajak Kantor Belitung"))
        assertTrue(viewModel.state.value.isEditSaveEnabled)
    }

    @Test
    fun `when SaveEditAlias succeeds then calls use case, closes sheet, refreshes list, and shows snackbar`() = runTest {
        val item = savedItem()
        viewModel.onIntent(VirtualAccountSavedListIntent.ClickEdit(item))
        viewModel.onIntent(VirtualAccountSavedListIntent.UpdateEditAlias("  Pajak Kantor Belitung  "))

        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountSavedListIntent.SaveEditAlias)
            runCurrent()

            assertEquals(VirtualAccountSavedListEffect.RefreshSavedList, awaitItem())
            assertEquals(VirtualAccountSavedListEffect.ShowAliasUpdatedSnackbar, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) {
            editVirtualAccountSavedUseCase("SAV-883920", "Pajak Kantor Belitung")
        }
        assertNull(viewModel.state.value.editingItem)
        assertEquals("", viewModel.state.value.editAliasInput)
        assertFalse(viewModel.state.value.isSavingEdit)
    }

    @Test
    fun `when SaveEditAlias fails then stops loading and sets general error with retry`() = runTest {
        coEvery { editVirtualAccountSavedUseCase(any(), any()) } throws IllegalStateException("Server error")
        val item = savedItem()
        viewModel.onIntent(VirtualAccountSavedListIntent.ClickEdit(item))
        viewModel.onIntent(VirtualAccountSavedListIntent.UpdateEditAlias("Pajak Baru"))

        viewModel.onIntent(VirtualAccountSavedListIntent.SaveEditAlias)
        runCurrent()

        val state = viewModel.state.value
        assertFalse(state.isSavingEdit)
        assertEquals(item, state.editingItem)
        assertNotNull(state.generalError)
        assertEquals(VirtualAccountSavedListIntent.SaveEditAlias, state.generalError?.retry)

        viewModel.onIntent(VirtualAccountSavedListIntent.DismissGeneralError)
        assertNull(viewModel.state.value.generalError)
    }

    @Test
    fun `when DismissEditSheet dispatched while idle then closes sheet`() {
        viewModel.onIntent(VirtualAccountSavedListIntent.ClickEdit(savedItem()))

        viewModel.onIntent(VirtualAccountSavedListIntent.DismissEditSheet)

        assertNull(viewModel.state.value.editingItem)
        assertEquals("", viewModel.state.value.editAliasInput)
    }

    @Test
    fun `when ClickDelete dispatched then opens delete confirmation sheet`() {
        val item = savedItem()

        viewModel.onIntent(VirtualAccountSavedListIntent.ClickDelete(item))

        assertEquals(item, viewModel.state.value.deletingItem)
        assertFalse(viewModel.state.value.isDeletingSaved)
    }

    @Test
    fun `when ConfirmDeleteSaved succeeds then calls use case, closes sheet, refreshes list, and shows snackbar`() = runTest {
        val item = savedItem()
        viewModel.onIntent(VirtualAccountSavedListIntent.ClickDelete(item))

        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountSavedListIntent.ConfirmDeleteSaved)
            runCurrent()

            assertEquals(VirtualAccountSavedListEffect.RefreshSavedList, awaitItem())
            assertEquals(VirtualAccountSavedListEffect.ShowSavedDeletedSnackbar, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { deleteVirtualAccountSavedUseCase("SAV-883920") }
        assertNull(viewModel.state.value.deletingItem)
        assertFalse(viewModel.state.value.isDeletingSaved)
    }

    @Test
    fun `when ConfirmDeleteSaved fails then stops loading and sets general error with retry`() = runTest {
        coEvery { deleteVirtualAccountSavedUseCase(any()) } throws IllegalStateException("Server error")
        val item = savedItem()
        viewModel.onIntent(VirtualAccountSavedListIntent.ClickDelete(item))

        viewModel.onIntent(VirtualAccountSavedListIntent.ConfirmDeleteSaved)
        runCurrent()

        val state = viewModel.state.value
        assertFalse(state.isDeletingSaved)
        assertEquals(item, state.deletingItem)
        assertNotNull(state.generalError)
        assertEquals(VirtualAccountSavedListIntent.ConfirmDeleteSaved, state.generalError?.retry)
    }

    @Test
    fun `when DismissDeleteSheet dispatched while idle then closes delete sheet`() {
        viewModel.onIntent(VirtualAccountSavedListIntent.ClickDelete(savedItem()))

        viewModel.onIntent(VirtualAccountSavedListIntent.DismissDeleteSheet)

        assertNull(viewModel.state.value.deletingItem)
    }

    @Test
    fun `when navigation and item actions dispatched then emits expected effects`() = runTest {
        val item = savedItem()

        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountSavedListIntent.ClickBack)
            assertEquals(VirtualAccountSavedListEffect.NavigateBack, awaitItem())

            viewModel.onIntent(VirtualAccountSavedListIntent.ClickNewPayment)
            assertEquals(VirtualAccountSavedListEffect.NavigateToNewPayment, awaitItem())

            viewModel.onIntent(VirtualAccountSavedListIntent.ClickItem(item))
            assertEquals(VirtualAccountSavedListEffect.NavigateToPay(item), awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun savedItem() = VirtualAccountSavedItem(
        savedRecipientId = "SAV-883920",
        alias = "Pajak Rumah Belitung",
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = "Pajak Daerah Belitung",
        categoryId = "CAT_PAJAK_DAERAH",
        categoryName = "Pajak Daerah",
        vaNumber = "905328000123456",
        prefixCode = "90532",
        subscriberNumber = "8000123456",
        customerName = "BUDI SANTOSO",
        billerReference = "BILL-BLT-202612-8821",
        format = VirtualAccountFormat(
            prefixCode = "90532",
            fullNumberLengths = listOf(15),
            subscriberNumberMinLength = 10,
            subscriberNumberMaxLength = 10,
            stripPrefixOnceOnly = true,
            inputHint = "Masukkan 10 digit nomor pelanggan",
        ),
    )
}
