package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface DeleteVirtualAccountSavedUseCase {
    suspend operator fun invoke(savedRecipientId: String)
}

class DeleteVirtualAccountSavedUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : DeleteVirtualAccountSavedUseCase {

    override suspend fun invoke(savedRecipientId: String) {
        repository.deleteVirtualAccountSaved(savedRecipientId = savedRecipientId)
    }
}
