package com.bsb.newmobile.dashboard.presentation.othermenus

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SEARCH_DEBOUNCE_MS = 300L

@HiltViewModel
class OtherMenusViewModel @Inject constructor() :
    BaseMviViewModel<OtherMenusIntent, OtherMenusEvent, OtherMenusState, OtherMenusEffect>(
        OtherMenusState()
    ) {

    private var searchJob: Job? = null

    override fun onIntent(intent: OtherMenusIntent) {
        when (intent) {
            is OtherMenusIntent.QueryChanged -> updateQuery(intent.query)
            OtherMenusIntent.ClearQuery -> updateQuery("")
            is OtherMenusIntent.ToggleSection -> sendEvent(OtherMenusEvent.SectionToggled(intent.section))
            is OtherMenusIntent.ClickMenuItem -> when (intent.item) {
                OtherMenuItem.TRANSFER -> sendEffect(OtherMenusEffect.NavigateToTransfer)
                OtherMenuItem.VIRTUAL_ACCOUNT -> sendEffect(OtherMenusEffect.NavigateToVirtualAccount)
                else -> sendEffect(OtherMenusEffect.ShowComingSoon)
            }
            OtherMenusIntent.Back -> sendEffect(OtherMenusEffect.NavigateBack)
        }
    }

    /** Updates the input immediately, filters after [SEARCH_DEBOUNCE_MS]; clearing applies at once. */
    private fun updateQuery(query: String) {
        sendEvent(OtherMenusEvent.QueryUpdated(query))
        searchJob?.cancel()
        if (query.isBlank()) {
            sendEvent(OtherMenusEvent.SearchQueryUpdated(""))
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            sendEvent(OtherMenusEvent.SearchQueryUpdated(query))
        }
    }

    override fun reduce(
        currentState: OtherMenusState,
        event: OtherMenusEvent,
    ): OtherMenusState = when (event) {
        is OtherMenusEvent.QueryUpdated -> currentState.queryChanged(event.query)
        is OtherMenusEvent.SearchQueryUpdated -> currentState.searchQueryChanged(event.query)
        is OtherMenusEvent.SectionToggled -> currentState.sectionToggled(event.section)
    }
}
