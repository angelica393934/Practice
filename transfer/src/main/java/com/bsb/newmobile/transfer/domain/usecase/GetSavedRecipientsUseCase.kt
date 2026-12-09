package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface GetSavedRecipientsUseCase {
    suspend operator fun invoke(query: String? = null): List<TransferRecipient>
}

class GetSavedRecipientsUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : GetSavedRecipientsUseCase {

    override suspend fun invoke(query: String?): List<TransferRecipient> {
        return repository.getSavedRecipients(query)
    }
}
