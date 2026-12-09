package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.PUT

interface DeviceApiClient {

    @PUT("v1/devices/push-token")
    suspend fun updatePushToken(
        @Body request: PushFcmTokenRequest,
    ): Response<ApiResponse<PushFcmTokenResponse>>
}

