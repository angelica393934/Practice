package com.bsb.newmobile.transfer.data.mapper

import com.bsb.newmobile.core.database.entitiy.RecentRecipientEntity
import com.bsb.newmobile.transfer.data.model.response.BankItemResponse
import com.bsb.newmobile.transfer.data.model.response.BeneficiaryItemResponse
import com.bsb.newmobile.transfer.data.model.response.ExecuteTransferResponse
import com.bsb.newmobile.transfer.data.model.response.RecentRecipientItemResponse
import com.bsb.newmobile.transfer.data.model.response.RecipientInquiryResponse
import com.bsb.newmobile.transfer.data.model.response.TransferAccountPartyResponse
import com.bsb.newmobile.transfer.data.model.response.TransferQuoteResponse
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import kotlin.time.Instant

fun RecentRecipientItemResponse.toDomain(): TransferRecipient {
    val recipientName = name.orEmpty()
    return TransferRecipient(
        id = id.orEmpty(),
        name = recipientName,
        bankCode = bankCode.orEmpty(),
        bankName = bankName.orEmpty(),
        accountNumber = accountNumber.orEmpty(),
        alias = alias.orEmpty(),
        nameInitials = TransferRecipient.extractInitials(recipientName)
    )
}

fun List<RecentRecipientItemResponse>?.toDomain(): List<TransferRecipient> {
    return this.orEmpty().map { it.toDomain() }
}

fun RecentRecipientEntity.toDomain(): TransferRecipient {
    return TransferRecipient(
        name = name,
        bankCode = bankCode,
        bankName = bankName,
        accountNumber = accountNumber,
        lastTransferAt = lastTransferAt.toString(),
        nameInitials = TransferRecipient.extractInitials(name),
        alias = alias,
    )
}

fun List<RecentRecipientEntity>.toRecentRecipientsDomain(): List<TransferRecipient> {
    return map { it.toDomain() }
}

fun TempRecipient.toRecentRecipientEntity(lastTransferAt: Instant): RecentRecipientEntity {
    return RecentRecipientEntity(
        bankCode = bankCode,
        accountNumber = accountNumber,
        name = name,
        bankName = bankName,
        alias = aliasName.orEmpty(),
        lastTransferAt = lastTransferAt,
    )
}

fun BeneficiaryItemResponse.toDomain(): TransferRecipient {
    val recipientName = name.orEmpty()
    return TransferRecipient(
        name = recipientName,
        bankCode = bankCode.orEmpty(),
        bankName = bankName.orEmpty(),
        accountNumber = accountNumber.orEmpty(),
        lastTransferAt = "",
        nameInitials = TransferRecipient.extractInitials(recipientName),
        id = id.orEmpty(),
        alias = alias.orEmpty(),
    )
}

fun List<BeneficiaryItemResponse>?.toSavedDomain(): List<TransferRecipient> {
    return this.orEmpty().map { it.toDomain() }
}

fun RecipientInquiryResponse.toDomain(): RecipientInquiry {
    val recipientName = name
    return RecipientInquiry(
        inquiryId = inquiryId,
        name = recipientName,
        initials = initials ?: TransferRecipient.extractInitials(recipientName),
        bankCode = bankCode,
        bankName = bankName,
        accountNumber = accountNumber,
        expiresIn = expiresIn ?: 300,
        isSaved = isSaved ?: false,
    )
}

fun BankItemResponse.toDomain(isSameBank: Boolean = false): Bank {
    return Bank(
        bankCode = bankCode,
        bankName = bankName,
        logoUrl = logoUrl.orEmpty(),
        enabled = enabled ?: true,
        isSameBank = isSameBank,
    )
}

fun com.bsb.newmobile.transfer.data.model.response.GetBanksDataResponse?.toBankDomain(): List<Bank> {
    if (this == null) return emptyList()
    val result = mutableListOf<Bank>()
    sameBank?.let {
        result.add(it.toDomain(isSameBank = true))
    }
    otherBanks.orEmpty().forEach {
        result.add(it.toDomain(isSameBank = false))
    }
    return result
}

fun TransferAccountPartyResponse?.toDomain(): TransferAccountParty {
    if (this == null) return TransferAccountParty()
    return TransferAccountParty(
        accountNumber = accountNumber.orEmpty(),
        productName = productName.orEmpty(),
        ownerName = ownerName.orEmpty(),
        name = name.orEmpty(),
        bankName = bankName.orEmpty(),
    )
}

fun TransferQuoteResponse.toDomain(): TransferQuote {
    return TransferQuote(
        quoteId = quoteId,
        transferType = transferType,
        serviceLabel = serviceLabel,
        executionLabel = executionLabel,
        source = source.toDomain(),
        destination = destination.toDomain(),
        amount = amount.toDoubleOrNull()?.toLong() ?: amount.toLongOrNull() ?: 0L,
        fee = fee.toDoubleOrNull()?.toLong() ?: fee.toLongOrNull() ?: 0L,
        total = total.toDoubleOrNull()?.toLong() ?: total.toLongOrNull() ?: 0L,
        note = note.orEmpty(),
        expiresIn = expiresIn ?: 300,
        isOtpRequired = isOtpRequired ?: false,
    )
}

fun ExecuteTransferResponse.toDomain(): TransferReceipt {
    return TransferReceipt(
        reference = reference,
        status = status,
        statusLabel = statusLabel,
        transactedAt = transactedAt,
        transferType = transferType,
        serviceLabel = serviceLabel,
        source = source.toDomain(),
        destination = destination.toDomain(),
        amount = amount.toDoubleOrNull()?.toLong() ?: amount.toLongOrNull() ?: 0L,
        fee = fee.toDoubleOrNull()?.toLong() ?: fee.toLongOrNull() ?: 0L,
        total = total.toDoubleOrNull()?.toLong() ?: total.toLongOrNull() ?: 0L,
        note = note.orEmpty(),
    )
}
