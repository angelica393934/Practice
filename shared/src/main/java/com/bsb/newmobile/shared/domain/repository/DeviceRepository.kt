package com.bsb.newmobile.shared.domain.repository

import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.domain.model.PushFcmToken

interface DeviceRepository : BaseRepository {
    suspend fun updatePushToken(request: PushFcmTokenRequest): Result<PushFcmToken>
    suspend fun updatePushToken(
        pushToken: String,
        platform: String = "ANDROID",
        permissionGranted: Boolean = true,
    ): Result<PushFcmToken>
}

