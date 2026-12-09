package com.bsb.newmobile.dashboard.presentation.promodetail

import app.cash.turbine.test
import com.bsb.newmobile.dashboard.MainCoroutineRule
import com.bsb.newmobile.dashboard.domain.model.Promo
import com.bsb.newmobile.dashboard.domain.usecase.GetPromoDetailUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PromoDetailViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getPromoDetailUseCase: GetPromoDetailUseCase = mockk()

    @Test
    fun `when LoadPromoDetail intent sent then loads promo into state`() = runTest {
        val samplePromo = Promo(
            id = "2",
            title = "Waktunya Upgrade Lemarimu",
            date = "22 Mei 2026",
            description = "Deskripsi promo",
        )
        coEvery { getPromoDetailUseCase("2") } returns samplePromo

        val viewModel = PromoDetailViewModel(getPromoDetailUseCase)
        viewModel.onIntent(PromoDetailIntent.LoadPromoDetail("2"))

        assertNotNull(viewModel.state.value.promo)
        assertEquals(samplePromo, viewModel.state.value.promo)
    }

    @Test
    fun `when Close intent sent then emits NavigateBack effect`() = runTest {
        val viewModel = PromoDetailViewModel(getPromoDetailUseCase)

        viewModel.effect.test {
            viewModel.onIntent(PromoDetailIntent.Close)
            assertEquals(PromoDetailEffect.NavigateBack, awaitItem())
        }
    }
}
