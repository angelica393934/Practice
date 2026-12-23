package com.bsb.newmobile.dashboard.presentation.common

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey

/**
 * Lays out paged items with each header sticking to the top until the next one pushes it away.
 * Same approach as the transaction history list.
 */
internal fun <T : Any> LazyListScope.stickyDateItems(
    items: LazyPagingItems<T>,
    isHeader: (T) -> Boolean,
    key: (T) -> Any,
    content: @Composable (T) -> Unit,
) {
    var index = 0
    while (index < items.itemCount) {
        val item = items.peek(index)
        when {
            item == null -> index++

            isHeader(item) -> {
                stickyHeader(key = key(item), contentType = "header") { content(item) }
                index++
            }

            else -> {
                val startIndex = index
                while (index < items.itemCount && items.peek(index)?.let(isHeader) == false) {
                    index++
                }
                items(
                    count = index - startIndex,
                    key = { offset -> items.itemKey(key)(startIndex + offset) },
                    contentType = { "row" },
                ) { offset ->
                    // get() rather than peek() so scrolling loads the next page
                    items[startIndex + offset]?.let { content(it) }
                }
            }
        }
    }
}
