package com.bsb.newmobile.transfer.presentation.recipient.bank

import app.cash.turbine.test
import com.bsb.newmobile.transfer.MainCoroutineRule
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.usecase.GetBanksUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChooseBankViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getBanksUseCase: GetBanksUseCase = mockk()
    private lateinit var viewModel: ChooseBankViewModel

    private val mockBanks = listOf(
        Bank("BSB", "Bank Sumselbabel"),
        Bank("MANDIRI", "Bank Mandiri"),
    )

    @Before
    fun setUp() {
        coEvery { getBanksUseCase() } returns mockBanks
    }

    private fun createViewModel() {
        viewModel = ChooseBankViewModel(getBanksUseCase)
    }

    @Test
    fun `when initialized then loads banks and shows same and other banks`() = runTest {
        createViewModel()

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(mockBanks, state.banks)
            assertEquals(1, state.sameBanks.size)
            assertEquals("BSB", state.sameBanks.first().bankCode)
            assertEquals(1, state.otherBanks.size)
            assertEquals("MANDIRI", state.otherBanks.first().bankCode)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when search query updated with other bank then shows filtered other bank`() = runTest {
        createViewModel()

        viewModel.onIntent(ChooseBankIntent.UpdateSearchQuery("Mandiri"))

        viewModel.state.test {
            val state = awaitItem()
            assertEquals("Mandiri", state.searchQuery)
            assertTrue(state.sameBanks.isEmpty())
            assertEquals(1, state.otherBanks.size)
            assertEquals("MANDIRI", state.otherBanks.first().bankCode)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when bank selected then emits BankSelected effect`() = runTest {
        createViewModel()
        val bank = mockBanks.first()

        viewModel.effect.test {
            viewModel.onIntent(ChooseBankIntent.SelectBank(bank))

            val effect = awaitItem() as ChooseBankEffect.BankSelected
            assertEquals(bank, effect.bank)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when click back then emits NavigateBack effect`() = runTest {
        createViewModel()

        viewModel.effect.test {
            viewModel.onIntent(ChooseBankIntent.ClickBack)

            val effect = awaitItem()
            assertTrue(effect is ChooseBankEffect.NavigateBack)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

