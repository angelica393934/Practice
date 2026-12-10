package com.bsb.newmobile.transaction.presentation.virtualaccount.category

import app.cash.turbine.test
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountCategoriesUseCase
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
class VirtualAccountCategoryViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getCategoriesUseCase: GetVirtualAccountCategoriesUseCase = mockk()

    private val categories = listOf(
        VirtualAccountCategory(id = "CAT_PENDIDIKAN", name = "Pendidikan", iconUrl = "", displayOrder = 1),
        VirtualAccountCategory(id = "CAT_PDAM", name = "PDAM", iconUrl = "", displayOrder = 2),
    )

    private fun createViewModel() = VirtualAccountCategoryViewModel(getCategoriesUseCase)

    @Test
    fun `when initialized and load succeeds then shows categories`() = runTest {
        coEvery { getCategoriesUseCase() } returns categories

        val viewModel = createViewModel()

        val state = viewModel.state.value
        assertEquals(categories, state.categories)
        assertFalse(state.isLoading)
        assertFalse(state.isError)
        assertFalse(state.isFailedState)
    }

    @Test
    fun `when load fails then shows failed state`() = runTest {
        coEvery { getCategoriesUseCase() } throws IllegalStateException("boom")

        val viewModel = createViewModel()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.isError)
        assertTrue(state.isFailedState)
    }

    @Test
    fun `when load returns empty list then shows failed state`() = runTest {
        coEvery { getCategoriesUseCase() } returns emptyList()

        val viewModel = createViewModel()

        assertTrue(viewModel.state.value.isFailedState)
    }

    @Test
    fun `when retry after failure then loads categories again`() = runTest {
        coEvery { getCategoriesUseCase() } throws IllegalStateException("boom") andThen categories
        val viewModel = createViewModel()

        viewModel.onIntent(VirtualAccountCategoryIntent.LoadCategories)

        val state = viewModel.state.value
        assertEquals(categories, state.categories)
        assertFalse(state.isError)
        coVerify(exactly = 2) { getCategoriesUseCase() }
    }

    @Test
    fun `when category clicked then emits NavigateToCategory effect`() = runTest {
        coEvery { getCategoriesUseCase() } returns categories
        val viewModel = createViewModel()

        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountCategoryIntent.ClickCategory(categories.first()))

            val effect = awaitItem() as VirtualAccountCategoryEffect.NavigateToCategory
            assertEquals(categories.first(), effect.category)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when header actions clicked then emits matching navigation effects`() = runTest {
        coEvery { getCategoriesUseCase() } returns categories
        val viewModel = createViewModel()

        viewModel.effect.test {
            viewModel.onIntent(VirtualAccountCategoryIntent.ClickRecentTransactions)
            assertEquals(VirtualAccountCategoryEffect.NavigateToRecentTransactions, awaitItem())

            viewModel.onIntent(VirtualAccountCategoryIntent.ClickSavedList)
            assertEquals(VirtualAccountCategoryEffect.NavigateToSavedList, awaitItem())

            viewModel.onIntent(VirtualAccountCategoryIntent.ClickSearch)
            assertEquals(VirtualAccountCategoryEffect.NavigateToSearch, awaitItem())

            viewModel.onIntent(VirtualAccountCategoryIntent.ClickBack)
            assertEquals(VirtualAccountCategoryEffect.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
