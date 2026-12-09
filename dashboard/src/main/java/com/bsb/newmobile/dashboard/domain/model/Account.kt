package com.bsb.newmobile.dashboard.domain.model

data class Account(
    val accountNumber: String,
    val ownerName: String,
    val accountType: String,
    val productName: String,
    val currency: String,
    val balance: String,
    val isPrimary: Boolean
)
