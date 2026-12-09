package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.corenetwork.interceptor.IgnoreSessionExpiry
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.shared.data.model.response.ProfileResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST

interface SharedApiClient {
    @IgnoreSessionExpiry
    @POST("v1/auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET("v1/profile")
    suspend fun getProfile(): Response<ApiResponse<ProfileResponse>>
}
