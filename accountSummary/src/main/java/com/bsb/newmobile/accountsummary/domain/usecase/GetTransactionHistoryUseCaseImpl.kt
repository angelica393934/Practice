package com.bsb.newmobile.accountsummary.domain.usecase

import androidx.paging.PagingData
import com.bsb.newmobile.accountsummary.domain.TransactionHistoryRepository
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class GetTransactionHistoryUseCaseImpl @Inject constructor(
    private val repository: TransactionHistoryRepository,
) : GetTransactionHistoryUseCase {

    override operator fun invoke(
        startDate: String?,
        endDate: String?,
        category: String?,
        direction: String?,
        status: String?,
        accountNumber: String?,
        query: String?,
    ): Flow<PagingData<TransactionHistoryItem>> {
        val cleanAccount = accountNumber?.trim()
        if (cleanAccount == "-" || cleanAccount == "") {
            return flowOf(PagingData.empty())
        }

        return if (!cleanAccount.isNullOrBlank()) {
            repository.getAccountTransactions(
                accountNumber = cleanAccount,
                startDate = startDate,
                endDate = endDate,
                type = direction ?: category,
                query = query,
            )
        } else {
            repository.getTransactions(
                startDate = startDate,
                endDate = endDate,
                category = category,
                direction = direction,
                status = status,
                accountNumber = null,
                query = query,
            )
        }
    }
}
