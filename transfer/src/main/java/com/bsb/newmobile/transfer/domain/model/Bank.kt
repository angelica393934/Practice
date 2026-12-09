package com.bsb.newmobile.transfer.domain.model

data class Bank(
    val bankCode: String,
    val bankName: String,
    val logoUrl: String = "",
    val enabled: Boolean = true,
    val isSameBank: Boolean = false,
)

