package com.bsb.newmobile.accountsummary.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.shared.data.model.response.AccountTransactionsResponse
import com.bsb.newmobile.shared.data.model.response.TransactionHistoryResponse

interface TransactionHistoryRemoteDataSource : RemoteDataSource {
    suspend fun getTransactions(
        startDate: String? = null,
        endDate: String? = null,
        category: String? = null,
        direction: String? = null,
        status: String? = null,
        accountNumber: String? = null,
        query: String? = null,
        limit: Int = 20,
        skip: Int = 0,
    ): BaseResponse<TransactionHistoryResponse>

    suspend fun getAccountTransactions(
        accountNumber: String,
        startDate: String? = null,
        endDate: String? = null,
        type: String? = null,
        query: String? = null,
        limit: Int = 20,
        skip: Int = 0,
    ): BaseResponse<AccountTransactionsResponse>
}
