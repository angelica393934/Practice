package com.bsb.newmobile.dashboard.presentation.promo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.coreui.molecule.bottomsheet.soon.ComingSoonBottomSheet

@Composable
fun PromoRoute(
    onBack: () -> Unit,
    onNavigateToPromoDetail: (String) -> Unit = {},
    viewModel: PromoViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showComingSoonSheet by remember { mutableStateOf(false) }
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnNavigateToPromoDetail by rememberUpdatedState(onNavigateToPromoDetail)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PromoEffect.NavigateBack -> currentOnBack()
                is PromoEffect.NavigateToPromoDetail -> currentOnNavigateToPromoDetail(effect.promoId)
                PromoEffect.ShowComingSoon -> showComingSoonSheet = true
                is PromoEffect.OpenPromoUrl -> Unit
            }
        }
    }

    if (showComingSoonSheet) {
        ComingSoonBottomSheet(
            onDismissRequest = { showComingSoonSheet = false }
        )
    }

    PromoScreen(
        promos = state.promos,
        onBackClick = { viewModel.onIntent(PromoIntent.Back) },
        onPromoClick = { promo -> viewModel.onIntent(PromoIntent.ClickPromo(promo)) },
    )
}
