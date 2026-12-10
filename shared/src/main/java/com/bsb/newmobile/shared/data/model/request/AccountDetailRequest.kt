package com.bsb.newmobile.shared.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class AccountDetailRequest(
    val accountNumber: String
)
