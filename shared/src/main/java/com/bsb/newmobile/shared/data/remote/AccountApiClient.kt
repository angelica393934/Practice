package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.shared.data.model.request.SetPrimaryAccountRequest
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT

interface AccountApiClient {

    @GET("v1/accounts")
    suspend fun getAccounts(): Response<BaseResponse<UserAccountListResponse>>

    @GET("v1/accounts/primary")
    suspend fun getPrimaryAccount(): Response<BaseResponse<UserAccountItemResponse>>

    @PUT("v1/accounts/primary")
    suspend fun setPrimaryAccount(
        @Header("Authorization") authorization: String? = null,
        @Header("X-App-Version") appVersion: String? = null,
        @Header("X-Device-Id") deviceId: String? = null,
        @Header("X-Mock") mock: String? = null,
        @Body request: SetPrimaryAccountRequest,
    ): Response<BaseResponse<SetPrimaryAccountResponse>>
}
