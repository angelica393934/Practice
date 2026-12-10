package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface GetVirtualAccountTransactionDetailUseCase {
    suspend operator fun invoke(transactionId: String): VirtualAccountTransactionDetail
}

class GetVirtualAccountTransactionDetailUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : GetVirtualAccountTransactionDetailUseCase {

    override suspend fun invoke(transactionId: String): VirtualAccountTransactionDetail {
        return repository.getVirtualAccountTransactionDetail(transactionId)
    }
}
