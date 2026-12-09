package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface SaveTempRecipientUseCase {
    suspend operator fun invoke(recipient: TempRecipient)
}

class SaveTempRecipientUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : SaveTempRecipientUseCase {
    override suspend fun invoke(recipient: TempRecipient) {
        repository.saveTempRecipient(recipient)
    }
}

