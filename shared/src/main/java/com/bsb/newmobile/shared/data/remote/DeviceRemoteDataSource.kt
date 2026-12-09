package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse

interface DeviceRemoteDataSource : RemoteDataSource {
    suspend fun updatePushToken(request: PushFcmTokenRequest): ApiResponse<PushFcmTokenResponse>
}

