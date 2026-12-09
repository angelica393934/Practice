package com.bsb.newmobile.dashboard.presentation.promo

import app.cash.turbine.test
import com.bsb.newmobile.dashboard.MainCoroutineRule
import com.bsb.newmobile.dashboard.domain.model.Promo
import com.bsb.newmobile.dashboard.domain.usecase.GetPromosUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PromoViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getPromosUseCase: GetPromosUseCase = mockk()

    @Test
    fun `when initialized then loads promos from use case`() = runTest {
        val samplePromos = listOf(
            Promo(id = "1", title = "Promo Test", date = "22 Mei 2026")
        )
        coEvery { getPromosUseCase() } returns samplePromos

        val viewModel = PromoViewModel(getPromosUseCase)

        assertFalse(viewModel.state.value.promos.isEmpty())
        assertEquals(samplePromos, viewModel.state.value.promos)
    }

    @Test
    fun `when ClickPromo intent sent then emits NavigateToPromoDetail effect`() = runTest {
        coEvery { getPromosUseCase() } returns emptyList()
        val viewModel = PromoViewModel(getPromosUseCase)
        val promo = Promo(id = "1", title = "Promo Test", date = "22 Mei 2026")

        viewModel.effect.test {
            viewModel.onIntent(PromoIntent.ClickPromo(promo))
            assertEquals(PromoEffect.NavigateToPromoDetail("1"), awaitItem())
        }
    }
}
