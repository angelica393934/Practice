package com.bsb.newmobile.shared.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class GetAccountTransactionsRequest(
    val accountNumber: String,
    val startDate: String? = null,
    val endDate: String? = null,
    val type: String? = null,
    val q: String? = null,
    val limit: Int = 20,
    val skip: Int = 0
)
