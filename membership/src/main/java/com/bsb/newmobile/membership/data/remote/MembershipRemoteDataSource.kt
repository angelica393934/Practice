package com.bsb.newmobile.membership.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.membership.data.model.request.LoginRequest
import com.bsb.newmobile.membership.data.model.response.CreateCredentialsDataResponse
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.model.response.SetLoginPinDataResponse

interface MembershipRemoteDataSource : RemoteDataSource {
    suspend fun login(request: LoginRequest): ApiResponse<LoginDataResponse>
    suspend fun createCredentials(
        userId: String,
        password: String
    ): ApiResponse<CreateCredentialsDataResponse>

    suspend fun setLoginPin(pin: String): ApiResponse<SetLoginPinDataResponse>
}
