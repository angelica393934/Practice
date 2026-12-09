package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface GetRecentRecipientsUseCase {
    suspend operator fun invoke(): List<TransferRecipient>
}

/**
 * Recent recipients are stored locally, they are saved by [SaveRecentRecipientUseCase]
 * once a transfer is successful on the ack screen.
 */
class GetRecentRecipientsUseCaseImpl @Inject constructor(
    private val repository: TransferRepository
) : GetRecentRecipientsUseCase {

    override suspend fun invoke(): List<TransferRecipient> {
        return repository.getRecentRecipients()
    }
}
