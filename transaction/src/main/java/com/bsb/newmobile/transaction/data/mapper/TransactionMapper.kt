package com.bsb.newmobile.transaction.data.mapper

import androidx.paging.PagingData
import androidx.paging.filter
import androidx.paging.map
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountConfirmResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountFormatResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountInquiryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountQuoteResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedItemResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionDetailResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionResponse
import com.bsb.newmobile.transaction.domain.model.VirtualAccountAdditionalInfo
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.domain.model.VirtualAccountConfirmReceipt
import com.bsb.newmobile.transaction.domain.model.VirtualAccountDailyLimit
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountQuote
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedRecipient
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedRecipientState
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail

private const val VA_NUMBER_LABEL = "VA"
private const val VA_PREFIX_LENGTH = 5

// Inactive categories and ones without an id or name are hidden, the rest follow displayOrder
fun VirtualAccountCategoriesResponse?.toDomain(): List<VirtualAccountCategory> =
    this?.categories.orEmpty()
        .filter { it.isActive == true }
        .mapNotNull { it.toDomain() }
        .sortedBy { it.displayOrder }

fun VirtualAccountCategoryResponse.toDomain(): VirtualAccountCategory? {
    val id = categoryId?.takeIf { it.isNotBlank() } ?: return null
    val name = name?.takeIf { it.isNotBlank() } ?: return null
    return VirtualAccountCategory(
        id = id,
        name = name,
        iconUrl = iconUrl.orEmpty(),
        displayOrder = displayOrder ?: Int.MAX_VALUE,
    )
}

// Services without a code or name can't be paid, so they are dropped
fun VirtualAccountResponse.toDomain(): VirtualAccountService? {
    val serviceCode = serviceCode?.takeIf { it.isNotBlank() } ?: return null
    val name = name?.takeIf { it.isNotBlank() } ?: return null
    val categoryId = categoryId.orEmpty()
    return VirtualAccountService(
        serviceCode = serviceCode,
        name = name,
        categoryId = categoryId,
        categoryName = categoryName?.takeIf { it.isNotBlank() } ?: categoryId,
        logoUrl = logoUrl.orEmpty(),
        format = vaFormat.toDomain(),
        billingModeHint = billingModeHint.orEmpty(),
        minAmount = openAmountLimits?.minAmount,
        maxAmount = openAmountLimits?.maxAmount,
    )
}

fun VirtualAccountFormatResponse?.toDomain(): VirtualAccountFormat = VirtualAccountFormat(
    prefixCode = this?.prefixCode.orEmpty(),
    fullNumberLengths = this?.fullNumberLengths.orEmpty(),
    subscriberNumberMinLength = this?.subscriberNumberMinLength,
    subscriberNumberMaxLength = this?.subscriberNumberMaxLength,
    stripPrefixOnceOnly = this?.stripPrefixOnceOnly ?: false,
    inputHint = this?.inputHint.orEmpty(),
)

// Mapping after paging, not inside the page fetch, keeps a dropped item from making a full page look like the last one
// Suggestions can repeat an item of any page, so only the first service with a given code is kept
fun PagingData<VirtualAccountResponse>.toVirtualAccountServices(): PagingData<VirtualAccountService> {
    val seenServiceCodes = mutableSetOf<String>()
    return filter { response ->
        response.toDomain()?.let { seenServiceCodes.add(it.serviceCode) } ?: false
    }.map { requireNotNull(it.toDomain()) }
}

fun VirtualAccountRecentTransactionsResponse?.toDomain(): List<VirtualAccountTransaction> =
    this?.items.orEmpty().mapNotNull { it.toDomain() }

// A transaction without an id, service or VA number can't be shown or paid again, so it is dropped
fun VirtualAccountTransactionResponse.toDomain(): VirtualAccountTransaction? {
    val transactionId = transactionId?.takeIf { it.isNotBlank() } ?: return null
    val serviceCode = serviceCode?.takeIf { it.isNotBlank() } ?: return null
    val serviceName = serviceName?.takeIf { it.isNotBlank() } ?: return null
    val vaNumber = fullVaNumber.toVaDigits().takeIf { it.isNotEmpty() } ?: return null
    return VirtualAccountTransaction(
        transactionId = transactionId,
        transactionStatus = transactionStatus.orEmpty(),
        transactionTime = transactionTime.orEmpty(),
        serviceCode = serviceCode,
        serviceName = serviceName,
        categoryName = categoryName.orEmpty(),
        logoUrl = logoUrl.orEmpty(),
        vaNumber = vaNumber,
        // The API only sends the full number; its first digits are the service prefix
        prefixCode = vaNumber.take(VA_PREFIX_LENGTH),
        subscriberNumber = vaNumber.drop(VA_PREFIX_LENGTH),
        customerName = customerName.orEmpty(),
        billAmount = billAmount ?: 0L,
        adminFee = adminFee ?: 0L,
        totalAmount = totalAmount ?: 0L,
        currency = currency.orEmpty(),
        canPayAgain = canPayAgain ?: false,
    )
}

