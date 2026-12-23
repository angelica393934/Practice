package com.bsb.newmobile.transaction.presentation.virtualaccount.list

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.util.constants.VirtualAccountErrorCode

data class VirtualAccountListState(
    val isInitialized: Boolean = false,
    val categoryId: String? = null,
    val categoryName: String? = null,
    /** What the user typed, shown in the field right away. */
    val query: String = "",
    /** Debounced, trimmed copy of [query] the list is searched with. */
    val keyword: String = "",
) {
    /** Opened from a category tile; otherwise it searches every category and groups the results. */
    val isCategoryMode: Boolean
        get() = categoryId != null

    // Searching every category with nothing typed shows a prompt instead of loading everything
    val isSearchPromptVisible: Boolean
        get() = !isCategoryMode && keyword.isBlank()

    val searchParams: VirtualAccountSearchParams?
        get() = if (!isInitialized || isSearchPromptVisible) {
            null
        } else {
            VirtualAccountSearchParams(categoryId = categoryId, keyword = keyword)
        }
}

data class VirtualAccountSearchParams(
    val categoryId: String?,
    val keyword: String,
)

sealed interface VirtualAccountListUiItem {
    data class Header(val categoryId: String, val title: String, val firstServiceCode: String) :
        VirtualAccountListUiItem

    data class Row(val service: VirtualAccountService) : VirtualAccountListUiItem

    val key: String
        get() = when (this) {
            is Header -> "header-$categoryId-$firstServiceCode"
            is Row -> "row-${service.serviceCode}"
        }
}

enum class VirtualAccountListError {
    INVALID_VA_NUMBER,
    GENERAL,
}

// The backend decides whether a pasted VA number is invalid
fun Throwable.toVirtualAccountListError(): VirtualAccountListError =
    if ((this as? ApiException)?.code == VirtualAccountErrorCode.INVALID_VA_NUMBER) {
        VirtualAccountListError.INVALID_VA_NUMBER
    } else {
        VirtualAccountListError.GENERAL
    }

sealed interface VirtualAccountListIntent {
    data class Initialize(val categoryId: String?, val categoryName: String?) : VirtualAccountListIntent
    data class QueryChanged(val query: String) : VirtualAccountListIntent
    data object ClearQuery : VirtualAccountListIntent
    data object SubmitSearch : VirtualAccountListIntent
    data class ClickService(val service: VirtualAccountService) : VirtualAccountListIntent
    data object ClickBack : VirtualAccountListIntent
}

sealed interface VirtualAccountListEvent {
    data class Initialized(val categoryId: String?, val categoryName: String?) : VirtualAccountListEvent
    data class QueryUpdated(val query: String) : VirtualAccountListEvent
    data class KeywordUpdated(val keyword: String) : VirtualAccountListEvent
}

sealed interface VirtualAccountListEffect {
    data object NavigateBack : VirtualAccountListEffect
    data class NavigateToService(
        val service: VirtualAccountService,
        val subscriberNumber: String = "",
        ) : VirtualAccountListEffect
}

fun VirtualAccountService.subscriberNumberFrom(keyword: String): String {
    val number = keyword.trim()
    val prefix = format.prefixCode
    if (prefix.isEmpty() || number.isEmpty() || !number.all { it.isDigit() }) return ""
    return if (number.startsWith(prefix)) number.removePrefix(prefix) else ""
}