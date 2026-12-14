package com.bsb.newmobile.transaction.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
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

interface TransactionRemoteDataSource : RemoteDataSource {
    suspend fun getVirtualAccountCategories(): BaseResponse<VirtualAccountCategoriesResponse>
    suspend fun getVirtualAccounts(request: GetVirtualAccountsRequest): BaseResponse<VirtualAccountListResponse>
    suspend fun getVirtualAccountRecentTransactions(
        request: GetVirtualAccountRecentTransactionsRequest,
    ): BaseResponse<VirtualAccountRecentTransactionsResponse>

    suspend fun getVirtualAccountTransactionDetail(
        request: GetVirtualAccountTransactionDetailRequest,
    ): BaseResponse<VirtualAccountTransactionDetailResponse>

    suspend fun getVirtualAccountInquiry(
        request: VirtualAccountInquiryRequest,
    ): BaseResponse<VirtualAccountInquiryResponse>
}
