package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.shared.data.model.request.AccountDetailRequest
import com.bsb.newmobile.shared.data.model.request.AccountStatementsRequest
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.response.ProfileResponse
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse

interface SharedRemoteDataSource : RemoteDataSource {
    suspend fun logout(): ApiResponse<Unit>
    suspend fun getProfile(): ApiResponse<ProfileResponse>
    suspend fun getAccounts(): BaseResponse<UserAccountListResponse>
    suspend fun getPrimaryAccount(): BaseResponse<UserAccountItemResponse>
    suspend fun setPrimaryAccount(accountNumber: String): BaseResponse<SetPrimaryAccountResponse>
    suspend fun getAccountDetail(request: AccountDetailRequest): BaseResponse<UserAccountItemResponse>
    suspend fun getAccountStatements(request: AccountStatementsRequest): BaseResponse<Unit>
    suspend fun getAccountStatementsPdf(request: AccountStatementsRequest): BaseResponse<Unit>
    suspend fun updatePushToken(request: PushFcmTokenRequest): ApiResponse<PushFcmTokenResponse>
}
