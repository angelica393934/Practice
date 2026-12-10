package com.bsb.newmobile.transfer.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransferServicesDataResponse(
    @SerialName("items")
    val items: List<TransferServiceItemResponse>? = null,
)

@Serializable
data class TransferServiceItemResponse(
    @SerialName("serviceCode")
    val serviceCode: String? = null,
    @SerialName("fee")
    val fee: String? = null,
    @SerialName("minAmount")
    val minAmount: String? = null,
    @SerialName("maxAmount")
    val maxAmount: String? = null,
    @SerialName("dailyLimit")
    val dailyLimit: TransferDailyLimitResponse? = null,
    @SerialName("availableMaxAmount")
    val availableMaxAmount: String? = null,
)

@Serializable
data class TransferDailyLimitResponse(
    @SerialName("maxAmount")
    val maxAmount: String? = null,
    @SerialName("usedAmount")
    val usedAmount: String? = null,
    @SerialName("remainingAmount")
    val remainingAmount: String? = null,
    @SerialName("maxCount")
    val maxCount: Int? = null,
    @SerialName("remainingCount")
    val remainingCount: Int? = null,
)
