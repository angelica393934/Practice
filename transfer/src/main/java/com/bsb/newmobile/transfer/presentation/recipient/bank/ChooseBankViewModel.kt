package com.bsb.newmobile.transfer.presentation.recipient.bank

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.transfer.domain.usecase.GetBanksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChooseBankViewModel @Inject constructor(
    private val getBanksUseCase: GetBanksUseCase,
) : BaseMviViewModel<ChooseBankIntent, ChooseBankEvent, ChooseBankState, ChooseBankEffect>(ChooseBankState()) {

    init {
        onIntent(ChooseBankIntent.LoadBanks)
    }

    override fun onIntent(intent: ChooseBankIntent) {
        when (intent) {
            ChooseBankIntent.LoadBanks -> loadBanks()
            is ChooseBankIntent.UpdateSearchQuery -> sendEvent(ChooseBankEvent.SearchQueryUpdated(intent.query))
            is ChooseBankIntent.SelectBank -> {
                sendEvent(ChooseBankEvent.BankSelected(intent.bank))
                sendEffect(ChooseBankEffect.BankSelected(intent.bank))
            }
            ChooseBankIntent.ClickBack -> sendEffect(ChooseBankEffect.NavigateBack)
            ChooseBankIntent.DismissGeneralError -> sendEvent(
                ChooseBankEvent.GeneralErrorChanged(
                    null
                )
            )
        }
    }

    override fun reduce(currentState: ChooseBankState, event: ChooseBankEvent): ChooseBankState =
        when (event) {
            ChooseBankEvent.Loading -> currentState.copy(isLoading = true)
            is ChooseBankEvent.BanksLoaded -> currentState.copy(isLoading = false, banks = event.banks)
            is ChooseBankEvent.SearchQueryUpdated -> currentState.copy(searchQuery = event.query)
            is ChooseBankEvent.BankSelected -> currentState.copy(selectedBank = event.bank)
            is ChooseBankEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
        }

    private fun loadBanks() {
        sendEvent(ChooseBankEvent.Loading)
        viewModelScope.launch {
            startMviSuspend(
                onError = { e ->
                    sendEvent(ChooseBankEvent.BanksLoaded(emptyList()))
                    e.toGeneralError(retry = ChooseBankIntent.LoadBanks)?.let {
                        sendEvent(ChooseBankEvent.GeneralErrorChanged(it))
                    }
                },
            ) {
                val banks = getBanksUseCase()
                sendEvent(ChooseBankEvent.BanksLoaded(banks))
            }
        }
    }
}

