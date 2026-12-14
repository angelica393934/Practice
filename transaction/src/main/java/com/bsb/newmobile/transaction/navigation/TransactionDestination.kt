package com.bsb.newmobile.transaction.navigation

import com.bsb.newmobile.navigation.destination.LaunchableDestination
import kotlinx.serialization.Serializable


// A null categoryId opens the search across every category
@Serializable
data class VirtualAccountListDestination(
    val categoryId: String? = null,
    val categoryName: String? = null,
    val draftSubscriberNumber: String? = null,
) : LaunchableDestination

@Serializable
data object VirtualAccountRecentTransactionsDestination : LaunchableDestination

@Serializable
data class VirtualAccountInputDestination(
    val serviceCode: String,
    val serviceName: String,
    val logoUrl: String = "",
    val prefixCode: String = "",
    val subscriberNumberMinLength: Int? = null,
    val subscriberNumberMaxLength: Int? = null,
    val subscriberNumber: String = "",
) : LaunchableDestination