// The spec sends "VA 905328000123456"; keep only the number so the UI decides how to label it
private fun String?.toVaDigits(): String =
    orEmpty().trim().removePrefix(VA_NUMBER_LABEL).filterNot { it.isWhitespace() }

// Inquiry tanpa id atau tanpa nomor VA tidak bisa dibayar, jadi dibuang
fun VirtualAccountInquiryResponse.toDomain(): VirtualAccountInquiry? {
    val inquiryId = inquiryId?.takeIf { it.isNotBlank() } ?: return null
    val recipient = recipient ?: return null
    val fullVaNumber = recipient.fullVaNumber.toVaDigits().takeIf { it.isNotEmpty() } ?: return null
    val saved = savedRecipientState
    return VirtualAccountInquiry(
        inquiryId = inquiryId,
        inquiryExpiresAt = inquiryExpiresAt.orEmpty(),
        billStatus = billStatus.orEmpty(),
        serviceCode = recipient.serviceCode.orEmpty(),
        serviceName = recipient.serviceName.orEmpty(),
        categoryId = recipient.categoryId.orEmpty(),
        categoryName = recipient.categoryName.orEmpty(),
        fullVaNumber = fullVaNumber,
        prefixCode = recipient.prefixCode.orEmpty(),
        subscriberNumber = recipient.subscriberNumber.orEmpty(),
        customerName = recipient.customerName.orEmpty(),
        billerReference = recipient.billerReference.orEmpty(),
        billingType = billing?.billingType.orEmpty(),
        currency = billing?.currency.orEmpty(),
        billAmount = billing?.billAmount ?: 0L,
        adminFee = billing?.adminFee ?: 0L,
        totalAmount = billing?.totalAmount ?: 0L,
        minAmount = billing?.minAmount,
        maxAmount = billing?.maxAmount,
        billExpiresAt = billing?.billExpiresAt.orEmpty(),
        additionalNote = billing?.additionalNote?.takeIf { it.isNotBlank() },
        hasAmountChanged = amountComparison?.hasAmountChanged ?: false,
        previousBillAmount = amountComparison?.previousBillAmount,
        additionalInfo = additionalInfo.orEmpty().mapNotNull { info ->
            val label = info.label?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            VirtualAccountAdditionalInfo(label = label, value = info.value.orEmpty())
        },
        savedRecipient = VirtualAccountSavedRecipientState(
            isAlreadySaved = saved?.isAlreadySaved ?: false,
            savedRecipientId = saved?.savedRecipientId,
            savedAlias = saved?.savedAlias,
            currentSavedCount = saved?.currentSavedCount ?: 0,
            maxSavedLimit = saved?.maxSavedLimit ?: 0,
            canSaveMore = saved?.canSaveMore ?: true,
        ),
        dailyLimit = dailyLimitInfo?.let {
            VirtualAccountDailyLimit(
                dailyLimit = it.dailyLimit ?: 0L,
                usedToday = it.usedToday ?: 0L,
                remainingDailyLimit = it.remainingDailyLimit ?: 0L,
            )
        },
    )
}

fun VirtualAccountTransactionDetailResponse.toDomain(requestedId: String): VirtualAccountTransactionDetail =
    VirtualAccountTransactionDetail(
        transactionId = transactionId?.takeIf { it.isNotBlank() } ?: requestedId,
        referenceNumber = referenceNumber.orEmpty(),
        transactionStatus = transactionStatus.orEmpty(),
        transactionTime = transactionTime.orEmpty(),
        sourceAccountName = sourceAccount?.accountName.orEmpty(),
        sourceAccountNumberMasked = sourceAccount?.accountNumberMasked.orEmpty(),
        serviceName = recipient?.serviceName.orEmpty(),
        categoryName = recipient?.categoryName.orEmpty(),
        vaNumber = recipient?.fullVaNumber.toVaDigits(),
        customerName = recipient?.customerName.orEmpty(),
        billAmount = amounts?.billAmount ?: 0L,
        adminFee = amounts?.adminFee ?: 0L,
        totalAmount = amounts?.totalAmount ?: 0L,
        currency = amounts?.currency.orEmpty(),
        additionalInfo = additionalInfo.orEmpty().mapNotNull { info ->
            val label = info.label?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            VirtualAccountAdditionalInfo(label = label, value = info.value.orEmpty())
        },
        failureMessage = failure?.message.orEmpty(),
    )

