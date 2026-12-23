package com.bsb.newmobile.transaction.domain.model

data class VirtualAccountSavedItem(
    val savedRecipientId: String,
    val alias: String,
    val serviceCode: String,
    val serviceName: String,
    val categoryId: String,
    val categoryName: String,
    val vaNumber: String,
    val prefixCode: String,
    val subscriberNumber: String,
    val customerName: String,
    val billerReference: String,
    val format: VirtualAccountFormat,
    val logoUrl: String = "",
    /** Icon of the parent category, shown when [logoUrl] is empty or fails to load. */
    val categoryIconUrl: String = "",
)
