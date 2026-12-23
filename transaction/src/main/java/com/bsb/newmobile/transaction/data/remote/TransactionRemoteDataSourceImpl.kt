package com.bsb.newmobile.transaction.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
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
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedItemResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionDetailResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountQuoteResponse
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

    override suspend fun quoteVirtualAccount(
        request: VirtualAccountQuoteRequest,
    ): BaseResponse<VirtualAccountQuoteResponse> {
        return safeApiCall { apiClient.quoteVirtualAccount(request) }
    }

    override suspend fun confirmVirtualAccount(
        idempotencyKey: String,
        request: ConfirmVirtualAccountRequest,
    ): BaseResponse<VirtualAccountConfirmResponse> {
        return safeApiCall { apiClient.confirmVirtualAccount(idempotencyKey, request) }
    }

    override suspend fun getVirtualAccountSavedList(
        request: GetVirtualAccountSavedListRequest,
    ): BaseResponse<VirtualAccountSavedListResponse> {
        return safeApiCall { apiClient.getVirtualAccountSavedList(request) }
    }

    override suspend fun editVirtualAccountSaved(
        request: EditVirtualAccountSavedRequest,
    ): BaseResponse<VirtualAccountSavedItemResponse> {
        return safeApiCall { apiClient.editVirtualAccountSaved(request) }
    }

    override suspend fun deleteVirtualAccountSaved(
        request: DeleteVirtualAccountSavedRequest,
    ): BaseResponse<DeleteVirtualAccountSavedResponse> {
        return safeApiCall { apiClient.deleteVirtualAccountSaved(request) }
    }
}
