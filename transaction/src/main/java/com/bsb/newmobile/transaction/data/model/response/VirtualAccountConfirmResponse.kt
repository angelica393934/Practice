package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// TODO(unconfirmed): the confirm contract is a backend proposal, so every field is nullable.
//  The nested models are shared with VirtualAccountTransactionDetailResponse.
@Serializable
data class VirtualAccountConfirmResponse(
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
    @SerialName("failure")
    val failure: VirtualAccountFailureResponse? = null,
)
