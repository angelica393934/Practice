package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface GetTempRecipientUseCase {
    suspend operator fun invoke(): TempRecipient?
}

class GetTempRecipientUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : GetTempRecipientUseCase {
    override suspend fun invoke(): TempRecipient? {
        return repository.getTempRecipient()
    }
}

