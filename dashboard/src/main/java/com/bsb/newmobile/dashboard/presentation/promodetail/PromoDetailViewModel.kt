package com.bsb.newmobile.dashboard.presentation.promodetail

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.dashboard.domain.usecase.GetPromoDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PromoDetailViewModel @Inject constructor(
    private val getPromoDetailUseCase: GetPromoDetailUseCase,
) : BaseMviViewModel<PromoDetailIntent, PromoDetailEvent, PromoDetailState, PromoDetailEffect>(
    PromoDetailState()
) {

    override fun onIntent(intent: PromoDetailIntent) {
        when (intent) {
            is PromoDetailIntent.LoadPromoDetail -> loadPromoDetail(intent.id)
            PromoDetailIntent.Close -> sendEffect(PromoDetailEffect.NavigateBack)
        }
    }

    private fun loadPromoDetail(id: String) {
        sendEvent(PromoDetailEvent.Loading)
        viewModelScope.launch {
            runCatching {
                getPromoDetailUseCase(id)
            }.onSuccess { promo ->
                sendEvent(PromoDetailEvent.Loaded(promo))
            }.onFailure { throwable ->
                sendEvent(PromoDetailEvent.Failed(throwable))
            }
        }
    }

    override fun reduce(currentState: PromoDetailState, event: PromoDetailEvent): PromoDetailState =
        when (event) {
            PromoDetailEvent.Loading -> currentState.copy(promoState = ScreenState.loading())
            is PromoDetailEvent.Loaded -> currentState.copy(
                promoState = ScreenState.success(Unit),
                promo = event.promo,
            )
            is PromoDetailEvent.Failed -> currentState.copy(
                promoState = ScreenState.error(
                    event.throwable,
                    event.throwable.message.orEmpty()
                ),
            )
        }
}
