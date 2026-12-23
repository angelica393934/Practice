package com.bsb.newmobile.transfer.data.repository

import com.bsb.newmobile.transfer.domain.model.TransferDailyLimit
import com.bsb.newmobile.transfer.domain.model.TransferService
import com.bsb.newmobile.transfer.domain.model.TransferServiceStatus

/**
 * Temporary interbank services so the transfer service UI can be tested.
 * TODO(transfer-services): delete with MOCK_INTERBANK_SERVICES once the API returns interbank services.
 */
internal object MockTransferServices {

    val interbank: List<TransferService> = listOf(
        TransferService(
            serviceCode = "ONLINE",
            fee = 6_500L,
            minAmount = 10_000L,
            maxAmount = 50_000_000L,
            dailyLimit = TransferDailyLimit(
                maxAmount = 100_000_000L,
                usedAmount = 25_000_000L,
                remainingAmount = 75_000_000L,
                maxCount = 20,
                remainingCount = 17,
            ),
            availableMaxAmount = 50_000_000L,
        ),
        TransferService(
            serviceCode = "BI_RTGS",
            fee = 30_000L,
            minAmount = 100_000_000L,
            maxAmount = 1_000_000_000L,
            availableMaxAmount = 1_000_000_000L,
            status = TransferServiceStatus.COMING_SOON,
        ),
        TransferService(
            serviceCode = "BI_FAST",
            fee = 2_500L,
            minAmount = 10_000L,
            maxAmount = 250_000_000L,
            dailyLimit = TransferDailyLimit(
                maxAmount = 250_000_000L,
                usedAmount = 200_000_000L,
                remainingAmount = 50_000_000L,
                maxCount = 20,
                remainingCount = 5,
            ),
            availableMaxAmount = 50_000_000L,
            status = TransferServiceStatus.MAINTENANCE,
        ),
    )
}
