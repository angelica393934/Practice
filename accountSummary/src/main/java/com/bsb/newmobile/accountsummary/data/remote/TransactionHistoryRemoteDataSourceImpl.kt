package com.bsb.newmobile.accountsummary.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.shared.data.model.response.AccountTransactionsResponse
import com.bsb.newmobile.shared.data.model.response.TransactionHistoryResponse
import com.bsb.newmobile.shared.data.remote.TransactionHistoryApiClient
import javax.inject.Inject

class TransactionHistoryRemoteDataSourceImpl @Inject constructor(
    private val apiClient: TransactionHistoryApiClient,
) : TransactionHistoryRemoteDataSource {

    override suspend fun getTransactions(
        startDate: String?,
        endDate: String?,
        category: String?,
        direction: String?,
        status: String?,
        accountNumber: String?,
        query: String?,
        limit: Int,
        skip: Int,
    ): BaseResponse<TransactionHistoryResponse> {
        return safeApiCall {
            apiClient.getTransactions(
                startDate = startDate,
                endDate = endDate,
                category = category,
                direction = direction,
                status = status,
                accountNumber = accountNumber,
                query = query,
                limit = limit,
                skip = skip,
            )
        }
    }

    override suspend fun getAccountTransactions(
        accountNumber: String,
        startDate: String?,
        endDate: String?,
        type: String?,
        query: String?,
        limit: Int,
        skip: Int,
    ): BaseResponse<AccountTransactionsResponse> {
        return safeApiCall {
            apiClient.getAccountTransactions(
                accountNumber = accountNumber,
                startDate = startDate,
                endDate = endDate,
                type = type,
                query = query,
                limit = limit,
                skip = skip,
            )
        }
    }
}
