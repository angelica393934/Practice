package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface SaveRecentRecipientUseCase {
    suspend operator fun invoke(receipt: TransferReceipt)
}

class SaveRecentRecipientUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : SaveRecentRecipientUseCase {

    override suspend fun invoke(receipt: TransferReceipt) {
        // Own account transfers don't go through the recipient input flow, so they are not recent recipients.
        if (receipt.transferType.equals(OWN_ACCOUNT, ignoreCase = true)) return

        // The receipt doesn't carry the bank code, so use the recipient chosen in the input recipient flow.
        val recipient = repository.getTempRecipient() ?: return
        if (recipient.bankCode.equals(OWN_ACCOUNT, ignoreCase = true)) return

        repository.saveRecentRecipient(recipient)
    }

    private companion object {
        const val OWN_ACCOUNT = "OWN_ACCOUNT"
    }
}
