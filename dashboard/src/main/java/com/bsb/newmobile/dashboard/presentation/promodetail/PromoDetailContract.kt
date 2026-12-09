package com.bsb.newmobile.dashboard.presentation.promodetail

import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.dashboard.domain.model.Promo

sealed interface PromoDetailIntent {
    data class LoadPromoDetail(val id: String) : PromoDetailIntent
    data object Close : PromoDetailIntent
}

sealed interface PromoDetailEvent {
    data object Loading : PromoDetailEvent
    data class Loaded(val promo: Promo?) : PromoDetailEvent
    data class Failed(val throwable: Throwable) : PromoDetailEvent
}

data class PromoDetailState(
    val promoState: ScreenState<Unit> = ScreenState.default(),
    val promo: Promo? = null,
)

sealed interface PromoDetailEffect {
    data object NavigateBack : PromoDetailEffect
}
