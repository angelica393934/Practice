package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.shared.data.model.request.SetPrimaryAccountRequest
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse
import javax.inject.Inject

class AccountRemoteDataSourceImpl @Inject constructor(
    private val apiClient: AccountApiClient,
) : AccountRemoteDataSource {

    override suspend fun getAccounts(): BaseResponse<UserAccountListResponse> {
        return safeApiCall { apiClient.getAccounts() }
    }

    override suspend fun getPrimaryAccount(): BaseResponse<UserAccountItemResponse> {
        return safeApiCall { apiClient.getPrimaryAccount() }
    }

    override suspend fun setPrimaryAccount(accountNumber: String): BaseResponse<SetPrimaryAccountResponse> {
        return safeApiCall {
            apiClient.setPrimaryAccount(request = SetPrimaryAccountRequest(accountNumber = accountNumber))
        }
    }
}
