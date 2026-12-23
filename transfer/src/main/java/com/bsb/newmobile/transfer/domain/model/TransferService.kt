package com.bsb.newmobile.transfer.domain.model

/** A transfer service returned by `v2/transfers/services`. Amounts are in whole Rupiah. */
data class TransferService(
    val serviceCode: String,
    val fee: Long = 0L,
    val minAmount: Long = 0L,
    val maxAmount: Long = 0L,
    val dailyLimit: TransferDailyLimit? = null,
    val availableMaxAmount: Long = 0L,
    val status: TransferServiceStatus = TransferServiceStatus.AVAILABLE,
)

enum class TransferServiceStatus {
    AVAILABLE,
    COMING_SOON,
    MAINTENANCE,
}

data class TransferDailyLimit(
    val maxAmount: Long = 0L,
    val usedAmount: Long = 0L,
    val remainingAmount: Long = 0L,
    val maxCount: Int = 0,
    val remainingCount: Int = 0,
)
