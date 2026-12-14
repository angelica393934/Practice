package com.bsb.newmobile.transaction.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountRecentTransactionsRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountTransactionDetailRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountsRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountInquiryRequest
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountInquiryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionDetailResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface TransactionApiClient {

    @POST("v1/virtual-accounts/categories")
    suspend fun getVirtualAccountCategories(): Response<BaseResponse<VirtualAccountCategoriesResponse>>

    @POST("v1/virtual-accounts")
    suspend fun getVirtualAccounts(
        @Body request: GetVirtualAccountsRequest,
    ): Response<BaseResponse<VirtualAccountListResponse>>

    // The spec says "virtual-account" (singular) here, unlike the other VA endpoints
    @POST("v1/virtual-account/transactions/recent")
    suspend fun getVirtualAccountRecentTransactions(
        @Body request: GetVirtualAccountRecentTransactionsRequest,
    ): Response<BaseResponse<VirtualAccountRecentTransactionsResponse>>

    // TODO(unconfirmed): proposed endpoint, see the VA ACK plan
    @POST("v1/virtual-accounts/transactions/detail")
    suspend fun getVirtualAccountTransactionDetail(
        @Body request: GetVirtualAccountTransactionDetailRequest,
    ): Response<BaseResponse<VirtualAccountTransactionDetailResponse>>

    // TODO(unconfirmed): proposed endpoint, see the VA inquiry plan
    @POST("v1/virtual-accounts/inquiry")
    suspend fun getVirtualAccountInquiry(
        @Body request: VirtualAccountInquiryRequest,
    ): Response<BaseResponse<VirtualAccountInquiryResponse>>
}
