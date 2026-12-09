package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse

interface AccountRemoteDataSource : RemoteDataSource {
    suspend fun getAccounts(): BaseResponse<UserAccountListResponse>
    suspend fun getPrimaryAccount(): BaseResponse<UserAccountItemResponse>
    suspend fun setPrimaryAccount(accountNumber: String): BaseResponse<SetPrimaryAccountResponse>
}
