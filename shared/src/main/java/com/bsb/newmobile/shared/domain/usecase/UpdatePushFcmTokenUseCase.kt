package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.repository.DeviceRepository
import javax.inject.Inject

interface UpdatePushFcmTokenUseCase {
    suspend operator fun invoke(request: PushFcmTokenRequest): Result<PushFcmToken>
    suspend operator fun invoke(
        pushToken: String,
        platform: String = "ANDROID",
        permissionGranted: Boolean = true,
    ): Result<PushFcmToken>
}

class UpdatePushFcmTokenUseCaseImpl @Inject constructor(
    private val repository: DeviceRepository,
) : UpdatePushFcmTokenUseCase {

    override suspend fun invoke(request: PushFcmTokenRequest): Result<PushFcmToken> =
        repository.updatePushToken(request)

    override suspend fun invoke(
        pushToken: String,
        platform: String,
        permissionGranted: Boolean,
    ): Result<PushFcmToken> =
        repository.updatePushToken(pushToken, platform, permissionGranted)
}

typealias PushFcmTokenUseCase = UpdatePushFcmTokenUseCase
typealias PushFcmTokenUseCaseImpl = UpdatePushFcmTokenUseCaseImpl

