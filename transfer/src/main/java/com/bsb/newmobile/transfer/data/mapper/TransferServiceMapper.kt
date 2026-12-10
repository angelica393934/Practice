package com.bsb.newmobile.transfer.data.mapper

import com.bsb.newmobile.transfer.data.model.response.TransferDailyLimitResponse
import com.bsb.newmobile.transfer.data.model.response.TransferServiceItemResponse
import com.bsb.newmobile.transfer.data.model.response.TransferServicesDataResponse
import com.bsb.newmobile.transfer.domain.model.TransferDailyLimit
import com.bsb.newmobile.transfer.domain.model.TransferService

fun TransferServicesDataResponse?.toTransferServicesDomain(): List<TransferService> =
    this?.items.orEmpty().mapNotNull { it.toDomain() }

/** Items without a service code can't be selected or sent back, so they are dropped. */
fun TransferServiceItemResponse.toDomain(): TransferService? {
    val code = serviceCode?.takeIf { it.isNotBlank() } ?: return null
    return TransferService(
        serviceCode = code,
        fee = fee.toAmountLong(),
        minAmount = minAmount.toAmountLong(),
        maxAmount = maxAmount.toAmountLong(),
        dailyLimit = dailyLimit?.toDomain(),
        availableMaxAmount = availableMaxAmount.toAmountLong(),
    )
}

fun TransferDailyLimitResponse.toDomain(): TransferDailyLimit = TransferDailyLimit(
    maxAmount = maxAmount.toAmountLong(),
    usedAmount = usedAmount.toAmountLong(),
    remainingAmount = remainingAmount.toAmountLong(),
    maxCount = maxCount ?: 0,
    remainingCount = remainingCount ?: 0,
)

/** "10000.00" -> 10000 */
internal fun String?.toAmountLong(): Long =
    this?.trim()?.toBigDecimalOrNull()?.toLong() ?: 0L
