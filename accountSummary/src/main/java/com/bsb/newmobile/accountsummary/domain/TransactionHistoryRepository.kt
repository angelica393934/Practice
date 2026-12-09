package com.bsb.newmobile.accountsummary.domain

import androidx.paging.PagingData
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.core.base.BaseRepository
import kotlinx.coroutines.flow.Flow

interface TransactionHistoryRepository : BaseRepository {
    fun getTransactions(
        startDate: String? = null,
        endDate: String? = null,
        category: String? = null,
        direction: String? = null,
        status: String? = null,
        accountNumber: String? = null,
        query: String? = null,
        pageSize: Int = 20,
    ): Flow<PagingData<TransactionHistoryItem>>

    fun getAccountTransactions(
        accountNumber: String,
        startDate: String? = null,
        endDate: String? = null,
        type: String? = null,
        query: String? = null,
        pageSize: Int = 20,
    ): Flow<PagingData<TransactionHistoryItem>>
}
