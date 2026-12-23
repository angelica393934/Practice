package com.bsb.newmobile.transaction.navigation

import com.bsb.newmobile.navigation.destination.LaunchableDestination
import kotlinx.serialization.Serializable


// A null categoryId opens the search across every category
@Serializable
data class VirtualAccountListDestination(
    val categoryId: String? = null,
    val categoryName: String? = null,
    val draftSubscriberNumber: String? = null,
    val additionalNote: String? = null,
) : LaunchableDestination

@Serializable
data object VirtualAccountRecentTransactionsDestination : LaunchableDestination



@Serializable
data class VirtualAccountInputDestination(
    val serviceCode: String,
    val serviceName: String,
    val logoUrl: String = "",
    val categoryIconUrl: String = "",
    val prefixCode: String = "",
    val subscriberNumberMinLength: Int? = null,
    val subscriberNumberMaxLength: Int? = null,
    val subscriberNumber: String = "",
    val savedRecipientId: String? = null,
) : LaunchableDestination
@Serializable
data class VirtualAccountPaymentDetailDestination(
    val inquiryId: String,
    val serviceCode: String,
    val serviceName: String,
    val logoUrl: String = "",
    val categoryIconUrl: String = "",
    val customerName: String = "",
    val fullVaNumber: String,
    val billingType: String = "",
    val billAmount: Long = 0L,
    val adminFee: Long = 0L,
    val minAmount: Long? = null,
    val maxAmount: Long? = null,
    val additionalNote: String? = null,
    val alias: String? = null,
    val additionalInfo: List<VirtualAccountInfoItem> = emptyList(),
) : LaunchableDestination
@Serializable
data class VirtualAccountInfoItem(val label: String, val value: String)

@Serializable
data object VirtualAccountSavedListDestination : LaunchableDestination
