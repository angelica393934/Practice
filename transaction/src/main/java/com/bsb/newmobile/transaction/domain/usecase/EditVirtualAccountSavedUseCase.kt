package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface EditVirtualAccountSavedUseCase {
    suspend operator fun invoke(savedRecipientId: String, alias: String): VirtualAccountSavedItem
}

class EditVirtualAccountSavedUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : EditVirtualAccountSavedUseCase {

    override suspend fun invoke(savedRecipientId: String, alias: String): VirtualAccountSavedItem {
        return repository.editVirtualAccountSaved(
            savedRecipientId = savedRecipientId,
            alias = alias,
        )
    }
}
