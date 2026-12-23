package com.bsb.newmobile.transaction.domain.model

data class VirtualAccountInquiry(
    val inquiryId: String,
    val inquiryExpiresAt: String = "",
    val billStatus: String = "",
    val serviceCode: String = "",
    val serviceName: String = "",
    val categoryId: String = "",
    val categoryName: String = "",

    val fullVaNumber: String,
    val prefixCode: String = "",
    val subscriberNumber: String = "",
    val customerName: String = "",
    val billerReference: String = "",
    val billingType: String = "",
    val currency: String = "",
    val billAmount: Long = 0L,
    val adminFee: Long = 0L,
    val totalAmount: Long = 0L,
    val minAmount: Long? = null,
    val maxAmount: Long? = null,
    val billExpiresAt: String = "",
    val additionalNote: String? = null,
    val hasAmountChanged: Boolean = false,
    val previousBillAmount: Long? = null,
    val additionalInfo: List<VirtualAccountAdditionalInfo> = emptyList(),
    val savedRecipient: VirtualAccountSavedRecipientState = VirtualAccountSavedRecipientState(),
    val dailyLimit: VirtualAccountDailyLimit? = null,
)

data class VirtualAccountSavedRecipientState(
    val isAlreadySaved: Boolean = false,
    val savedRecipientId: String? = null,
    val savedAlias: String? = null,
    val currentSavedCount: Int = 0,
    val maxSavedLimit: Int = 0,
    val canSaveMore: Boolean = true,
)

data class VirtualAccountDailyLimit(
    val dailyLimit: Long = 0L,
    val usedToday: Long = 0L,
    val remainingDailyLimit: Long = 0L,
)