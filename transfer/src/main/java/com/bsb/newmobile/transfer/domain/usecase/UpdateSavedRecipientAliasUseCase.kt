package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import javax.inject.Inject

interface UpdateSavedRecipientAliasUseCase {
    suspend operator fun invoke(recipientId: String, newAlias: String): Boolean
}

class UpdateSavedRecipientAliasUseCaseImpl @Inject constructor(
    private val repository: TransferRepository,
) : UpdateSavedRecipientAliasUseCase {

    override suspend fun invoke(recipientId: String, newAlias: String): Boolean {
        return repository.updateSavedRecipientAlias(recipientId, newAlias)
    }
}
