package com.bsb.newmobile.dashboard.presentation.promodetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PromoDetailRoute(
    promoId: String,
    onBack: () -> Unit,
    viewModel: PromoDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)

    LaunchedEffect(promoId) {
        viewModel.onIntent(PromoDetailIntent.LoadPromoDetail(promoId))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PromoDetailEffect.NavigateBack -> currentOnBack()
            }
        }
    }

    PromoDetailScreen(
        promo = state.promo,
        onCloseClick = { viewModel.onIntent(PromoDetailIntent.Close) },
    )
}
