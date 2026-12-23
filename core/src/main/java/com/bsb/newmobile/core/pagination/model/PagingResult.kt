package com.bsb.newmobile.core.pagination.model

data class PagingResult<T>(
    val items: List<T>,
    val nextCursor: String? = null,
    val prevCursor: String? = null,
    // Number of items that count towards the page limit, set it when items also holds extras such as suggestions
    val fetchedCount: Int = items.size,
)
