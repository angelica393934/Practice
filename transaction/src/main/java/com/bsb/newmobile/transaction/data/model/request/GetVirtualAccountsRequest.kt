package com.bsb.newmobile.transaction.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// An empty categoryId searches every category
@Serializable
data class GetVirtualAccountsRequest(
    @SerialName("categoryId")
    val categoryId: String = "",
    @SerialName("skip")
    val skip: Int,
    @SerialName("limit")
    val limit: Int,
    @SerialName("keyword")
    val keyword: String = "",
)
