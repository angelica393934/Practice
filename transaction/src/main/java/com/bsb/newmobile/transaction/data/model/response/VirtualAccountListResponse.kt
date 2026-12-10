package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The list sits next to metadata at the top level, so this endpoint doesn't use BaseResponse
@Serializable
data class VirtualAccountListResponse(
    @SerialName("success")
    val success: Boolean? = null,
    @SerialName("code")
    val code: String? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("data")
    val data: List<VirtualAccountResponse>? = null,
    @SerialName("metadata")
    val metadata: VirtualAccountListMetadataResponse? = null,
)

@Serializable
data class VirtualAccountResponse(
    @SerialName("serviceCode")
    val serviceCode: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("categoryId")
    val categoryId: String? = null,
    @SerialName("categoryName")
    val categoryName: String? = null,
    @SerialName("logoUrl")
    val logoUrl: String? = null,
    @SerialName("vaFormat")
    val vaFormat: VirtualAccountFormatResponse? = null,
    @SerialName("billingModeHint")
    val billingModeHint: String? = null,
    @SerialName("openAmountLimits")
    val openAmountLimits: OpenAmountLimitsResponse? = null,
)

@Serializable
data class VirtualAccountFormatResponse(
    @SerialName("prefixCode")
    val prefixCode: String? = null,
    @SerialName("fullNumberLengths")
    val fullNumberLengths: List<Int>? = null,
    @SerialName("subscriberNumberMinLength")
    val subscriberNumberMinLength: Int? = null,
    @SerialName("subscriberNumberMaxLength")
    val subscriberNumberMaxLength: Int? = null,
    @SerialName("stripPrefixOnceOnly")
    val stripPrefixOnceOnly: Boolean? = null,
    @SerialName("inputHint")
    val inputHint: String? = null,
)

@Serializable
data class OpenAmountLimitsResponse(
    @SerialName("minAmount")
    val minAmount: Long? = null,
    @SerialName("maxAmount")
    val maxAmount: Long? = null,
)

@Serializable
data class VirtualAccountListMetadataResponse(
    @SerialName("limit")
    val limit: Int? = null,
    @SerialName("skip")
    val skip: Int? = null,
    @SerialName("count")
    val count: Int? = null,
)
