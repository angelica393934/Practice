package com.bsb.newmobile.shared.domain.model

data class UserAccount(
    val accountNumber: String,
    val ownerName: String,
    val accountType: String,
    val productName: String,
    val currency: String = "IDR",
    val balance: Double = 0.0,
    val formattedBalance: String = "",
    val isPrimary: Boolean = false,
    val cardImageUrl: String? = null,
    val isTransferable: Boolean = true,
)
