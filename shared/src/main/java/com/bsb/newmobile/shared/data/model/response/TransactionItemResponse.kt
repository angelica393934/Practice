package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionItemResponse(
    @SerialName("id")
    val id: String,
    @SerialName("transactedAt")
    val transactedAt: String? = null,
    @SerialName("postedAt")
    val postedAt: String? = null,
    @SerialName("category")
    val category: String? = null,
    @SerialName("categoryLabel")
    val categoryLabel: String? = null,
    @SerialName("title")
    val title: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("accountNumber")
    val accountNumber: String? = null,
    @SerialName("direction")
    val direction: String,
    @SerialName("amount")
    val amount: String,
    @SerialName("status")
    val status: String? = null,
    @SerialName("reference")
    val reference: String? = null,
    @SerialName("sourceAccount")
    val sourceAccount: String? = null,
    @SerialName("destinationAccount")
    val destinationAccount: String? = null,
    // TODO(unconfirmed): field name "isRead" on transaction-history items is assumed (U8)
    @SerialName("isRead")
    val isRead: Boolean? = null,
)
