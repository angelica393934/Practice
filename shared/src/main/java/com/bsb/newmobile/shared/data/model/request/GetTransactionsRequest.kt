package com.bsb.newmobile.shared.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class GetTransactionsRequest(
    val startDate: String? = null,
    val endDate: String? = null,
    val category: String? = null,
    val direction: String? = null,
    val status: String? = null,
    val accountNumber: String? = null,
    val q: String? = null,
    val limit: Int = 20,
    val skip: Int = 0
)
