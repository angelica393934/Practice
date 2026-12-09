package com.bsb.newmobile.shared.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserAccountItemResponse(
    @SerialName("accountNumber")
    val accountNumber: String? = null,
    @SerialName("ownerName")
    val ownerName: String? = null,
    @SerialName("accountType")
    val accountType: String? = null,
    @SerialName("productName")
    val productName: String? = null,
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("balance")
    val balance: String? = null,
    @SerialName("isPrimary")
    val isPrimary: Boolean? = null,
    @SerialName("cardImageUrl")
    val cardImageUrl: String? = null,
    @SerialName("isTransferable")
    val isTransferable: Boolean? = null,
)
