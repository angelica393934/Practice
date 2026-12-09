package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.request.RefreshTokenRequest
import com.bsb.newmobile.corenetwork.model.response.RefreshTokenDataResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshTokenApiClient {
    @POST("v1/auth/token/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<ApiResponse<RefreshTokenDataResponse>>
}
