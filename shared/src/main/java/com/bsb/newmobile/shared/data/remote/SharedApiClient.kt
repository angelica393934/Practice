package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.interceptor.IgnoreSessionExpiry
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.shared.data.model.request.AccountDetailRequest
import com.bsb.newmobile.shared.data.model.request.AccountStatementsRequest
import com.bsb.newmobile.shared.data.model.request.GetAccountTransactionsRequest
import com.bsb.newmobile.shared.data.model.request.GetTransactionsRequest
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.request.SetPrimaryAccountRequest
import com.bsb.newmobile.shared.data.model.response.AccountTransactionsResponse
import com.bsb.newmobile.shared.data.model.response.ProfileResponse
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.TransactionHistoryResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SharedApiClient {

    @IgnoreSessionExpiry
    @POST("v1/auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @POST("v2/profile")
    suspend fun getProfile(): Response<ApiResponse<ProfileResponse>>

    @POST("v2/accounts/list")
    suspend fun getAccounts(): Response<BaseResponse<UserAccountListResponse>>

    @POST("v2/accounts/primary/get")
    suspend fun getPrimaryAccount(): Response<BaseResponse<UserAccountItemResponse>>

    @POST("v2/accounts/primary/set")
    suspend fun setPrimaryAccount(
        @Body request: SetPrimaryAccountRequest,
    ): Response<BaseResponse<SetPrimaryAccountResponse>>

    @POST("v2/accounts/detail")
    suspend fun getAccountDetail(
        @Body request: AccountDetailRequest,
    ): Response<BaseResponse<UserAccountItemResponse>>

    @POST("v2/accounts/statements")
    suspend fun getAccountStatements(
        @Body request: AccountStatementsRequest,
    ): Response<BaseResponse<Unit>>

    @POST("v2/accounts/statements/pdf")
    suspend fun getAccountStatementsPdf(
        @Body request: AccountStatementsRequest,
    ): Response<BaseResponse<Unit>>

    @POST("v2/devices/push-token")
    suspend fun updatePushToken(
        @Body request: PushFcmTokenRequest,
    ): Response<ApiResponse<PushFcmTokenResponse>>

    @POST("v2/transfers/list")
    suspend fun getTransactions(
        @Body request: GetTransactionsRequest = GetTransactionsRequest(),
    ): Response<BaseResponse<TransactionHistoryResponse>>

    @POST("v2/accounts/transactions")
    suspend fun getAccountTransactions(
        @Body request: GetAccountTransactionsRequest,
    ): Response<BaseResponse<AccountTransactionsResponse>>
}
