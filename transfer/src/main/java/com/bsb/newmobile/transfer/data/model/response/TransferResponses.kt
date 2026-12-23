package com.bsb.newmobile.transfer.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipientInquiryResponse(
    @SerialName("inquiryId")
    val inquiryId: String,
    @SerialName("name")
    val name: String,
    @SerialName("initials")
    val initials: String? = null,
    @SerialName("bankCode")
    val bankCode: String,
    @SerialName("bankName")
    val bankName: String,
    @SerialName("accountNumber")
    val accountNumber: String,
    @SerialName("expiresIn")
    val expiresIn: Int? = null,
    @SerialName("isSaved")
    val isSaved: Boolean? = null,
)

@Serializable
data class TransferAccountPartyResponse(
    @SerialName("accountNumber")
    val accountNumber: String? = null,
    @SerialName("maskedAccountNumber")
    val maskedAccountNumber: String? = null,
    @SerialName("productName")
    val productName: String? = null,
    @SerialName("ownerName")
    val ownerName: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("bankName")
    val bankName: String? = null,
)

@Serializable
data class TransferQuoteResponse(
    @SerialName("quoteId")
    val quoteId: String,
    @SerialName("transferType")
    val transferType: String,
    @SerialName("serviceLabel")
    val serviceLabel: String,
    @SerialName("executionLabel")
    val executionLabel: String,
    @SerialName("source")
    val source: TransferAccountPartyResponse? = null,
    @SerialName("destination")
    val destination: TransferAccountPartyResponse? = null,
    @SerialName("amount")
    val amount: String,
    @SerialName("fee")
    val fee: String,
    @SerialName("total")
    val total: String,
    @SerialName("note")
    val note: String? = null,
    @SerialName("expiresIn")
    val expiresIn: Int? = null,
    @SerialName("isOtpRequired")
    val isOtpRequired: Boolean? = null,
)

@Serializable
data class ExecuteTransferResponse(
    @SerialName("reference")
    val reference: String,
    @SerialName("bankReference")
    val bankReference: String? = null,
    @SerialName("status")
    val status: String,
    @SerialName("statusLabel")
    val statusLabel: String,
    @SerialName("transactedAt")
    val transactedAt: String,
    @SerialName("transferType")
    val transferType: String,
    @SerialName("serviceLabel")
    val serviceLabel: String,
    @SerialName("source")
    val source: TransferAccountPartyResponse? = null,
    @SerialName("destination")
    val destination: TransferAccountPartyResponse? = null,
    @SerialName("amount")
    val amount: String,
    @SerialName("fee")
    val fee: String,
    @SerialName("total")
    val total: String,
    @SerialName("note")
    val note: String? = null,
)

@Serializable
data class BankItemResponse(
    @SerialName("bankCode")
    val bankCode: String,
    @SerialName("bankName")
    val bankName: String,
    @SerialName("logoUrl")
    val logoUrl: String? = null,
    @SerialName("enabled")
    val enabled: Boolean? = null,
)

@Serializable
data class GetBanksDataResponse(
    @SerialName("sameBank")
    val sameBank: BankItemResponse? = null,
    @SerialName("otherBanks")
    val otherBanks: List<BankItemResponse>? = null,
)

@Serializable
data class BeneficiaryItemResponse(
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

@Serializable
data class BeneficiariesDataResponse(
    @SerialName("items")
    val items: List<BeneficiaryItemResponse>? = null,
)

@Serializable
data class UpdateRecipientAliasDataResponse(
    @SerialName("id")
    val id: String? = null,
    @SerialName("alias")
    val alias: String? = null,
)

@Serializable
data class DeleteBeneficiariesDataResponse(
    @SerialName("deleted")
    val deleted: Int? = null,
)