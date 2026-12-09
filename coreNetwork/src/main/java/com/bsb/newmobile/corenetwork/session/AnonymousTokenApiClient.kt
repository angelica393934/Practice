package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.corenetwork.interceptor.NoSessionAuth
import com.bsb.newmobile.corenetwork.interceptor.RetryOnConnectionLost
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.POST

interface AnonymousTokenApiClient {
    @NoSessionAuth
    @RetryOnConnectionLost
    @POST("v1/auth/sessions/anonymous")
    suspend fun generateAnonymousSession(
        @Header("Authorization") basicAuth: String
    ): Response<ApiResponse<AnonymousSessionDataResponse>>

    // Same call for flows that must finish offline, e.g. logout, so it never waits on the user
    @NoSessionAuth
    @POST("v1/auth/sessions/anonymous")
    suspend fun generateAnonymousSessionWithoutRetry(
        @Header("Authorization") basicAuth: String
    ): Response<ApiResponse<AnonymousSessionDataResponse>>
}
