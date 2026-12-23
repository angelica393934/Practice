package com.bsb.newmobile.transaction.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transaction.data.model.request.ConfirmVirtualAccountRequest
import com.bsb.newmobile.transaction.data.model.request.DeleteVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.EditVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountRecentTransactionsRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountSavedListRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountTransactionDetailRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountsRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountInquiryRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountQuoteRequest
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountInquiryResponse
import com.bsb.newmobile.transaction.data.model.response.DeleteVirtualAccountSavedResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountConfirmResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountQuoteResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedItemResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionDetailResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface TransactionApiClient {

    @POST("v1/virtual-accounts/categories")
    suspend fun getVirtualAccountCategories(): Response<BaseResponse<VirtualAccountCategoriesResponse>>

    @POST("v1/virtual-accounts/list")
    suspend fun getVirtualAccounts(
        @Body request: GetVirtualAccountsRequest,
    ): Response<BaseResponse<VirtualAccountListResponse>>

    @POST("v1/virtual-accounts/transactions/recent")
    suspend fun getVirtualAccountRecentTransactions(
        @Body request: GetVirtualAccountRecentTransactionsRequest,
    ): Response<BaseResponse<VirtualAccountRecentTransactionsResponse>>

    @POST("v1/virtual-accounts/transactions/detail")
    suspend fun getVirtualAccountTransactionDetail(
        @Body request: GetVirtualAccountTransactionDetailRequest,
    ): Response<BaseResponse<VirtualAccountTransactionDetailResponse>>

    @POST("v1/virtual-accounts/inquiry")
    suspend fun getVirtualAccountInquiry(
        @Body request: VirtualAccountInquiryRequest,
    ): Response<BaseResponse<VirtualAccountInquiryResponse>>

    @POST("v1/virtual-accounts/quote")
    suspend fun quoteVirtualAccount(
        @Body request: VirtualAccountQuoteRequest,
    ): Response<BaseResponse<VirtualAccountQuoteResponse>>

    @POST("v1/virtual-accounts/confirm")
    suspend fun confirmVirtualAccount(
        @Header("idempotencyKey") idempotencyKey: String,
        @Body request: ConfirmVirtualAccountRequest,
    ): Response<BaseResponse<VirtualAccountConfirmResponse>>

    @POST("v1/virtual-accounts/saved")
    suspend fun getVirtualAccountSavedList(
        @Body request: GetVirtualAccountSavedListRequest,
    ): Response<BaseResponse<VirtualAccountSavedListResponse>>

    @POST("v1/virtual-accounts/saved/edit")
    suspend fun editVirtualAccountSaved(
        @Body request: EditVirtualAccountSavedRequest,
    ): Response<BaseResponse<VirtualAccountSavedItemResponse>>

    @POST("v1/virtual-accounts/saved/delete")
    suspend fun deleteVirtualAccountSaved(
        @Body request: DeleteVirtualAccountSavedRequest,
    ): Response<BaseResponse<DeleteVirtualAccountSavedResponse>>
}
