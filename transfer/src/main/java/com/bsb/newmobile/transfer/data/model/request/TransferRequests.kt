package com.bsb.newmobile.transfer.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipientInquiryRequest(
    @SerialName("bankCode")
    val bankCode: String,
    @SerialName("accountNumber")
    val accountNumber: String,
)

@Serializable
data class TransferQuoteRequest(
    @SerialName("transferType")
    val transferType: String,
    @SerialName("sourceAccountNumber")
    val sourceAccountNumber: String,
    @SerialName("inquiryId")
    val inquiryId: String? = null,
    @SerialName("destinationAccountNumber")
    val destinationAccountNumber: String? = null,
    @SerialName("amount")
    val amount: String,
    @SerialName("note")
    val note: String? = null,
)

@Serializable
data class ExecuteTransferRequest(
    @SerialName("quoteId")
    val quoteId: String,
    @SerialName("mpin")
    val mpin: String,
    @SerialName("alias")
    val alias: String? = null,
)

@Serializable
data class UpdateRecipientAliasRequest(
    @SerialName("id")
    val id: String,
    @SerialName("alias")
    val alias: String,
)

@Serializable
data class DeleteBeneficiariesRequest(
    @SerialName("ids")
    val ids: List<String>,
)

