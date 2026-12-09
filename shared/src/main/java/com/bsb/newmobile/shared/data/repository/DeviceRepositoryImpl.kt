package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.shared.data.mapper.toDomain
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.remote.DeviceRemoteDataSource
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.repository.DeviceRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class DeviceRepositoryImpl @Inject constructor(
    override val remoteDataSource: DeviceRemoteDataSource,
) : DeviceRepository {

    override suspend fun updatePushToken(request: PushFcmTokenRequest): Result<PushFcmToken> = runCatching {
        val response = remoteDataSource.updatePushToken(request)
        response.data.toDomain()
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun updatePushToken(
        pushToken: String,
        platform: String,
        permissionGranted: Boolean,
    ): Result<PushFcmToken> = updatePushToken(
        PushFcmTokenRequest(
            pushToken = pushToken,
            platform = platform,
            permissionGranted = permissionGranted,
        )
    )
}

