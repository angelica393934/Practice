package com.bsb.newmobile.transfer.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecentRecipientsDataResponse(
    @SerialName("items")
    val items: List<RecentRecipientItemResponse>? = null
)

@Serializable
data class RecentRecipientItemResponse(
    @SerialName("id")
    val id: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("alias")
    val alias: String? = null,
    @SerialName("bankCode")
    val bankCode: String? = null,
    @SerialName("bankName")
    val bankName: String? = null,
    @SerialName("accountNumber")
    val accountNumber: String? = null,
)

