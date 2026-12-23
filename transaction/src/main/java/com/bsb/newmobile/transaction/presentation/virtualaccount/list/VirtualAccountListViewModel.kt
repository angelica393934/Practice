package com.bsb.newmobile.transaction.presentation.virtualaccount.list

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class VirtualAccountListViewModel @Inject constructor(
    private val getVirtualAccountsUseCase: GetVirtualAccountsUseCase,
) : BaseMviViewModel<
    VirtualAccountListIntent,
    VirtualAccountListEvent,
    VirtualAccountListState,
    VirtualAccountListEffect,
    >(VirtualAccountListState()) {

    private var debounceJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val virtualAccounts: Flow<PagingData<VirtualAccountListUiItem>> = state
        .map { it.searchParams to it.isCategoryMode }
        .distinctUntilChanged()
        .flatMapLatest { (params, isCategoryMode) ->
            if (params == null) {
                flowOf(PagingData.empty())
            } else {
                getVirtualAccountsUseCase(params.categoryId, params.keyword).map { pagingData ->
                    val rows = pagingData.map<_, VirtualAccountListUiItem> { VirtualAccountListUiItem.Row(it) }
                    if (isCategoryMode) rows else rows.withCategoryHeaders()
                }
            }
        }
        .cachedIn(viewModelScope)

    override fun onIntent(intent: VirtualAccountListIntent) {
        when (intent) {
            is VirtualAccountListIntent.Initialize -> {
                if (!state.value.isInitialized) {
                    sendEvent(VirtualAccountListEvent.Initialized(intent.categoryId, intent.categoryName))
                }
            }

            is VirtualAccountListIntent.QueryChanged -> updateQuery(intent.query)
            VirtualAccountListIntent.ClearQuery -> updateQuery("")
            VirtualAccountListIntent.SubmitSearch -> applyKeyword(state.value.query)
            is VirtualAccountListIntent.ClickService ->
                sendEffect(VirtualAccountListEffect.NavigateToService(
                    service = intent.service,
                    subscriberNumber = intent.service.subscriberNumberFrom(state.value.keyword),
                    )
                )
            VirtualAccountListIntent.ClickBack -> sendEffect(VirtualAccountListEffect.NavigateBack)
        }
    }

    override fun reduce(
        currentState: VirtualAccountListState,
        event: VirtualAccountListEvent,
    ): VirtualAccountListState = when (event) {
        is VirtualAccountListEvent.Initialized -> currentState.copy(
            isInitialized = true,
            categoryId = event.categoryId,
            categoryName = event.categoryName,
        )

        is VirtualAccountListEvent.QueryUpdated -> currentState.copy(query = event.query)
        is VirtualAccountListEvent.KeywordUpdated -> currentState.copy(keyword = event.keyword)
    }

    /** Shows the input at once and searches [SEARCH_DEBOUNCE] after the last keystroke; clearing applies at once. */
    private fun updateQuery(query: String) {
        sendEvent(VirtualAccountListEvent.QueryUpdated(query))
        if (query.isBlank()) {
            applyKeyword(query)
            return
        }
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE)
            sendEvent(VirtualAccountListEvent.KeywordUpdated(query.trim()))
        }
    }

    private fun applyKeyword(query: String) {
        debounceJob?.cancel()
        sendEvent(VirtualAccountListEvent.KeywordUpdated(query.trim()))
    }

    // Adds a category header wherever the category changes, the API returns results grouped by category
    private fun PagingData<VirtualAccountListUiItem>.withCategoryHeaders() =
        insertSeparators { before, after ->
            val next = (after as? VirtualAccountListUiItem.Row)?.service ?: return@insertSeparators null
            val previous = (before as? VirtualAccountListUiItem.Row)?.service
            if (previous?.categoryId == next.categoryId) {
                null
            } else {
                VirtualAccountListUiItem.Header(
                    categoryId = next.categoryId,
                    title = next.categoryName,
                    firstServiceCode = next.serviceCode,
                )
            }
        }

    companion object {
        val SEARCH_DEBOUNCE = 500L.milliseconds
    }
}
