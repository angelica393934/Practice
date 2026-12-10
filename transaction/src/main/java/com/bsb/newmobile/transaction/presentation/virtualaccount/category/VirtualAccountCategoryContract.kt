package com.bsb.newmobile.transaction.presentation.virtualaccount.category

import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory

data class VirtualAccountCategoryState(
    val categories: List<VirtualAccountCategory> = emptyList(),
    val isLoading: Boolean = true,
    val isError: Boolean = false,
) {
    // An empty list has no design of its own, so it shows the failed state with a retry
    val isFailedState: Boolean
        get() = !isLoading && (isError || categories.isEmpty())
}

sealed interface VirtualAccountCategoryIntent {
    data object LoadCategories : VirtualAccountCategoryIntent
    data object ClickBack : VirtualAccountCategoryIntent
    data object ClickRecentTransactions : VirtualAccountCategoryIntent
    data object ClickSavedList : VirtualAccountCategoryIntent
    data object ClickSearch : VirtualAccountCategoryIntent
    data class ClickCategory(val category: VirtualAccountCategory) : VirtualAccountCategoryIntent
}

sealed interface VirtualAccountCategoryEvent {
    data object Loading : VirtualAccountCategoryEvent
    data class CategoriesLoaded(val categories: List<VirtualAccountCategory>) : VirtualAccountCategoryEvent
    data object LoadFailed : VirtualAccountCategoryEvent
}

sealed interface VirtualAccountCategoryEffect {
    data object NavigateBack : VirtualAccountCategoryEffect
    data object NavigateToRecentTransactions : VirtualAccountCategoryEffect
    data object NavigateToSavedList : VirtualAccountCategoryEffect
    data object NavigateToSearch : VirtualAccountCategoryEffect
    data class NavigateToCategory(val category: VirtualAccountCategory) : VirtualAccountCategoryEffect
}
