package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface GetVirtualAccountRecentTransactionsUseCase {
    suspend operator fun invoke(): List<VirtualAccountTransaction>
}

class GetVirtualAccountRecentTransactionsUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : GetVirtualAccountRecentTransactionsUseCase {

    override suspend fun invoke(): List<VirtualAccountTransaction> {
        return repository.getVirtualAccountRecentTransactions()
    }
}