fun VirtualAccountQuoteResponse.toDomain(
    fallbackBillAmount: Long,
    fallbackAdminFee: Long,
    fallbackTotalAmount: Long,
): VirtualAccountQuote? {
    val quoteId = quoteId?.takeIf { it.isNotBlank() } ?: return null
    return VirtualAccountQuote(
        inquiryId = inquiryId.orEmpty(),
        quoteId = quoteId,
        checkoutExpiresAt = checkoutExpiresAt.orEmpty(),
        idempotencyKey = idempotencyKey.orEmpty(),
        billUnchanged = billUnchanged ?: true,
        billAmount = verifiedSummary?.billAmount ?: fallbackBillAmount,
        adminFee = verifiedSummary?.adminFee ?: fallbackAdminFee,
        totalAmount = verifiedSummary?.totalAmount ?: fallbackTotalAmount,
        sourceAccountNumberMasked = verifiedSummary?.sourceAccountNumberMasked.orEmpty(),
    )
}

fun VirtualAccountConfirmResponse.toDomain(requestedId: String): VirtualAccountConfirmReceipt =
    VirtualAccountConfirmReceipt(
        detail = VirtualAccountTransactionDetailResponse(
            transactionId = transactionId,
            idempotencyKey = idempotencyKey,
            referenceNumber = referenceNumber,
            transactionStatus = transactionStatus,
            transactionTime = transactionTime,
            sourceAccount = sourceAccount,
            recipient = recipient,
            amounts = amounts,
            additionalInfo = additionalInfo,
            saveRecipientResult = saveRecipientResult,
            failure = failure,
        ).toDomain(requestedId = requestedId),
        saveRecipient = VirtualAccountSavedRecipient(
            requested = saveRecipientResult?.requested ?: false,
            saved = saveRecipientResult?.saved ?: false,
            savedRecipientId = saveRecipientResult?.savedRecipientId
                ?.takeIf { it.isNotBlank() }
                .orEmpty(),
            alias = saveRecipientResult?.alias?.takeIf { it.isNotBlank() }.orEmpty(),
            reason = saveRecipientResult?.reason?.takeIf { it.isNotBlank() }.orEmpty(),
        ),
    )

// A saved item without an id, label or VA number can't be displayed or paid, so it is dropped
fun VirtualAccountSavedItemResponse.toDomain(): VirtualAccountSavedItem? {
    val savedRecipientId = savedRecipientId?.takeIf { it.isNotBlank() } ?: return null
    val serviceName = serviceName.orEmpty().trim()
    val alias = alias?.takeIf { it.isNotBlank() }?.trim() ?: serviceName.takeIf { it.isNotBlank() } ?: return null
    val vaNumber = fullVaNumber.toVaDigits().takeIf { it.isNotEmpty() } ?: return null
    val categoryId = categoryId.orEmpty()
    return VirtualAccountSavedItem(
        savedRecipientId = savedRecipientId,
        alias = alias,
        serviceCode = serviceCode.orEmpty(),
        serviceName = serviceName,
        categoryId = categoryId,
        categoryName = categoryName?.takeIf { it.isNotBlank() } ?: categoryId,
        vaNumber = vaNumber,
        prefixCode = prefixCode.orEmpty(),
        subscriberNumber = subscriberNumber.orEmpty(),
        customerName = customerName.orEmpty(),
        billerReference = billerReference.orEmpty(),
        format = vaFormat.toDomain(),
        logoUrl = logoUrl.orEmpty(),
    )
}

// Mapping after paging, not inside the page fetch, keeps a dropped item from making a full page look like the last one
fun PagingData<VirtualAccountSavedItemResponse>.toVirtualAccountSavedItems(): PagingData<VirtualAccountSavedItem> =
    filter { it.toDomain() != null }
        .map { requireNotNull(it.toDomain()) }