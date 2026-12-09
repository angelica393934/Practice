package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.shared.data.model.response.AccountTransactionsResponse
import com.bsb.newmobile.shared.data.model.response.TransactionHistoryResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionHistoryApiClient {

    @GET("v1/transfers")
    suspend fun getTransactions(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("category") category: String? = null,
        @Query("direction") direction: String? = null,
        @Query("status") status: String? = null,
        @Query("accountNumber") accountNumber: String? = null,
        @Query("q") query: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("skip") skip: Int = 0,
    ): Response<BaseResponse<TransactionHistoryResponse>>

    @GET("v1/accounts/{accountNumber}/transactions")
    suspend fun getAccountTransactions(
        @Path("accountNumber") accountNumber: String,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("type") type: String? = null,
        @Query("q") query: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("skip") skip: Int = 0,
    ): Response<BaseResponse<AccountTransactionsResponse>>
}
