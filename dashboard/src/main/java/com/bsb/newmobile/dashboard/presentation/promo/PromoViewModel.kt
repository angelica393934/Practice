package com.bsb.newmobile.dashboard.presentation.promo

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.dashboard.domain.usecase.GetPromosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PromoViewModel @Inject constructor(
    private val getPromosUseCase: GetPromosUseCase,
) : BaseMviViewModel<PromoIntent, PromoEvent, PromoState, PromoEffect>(PromoState()) {

    init {
        onIntent(PromoIntent.LoadPromos)
    }

    override fun onIntent(intent: PromoIntent) {
        when (intent) {
            PromoIntent.LoadPromos -> loadPromos()
            is PromoIntent.ClickPromo -> {
                sendEffect(PromoEffect.NavigateToPromoDetail(intent.promo.id))
            }
            PromoIntent.Back -> sendEffect(PromoEffect.NavigateBack)
        }
    }

    private fun loadPromos() {
        sendEvent(PromoEvent.Loading)
        viewModelScope.launch {
            runCatching {
                getPromosUseCase()
            }.onSuccess { promos ->
                sendEvent(PromoEvent.Loaded(promos))
            }.onFailure { throwable ->
                sendEvent(PromoEvent.Failed(throwable))
            }
        }
    }

    override fun reduce(currentState: PromoState, event: PromoEvent): PromoState =
        when (event) {
            PromoEvent.Loading -> currentState.copy(promosState = ScreenState.loading())
            is PromoEvent.Loaded -> currentState.copy(
                promosState = ScreenState.success(Unit),
                promos = event.promos,
            )
            is PromoEvent.Failed -> currentState.copy(
                promosState = ScreenState.error(
                    event.throwable,
                    event.throwable.message.orEmpty()
                ),
            )
        }
}
