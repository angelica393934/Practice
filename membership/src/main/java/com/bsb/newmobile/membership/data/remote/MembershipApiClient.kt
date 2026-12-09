package com.bsb.newmobile.membership.data.remote

import com.bsb.newmobile.corenetwork.interceptor.ActivationAuth
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import com.bsb.newmobile.membership.data.model.request.CreateCredentialsRequest
import com.bsb.newmobile.membership.data.model.request.LoginRequest
import com.bsb.newmobile.membership.data.model.request.SetLoginPinRequest
import com.bsb.newmobile.membership.data.model.response.CreateCredentialsDataResponse
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.model.response.SetLoginPinDataResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

interface MembershipApiClient {
    @POST("v1/auth/login")
    suspend fun login(
        @Header(HeaderKeys.TIMESTAMP) timestamp: String,
        @Header(HeaderKeys.NONCE) nonce: String,
        @Header(HeaderKeys.SIGNATURE) signature: String,
        @Body request: LoginRequest
    ): Response<ApiResponse<LoginDataResponse>>

    @ActivationAuth
    @POST("v1/auth/activation/credentials")
    suspend fun createCredentials(
        @Body request: CreateCredentialsRequest
    ): Response<ApiResponse<CreateCredentialsDataResponse>>

    @PUT("v1/auth/login-pin")
    suspend fun setLoginPin(
        @Header(HeaderKeys.TIMESTAMP) timestamp: String,
        @Header(HeaderKeys.NONCE) nonce: String,
        @Header(HeaderKeys.SIGNATURE) signature: String,
        @Body request: SetLoginPinRequest
    ): Response<ApiResponse<SetLoginPinDataResponse>>
}
