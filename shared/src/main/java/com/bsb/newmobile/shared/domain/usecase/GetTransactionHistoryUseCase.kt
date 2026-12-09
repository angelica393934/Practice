package com.bsb.newmobile.shared.domain.usecase

import androidx.paging.PagingData
import com.bsb.newmobile.shared.domain.model.TransactionHistoryItem
import kotlinx.coroutines.flow.Flow

interface GetTransactionHistoryUseCase {
    operator fun invoke(
        startDate: String? = null,
        endDate: String? = null,
        category: String? = null,
        direction: String? = null,
        status: String? = null,
        accountNumber: String? = null,
        query: String? = null,
    ): Flow<PagingData<TransactionHistoryItem>>
}
