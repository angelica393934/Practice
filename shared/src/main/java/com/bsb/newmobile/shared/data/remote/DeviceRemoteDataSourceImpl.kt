package com.bsb.newmobile.shared.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import javax.inject.Inject

class DeviceRemoteDataSourceImpl @Inject constructor(
    private val apiClient: DeviceApiClient,
) : DeviceRemoteDataSource {

    override suspend fun updatePushToken(request: PushFcmTokenRequest): ApiResponse<PushFcmTokenResponse> {
        return safeApiCall { apiClient.updatePushToken(request) }
    }
}

