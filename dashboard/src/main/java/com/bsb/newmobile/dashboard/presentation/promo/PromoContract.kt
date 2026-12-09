package com.bsb.newmobile.dashboard.presentation.promo

import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.dashboard.domain.model.Promo

sealed interface PromoIntent {
    data object LoadPromos : PromoIntent
    data class ClickPromo(val promo: Promo) : PromoIntent
    data object Back : PromoIntent
}

sealed interface PromoEvent {
    data object Loading : PromoEvent
    data class Loaded(val promos: List<Promo>) : PromoEvent
    data class Failed(val throwable: Throwable) : PromoEvent
}

data class PromoState(
    val promosState: ScreenState<Unit> = ScreenState.default(),
    val promos: List<Promo> = emptyList(),
)

sealed interface PromoEffect {
    data object NavigateBack : PromoEffect
    data class NavigateToPromoDetail(val promoId: String) : PromoEffect
    data class OpenPromoUrl(val url: String) : PromoEffect
    data object ShowComingSoon : PromoEffect
}
