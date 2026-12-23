package com.bsb.newmobile.transaction.domain.model

data class VirtualAccountService(
    val serviceCode: String,
    val name: String,
    val categoryId: String,
    val categoryName: String,
    val logoUrl: String,
    val format: VirtualAccountFormat,
    val billingModeHint: String,
    val minAmount: Long?,
    val maxAmount: Long?,
    /** Icon of the parent category, shown when [logoUrl] is empty or fails to load. */
    val categoryIconUrl: String = "",
)

data class VirtualAccountFormat(
    val prefixCode: String,
    val fullNumberLengths: List<Int>,
    val subscriberNumberMinLength: Int?,
    val subscriberNumberMaxLength: Int?,
    val stripPrefixOnceOnly: Boolean,
    val inputHint: String,
)
