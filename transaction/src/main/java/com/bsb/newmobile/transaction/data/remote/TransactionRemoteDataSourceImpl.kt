package com.bsb.newmobile.transaction.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountRecentTransactionsRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountTransactionDetailRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountsRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountInquiryRequest
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountInquiryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionDetailResponse
import javax.inject.Inject

class TransactionRemoteDataSourceImpl @Inject constructor(
    private val apiClient: TransactionApiClient,
) : TransactionRemoteDataSource {

    override suspend fun getVirtualAccountCategories(): BaseResponse<VirtualAccountCategoriesResponse> {
        return safeApiCall { apiClient.getVirtualAccountCategories() }
    }

    override suspend fun getVirtualAccounts(request: GetVirtualAccountsRequest): BaseResponse<VirtualAccountListResponse> {
        return safeApiCall { apiClient.getVirtualAccounts(request) }
    }

    override suspend fun getVirtualAccountRecentTransactions(
        request: GetVirtualAccountRecentTransactionsRequest,
    ): BaseResponse<VirtualAccountRecentTransactionsResponse> {
        return safeApiCall { apiClient.getVirtualAccountRecentTransactions(request) }
    }

    override suspend fun getVirtualAccountTransactionDetail(
        request: GetVirtualAccountTransactionDetailRequest,
    ): BaseResponse<VirtualAccountTransactionDetailResponse> {
        return safeApiCall { apiClient.getVirtualAccountTransactionDetail(request) }
    }

    override suspend fun getVirtualAccountInquiry(
        request: VirtualAccountInquiryRequest,
    ): BaseResponse<VirtualAccountInquiryResponse> {
        return safeApiCall { apiClient.getVirtualAccountInquiry(request) }
    }
}
