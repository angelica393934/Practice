package com.bsb.newmobile.dashboard.presentation.common

import androidx.paging.PagingData
import androidx.paging.insertSeparators

/** Inserts a header before the first row and wherever the date group changes. */
internal fun <R : Any, T : R> PagingData<T>.insertDateHeaders(
    dateKey: (T) -> String,
    header: (item: T, isFirst: Boolean) -> R,
): PagingData<R> = insertSeparators { before: T?, after: T? ->
    if (after != null && (before == null || dateKey(before) != dateKey(after))) {
        header(after, before == null)
    } else {
        null
    }
}
