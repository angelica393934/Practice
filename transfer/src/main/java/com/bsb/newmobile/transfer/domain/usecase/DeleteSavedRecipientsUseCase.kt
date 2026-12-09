package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface DeleteSavedRecipientsUseCase {
    suspend operator fun invoke(recipientIds: List<String>): Boolean
}

class DeleteSavedRecipientsUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : DeleteSavedRecipientsUseCase {

    override suspend fun invoke(recipientIds: List<String>): Boolean {
        return repository.deleteSavedRecipients(recipientIds)
    }
}
