package com.bsb.newmobile.transaction.presentation.virtualaccount.category

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VirtualAccountCategoryViewModel @Inject constructor(
    private val getVirtualAccountCategoriesUseCase: GetVirtualAccountCategoriesUseCase,
) : BaseMviViewModel<
    VirtualAccountCategoryIntent,
    VirtualAccountCategoryEvent,
    VirtualAccountCategoryState,
    VirtualAccountCategoryEffect,
    >(VirtualAccountCategoryState()) {

    private var loadJob: Job? = null

    init {
        onIntent(VirtualAccountCategoryIntent.LoadCategories)
    }

    override fun onIntent(intent: VirtualAccountCategoryIntent) {
        when (intent) {
            VirtualAccountCategoryIntent.LoadCategories -> loadCategories()
            VirtualAccountCategoryIntent.ClickBack ->
                sendEffect(VirtualAccountCategoryEffect.NavigateBack)

            VirtualAccountCategoryIntent.ClickRecentTransactions ->
                sendEffect(VirtualAccountCategoryEffect.NavigateToRecentTransactions)

            VirtualAccountCategoryIntent.ClickSavedList ->
                sendEffect(VirtualAccountCategoryEffect.NavigateToSavedList)

            VirtualAccountCategoryIntent.ClickSearch ->
                sendEffect(VirtualAccountCategoryEffect.NavigateToSearch)

            is VirtualAccountCategoryIntent.ClickCategory ->
                sendEffect(VirtualAccountCategoryEffect.NavigateToCategory(intent.category))
        }
    }

    override fun reduce(
        currentState: VirtualAccountCategoryState,
        event: VirtualAccountCategoryEvent,
    ): VirtualAccountCategoryState = when (event) {
        VirtualAccountCategoryEvent.Loading ->
            currentState.copy(isLoading = true, isError = false)

        is VirtualAccountCategoryEvent.CategoriesLoaded ->
            currentState.copy(isLoading = false, isError = false, categories = event.categories)

        VirtualAccountCategoryEvent.LoadFailed ->
            currentState.copy(isLoading = false, isError = true, categories = emptyList())
    }

    private fun loadCategories() {
        // A retry tapped while a load is running would only race the first one
        if (loadJob?.isActive == true) return
        sendEvent(VirtualAccountCategoryEvent.Loading)
        loadJob = viewModelScope.launch {
            startMviSuspend(
                onError = { sendEvent(VirtualAccountCategoryEvent.LoadFailed) },
            ) {
                val categories = getVirtualAccountCategoriesUseCase()
                sendEvent(VirtualAccountCategoryEvent.CategoriesLoaded(categories))
            }
        }
    }
}
