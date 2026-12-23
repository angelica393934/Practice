package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VirtualAccountSavedListResponse(
    @SerialName("items")
    val items: List<VirtualAccountSavedItemResponse>? = null,
    @SerialName("totalSaved")
    val totalSaved: Int? = null,
    @SerialName("maxSavedLimit")
    val maxSavedLimit: Int? = null,
)

@Serializable
data class VirtualAccountSavedItemResponse(
    @SerialName("savedRecipientId")
    val savedRecipientId: String? = null,
    @SerialName("alias")
    val alias: String? = null,
    @SerialName("serviceCode")
    val serviceCode: String? = null,
    @SerialName("serviceName")
    val serviceName: String? = null,
    @SerialName("categoryId")
    val categoryId: String? = null,
    @SerialName("categoryName")
    val categoryName: String? = null,
    @SerialName("fullVaNumber")
    val fullVaNumber: String? = null,
    @SerialName("prefixCode")
    val prefixCode: String? = null,
    @SerialName("subscriberNumber")
    val subscriberNumber: String? = null,
    @SerialName("customerName")
    val customerName: String? = null,
    @SerialName("billerReference")
    val billerReference: String? = null,
    @SerialName("vaFormat")
    val vaFormat: VirtualAccountFormatResponse? = null,
    @SerialName("logoUrl")
    val logoUrl: String? = null,
)
