package com.bsb.newmobile.transaction.navigation

import com.bsb.newmobile.navigation.destination.LaunchableDestination
import kotlinx.serialization.Serializable


// A null categoryId opens the search across every category
@Serializable
data class VirtualAccountListDestination(
    val categoryId: String? = null,
    val categoryName: String? = null,
) : LaunchableDestination

@Serializable
data object VirtualAccountRecentTransactionsDestination : LaunchableDestination
