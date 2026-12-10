package com.bsb.newmobile.transaction.presentation.virtualaccount.list

import androidx.paging.PagingData
import app.cash.turbine.test
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountsUseCase
import com.bsb.newmobile.transaction.util.constants.VirtualAccountErrorCode
import io.mockk.every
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VirtualAccountListViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getVirtualAccountsUseCase: GetVirtualAccountsUseCase = mockk()
    private lateinit var viewModel: VirtualAccountListViewModel

    private val debounceMillis = VirtualAccountListViewModel.SEARCH_DEBOUNCE.inWholeMilliseconds

    @Before
    fun setUp() {
        every { getVirtualAccountsUseCase(any(), any()) } returns flowOf(PagingData.from(listOf(service())))
        viewModel = VirtualAccountListViewModel(getVirtualAccountsUseCase)
    }

    private fun TestScope.collectList() {
        backgroundScope.launch { viewModel.virtualAccounts.collect {} }
        runCurrent()
    }

    @Test
    fun `when initialized with a category then it loads that category with an empty keyword`() = runTest {
        collectList()

        viewModel.onIntent(VirtualAccountListIntent.Initialize("CAT_PAJAK_DAERAH", "Pajak Daerah"))
        runCurrent()

        val state = viewModel.state.value
        assertTrue(state.isCategoryMode)
        assertEquals("Pajak Daerah", state.categoryName)
        assertFalse(state.isSearchPromptVisible)
        verify(exactly = 1) { getVirtualAccountsUseCase("CAT_PAJAK_DAERAH", "") }
    }

    @Test
    fun `when initialized without a category then it shows the prompt and loads nothing`() = runTest {
        collectList()

        viewModel.onIntent(VirtualAccountListIntent.Initialize(null, null))
        runCurrent()

        assertTrue(viewModel.state.value.isSearchPromptVisible)
        assertNull(viewModel.state.value.searchParams)
        verify(exactly = 0) { getVirtualAccountsUseCase(any(), any()) }
    }

    @Test
    fun `when typing then the query updates at once and the keyword only after the debounce`() = runTest {
        collectList()
        viewModel.onIntent(VirtualAccountListIntent.Initialize(null, null))

        viewModel.onIntent(VirtualAccountListIntent.QueryChanged("Palembang"))
        advanceTimeBy(debounceMillis - 1)

        assertEquals("Palembang", viewModel.state.value.query)
        assertEquals("", viewModel.state.value.keyword)
        verify(exactly = 0) { getVirtualAccountsUseCase(any(), any()) }

        advanceTimeBy(2)

        assertEquals("Palembang", viewModel.state.value.keyword)
        verify(exactly = 1) { getVirtualAccountsUseCase(null, "Palembang") }
    }

    @Test
    fun `when typing quickly then only the last query is searched`() = runTest {
        collectList()
        viewModel.onIntent(VirtualAccountListIntent.Initialize(null, null))

        viewModel.onIntent(VirtualAccountListIntent.QueryChanged("Pal"))
        advanceTimeBy(debounceMillis / 2)
        viewModel.onIntent(VirtualAccountListIntent.QueryChanged("Palem"))
        advanceTimeBy(debounceMillis / 2)
        viewModel.onIntent(VirtualAccountListIntent.QueryChanged("Palembang "))
        advanceTimeBy(debounceMillis + 1)

        assertEquals("Palembang", viewModel.state.value.keyword)
        verify(exactly = 0) { getVirtualAccountsUseCase(null, "Pal") }
        verify(exactly = 0) { getVirtualAccountsUseCase(null, "Palem") }
        verify(exactly = 1) { getVirtualAccountsUseCase(null, "Palembang") }
    }

    @Test
    fun `when submitting search then the keyword applies without waiting`() = runTest {
        collectList()
        viewModel.onIntent(VirtualAccountListIntent.Initialize("CAT_PAJAK_DAERAH", "Pajak Daerah"))

        viewModel.onIntent(VirtualAccountListIntent.QueryChanged("90532"))
        viewModel.onIntent(VirtualAccountListIntent.SubmitSearch)
        runCurrent()

        assertEquals("90532", viewModel.state.value.keyword)
        verify(exactly = 1) { getVirtualAccountsUseCase("CAT_PAJAK_DAERAH", "90532") }
    }

    @Test
    fun `when clearing the query then the keyword resets at once and a pending search is dropped`() = runTest {
        collectList()
        viewModel.onIntent(VirtualAccountListIntent.Initialize(null, null))
        viewModel.onIntent(VirtualAccountListIntent.QueryChanged("Palembang"))

        viewModel.onIntent(VirtualAccountListIntent.ClearQuery)
        advanceTimeBy(debounceMillis + 1)

        val state = viewModel.state.value
        assertEquals("", state.query)
        assertEquals("", state.keyword)
        assertTrue(state.isSearchPromptVisible)
        verify(exactly = 0) { getVirtualAccountsUseCase(any(), any()) }
    }

    @Test
    fun `when initialized twice then the first arguments are kept`() = runTest {
        viewModel.onIntent(VirtualAccountListIntent.Initialize("CAT_PDAM", "PDAM"))
        viewModel.onIntent(VirtualAccountListIntent.Initialize(null, null))

        assertEquals("CAT_PDAM", viewModel.state.value.categoryId)
    }

    @Test
    fun `when service clicked then emits NavigateToService effect`() = runTest {
        val service = service()

        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountListIntent.ClickService(service))

            assertEquals(VirtualAccountListEffect.NavigateToService(service), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when back clicked then emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountListIntent.ClickBack)

            assertEquals(VirtualAccountListEffect.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `given invalid VA number code then error is INVALID_VA_NUMBER, anything else is GENERAL`() {
        val invalid = ApiException(httpStatusCode = 400, code = VirtualAccountErrorCode.INVALID_VA_NUMBER)
        val other = ApiException(httpStatusCode = 500, code = "E500")

        assertEquals(VirtualAccountListError.INVALID_VA_NUMBER, invalid.toVirtualAccountListError())
        assertEquals(VirtualAccountListError.GENERAL, other.toVirtualAccountListError())
        assertEquals(VirtualAccountListError.GENERAL, IllegalStateException().toVirtualAccountListError())
    }

    private fun service() = VirtualAccountService(
        serviceCode = "VA_PAJAK_BELITUNG",
        name = "Pajak Daerah Belitung",
        categoryId = "CAT_PAJAK_DAERAH",
        categoryName = "Pajak Daerah",
        logoUrl = "",
        format = VirtualAccountFormat(
            prefixCode = "90532",
            fullNumberLengths = listOf(15),
            subscriberNumberMinLength = 10,
            subscriberNumberMaxLength = 10,
            stripPrefixOnceOnly = true,
            inputHint = "",
        ),
        billingModeHint = "FIXED",
        minAmount = null,
        maxAmount = null,
    )
}
