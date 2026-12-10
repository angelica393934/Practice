package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.shared.data.model.request.AccountDetailRequest
import com.bsb.newmobile.shared.data.model.request.AccountStatementsRequest
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.request.SetPrimaryAccountRequest
import com.bsb.newmobile.shared.data.model.response.ProfileResponse
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse
import javax.inject.Inject

class SharedRemoteDataSourceImpl @Inject constructor(
    private val apiClient: SharedApiClient,
) : SharedRemoteDataSource {

    override suspend fun logout(): ApiResponse<Unit> {
        return safeApiCall { apiClient.logout() }
    }

    override suspend fun getProfile(): ApiResponse<ProfileResponse> {
        return safeApiCall { apiClient.getProfile() }
    }

    override suspend fun getAccounts(): BaseResponse<UserAccountListResponse> {
        return safeApiCall { apiClient.getAccounts() }
    }

    override suspend fun getPrimaryAccount(): BaseResponse<UserAccountItemResponse> {
        return safeApiCall { apiClient.getPrimaryAccount() }
    }

    override suspend fun setPrimaryAccount(accountNumber: String): BaseResponse<SetPrimaryAccountResponse> {
        return safeApiCall {
            apiClient.setPrimaryAccount(SetPrimaryAccountRequest(accountNumber = accountNumber))
        }
    }

    override suspend fun getAccountDetail(request: AccountDetailRequest): BaseResponse<UserAccountItemResponse> {
        return safeApiCall { apiClient.getAccountDetail(request) }
    }

    override suspend fun getAccountStatements(request: AccountStatementsRequest): BaseResponse<Unit> {
        return safeApiCall { apiClient.getAccountStatements(request) }
    }

    override suspend fun getAccountStatementsPdf(request: AccountStatementsRequest): BaseResponse<Unit> {
        return safeApiCall { apiClient.getAccountStatementsPdf(request) }
    }

    override suspend fun updatePushToken(request: PushFcmTokenRequest): ApiResponse<PushFcmTokenResponse> {
        return safeApiCall { apiClient.updatePushToken(request) }
    }
}
