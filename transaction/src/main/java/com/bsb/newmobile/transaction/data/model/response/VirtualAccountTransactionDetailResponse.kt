package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// TODO(unconfirmed): the whole contract is a backend proposal, so every field is nullable
@Serializable
data class VirtualAccountTransactionDetailResponse(
    @SerialName("transactionId")
    val transactionId: String? = null,
    @SerialName("idempotencyKey")
    val idempotencyKey: String? = null,
    @SerialName("referenceNumber")
    val referenceNumber: String? = null,
    @SerialName("transactionStatus")
    val transactionStatus: String? = null,
    @SerialName("transactionTime")
    val transactionTime: String? = null,
    @SerialName("sourceAccount")
    val sourceAccount: VirtualAccountSourceAccountResponse? = null,
    @SerialName("recipient")
    val recipient: VirtualAccountRecipientResponse? = null,
    @SerialName("amounts")
    val amounts: VirtualAccountAmountsResponse? = null,
    @SerialName("additionalInfo")
    val additionalInfo: List<VirtualAccountAdditionalInfoResponse>? = null,
    @SerialName("saveRecipientResult")
    val saveRecipientResult: VirtualAccountSaveRecipientResultResponse? = null,
    // TODO(unconfirmed): shape of a failure, only "message" is read
    @SerialName("failure")
    val failure: VirtualAccountFailureResponse? = null,
)

@Serializable
data class VirtualAccountSourceAccountResponse(
    @SerialName("accountId")
    val accountId: String? = null,
    @SerialName("accountName")
    val accountName: String? = null,
    @SerialName("accountNumberMasked")
    val accountNumberMasked: String? = null,
)

@Serializable
data class VirtualAccountRecipientResponse(
    @SerialName("serviceCode")
    val serviceCode: String? = null,
    @SerialName("serviceName")
    val serviceName: String? = null,
    @SerialName("categoryName")
    val categoryName: String? = null,
    @SerialName("fullVaNumber")
    val fullVaNumber: String? = null,
    @SerialName("customerName")
    val customerName: String? = null,
)

@Serializable
data class VirtualAccountAmountsResponse(
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("billAmount")
    val billAmount: Long? = null,
    @SerialName("adminFee")
    val adminFee: Long? = null,
    @SerialName("totalAmount")
    val totalAmount: Long? = null,
)

@Serializable
data class VirtualAccountAdditionalInfoResponse(
    @SerialName("label")
    val label: String? = null,
    @SerialName("value")
    val value: String? = null,
)

@Serializable
data class VirtualAccountSaveRecipientResultResponse(
    @SerialName("requested")
    val requested: Boolean? = null,
    @SerialName("saved")
    val saved: Boolean? = null,
    @SerialName("savedRecipientId")
    val savedRecipientId: String? = null,
    @SerialName("alias")
    val alias: String? = null,
    @SerialName("reason")
    val reason: String? = null,
)

@Serializable
data class VirtualAccountFailureResponse(
    @SerialName("code")
    val code: String? = null,
    @SerialName("message")
    val message: String? = null,
)
