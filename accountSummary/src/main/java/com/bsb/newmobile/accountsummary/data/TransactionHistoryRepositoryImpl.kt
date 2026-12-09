package com.bsb.newmobile.accountsummary.data

import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.bsb.newmobile.accountsummary.data.mapper.toDomain
import com.bsb.newmobile.accountsummary.data.remote.TransactionHistoryRemoteDataSource
import com.bsb.newmobile.accountsummary.domain.TransactionHistoryRepository
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.core.pagination.model.PagingResult
import com.bsb.newmobile.core.pagination.paginatedFlow
import com.bsb.newmobile.core.pagination.strategy.OffsetLimitStrategy
import com.bsb.newmobile.core.pagination.strategy.PagingRefreshPolicy
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionHistoryRepositoryImpl @Inject constructor(
    override val remoteDataSource: TransactionHistoryRemoteDataSource,
) : TransactionHistoryRepository {

    override fun getTransactions(
        startDate: String?,
        endDate: String?,
        category: String?,
        direction: String?,
        status: String?,
        accountNumber: String?,
        query: String?,
        pageSize: Int,
    ): Flow<PagingData<TransactionHistoryItem>> = paginatedFlow(
        strategy = OffsetLimitStrategy(PagingRefreshPolicy.RESET_TO_INITIAL),
        pagingConfig = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            prefetchDistance = 1,
            enablePlaceholders = false,
        ),
        fetch = { offset, limit ->
            val response = remoteDataSource.getTransactions(
                startDate = startDate,
                endDate = endDate,
                category = category,
                direction = direction,
                status = status,
                accountNumber = accountNumber,
                query = query,
                limit = limit,
                skip = offset,
            )
            val items = (response.data ?: response.payload)?.items.orEmpty()
            PagingResult(items = items)
        },
        mapper = { it.toDomain() },
    )

    override fun getAccountTransactions(
        accountNumber: String,
        startDate: String?,
        endDate: String?,
        type: String?,
        query: String?,
        pageSize: Int,
    ): Flow<PagingData<TransactionHistoryItem>> = paginatedFlow(
        strategy = OffsetLimitStrategy(PagingRefreshPolicy.RESET_TO_INITIAL),
        pagingConfig = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            prefetchDistance = 1,
            enablePlaceholders = false,
        ),
        fetch = { offset, limit ->
            val response = remoteDataSource.getAccountTransactions(
                accountNumber = accountNumber,
                startDate = startDate,
                endDate = endDate,
                type = type,
                query = query,
                limit = limit,
                skip = offset,
            )
            val responseData = response.data ?: response.payload
            val items = responseData?.items.orEmpty()
            val responseAccNum = responseData?.accountNumber ?: accountNumber
            PagingResult(items = items.map { item -> item to responseAccNum })
        },
        mapper = { (item, accNum) -> item.toDomain(fallbackAccountNumber = accNum) },
    )
}
