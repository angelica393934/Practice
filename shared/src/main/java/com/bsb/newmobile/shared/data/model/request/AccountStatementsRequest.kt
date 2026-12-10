package com.bsb.newmobile.shared.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class AccountStatementsRequest(
    val accountNumber: String,
    val period: String
)
