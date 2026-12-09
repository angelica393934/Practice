package com.bsb.newmobile.transfer.domain.model

data class RecipientInquiry(
    val inquiryId: String,
    val name: String,
    val initials: String,
    val bankCode: String,
    val bankName: String,
    val accountNumber: String,
    val expiresIn: Int = 300,
    val isSaved: Boolean = false,
)

