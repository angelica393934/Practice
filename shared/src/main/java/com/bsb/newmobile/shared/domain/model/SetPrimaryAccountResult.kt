package com.bsb.newmobile.shared.domain.model

data class SetPrimaryAccountResult(
    val accountNumber: String,
    val isPrimary: Boolean,
)

