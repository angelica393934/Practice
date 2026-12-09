package com.bsb.newmobile.core.pagination.model

data class PagingResult<T>(
    val items: List<T>,
    val nextCursor: String? = null,
    val prevCursor: String? = null
)
