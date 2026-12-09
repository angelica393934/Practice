package com.bsb.newmobile.transfer.domain.model

data class TempRecipient(
    val inquiryId: String = "",
    val name: String = "",
    val bankCode: String = "",
    val bankName: String = "",
    val accountNumber: String = "",
    val aliasName: String? = null,
)

