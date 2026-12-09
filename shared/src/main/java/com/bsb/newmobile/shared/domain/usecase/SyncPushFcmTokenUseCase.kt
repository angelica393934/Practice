package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.core.notification.FcmTokenProvider
import com.bsb.newmobile.core.notification.NotificationPermissionChecker
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import timber.log.Timber
import javax.inject.Inject

interface SyncPushFcmTokenUseCase {
    suspend operator fun invoke(): Result<PushFcmToken>
}

class SyncPushFcmTokenUseCaseImpl @Inject constructor(
    private val updatePushFcmTokenUseCase: UpdatePushFcmTokenUseCase,
    private val fcmTokenProvider: FcmTokenProvider,
    private val notificationPermissionChecker: NotificationPermissionChecker,
) : SyncPushFcmTokenUseCase {

    override suspend fun invoke(): Result<PushFcmToken> = runCatching {
        val token = fcmTokenProvider.getPushToken()
        if (token.isNullOrEmpty()) {
            Timber.w("SyncPushFcmTokenUseCase: FCM token is null or empty")
            return@runCatching PushFcmToken(registered = false)
        }
        val permissionGranted = notificationPermissionChecker.isPermissionGranted()
        val result = updatePushFcmTokenUseCase(
            pushToken = token,
            platform = "ANDROID",
            permissionGranted = permissionGranted,
        )
        result.getOrThrow()
    }.onFailure { error ->
        Timber.e(error, "SyncPushFcmTokenUseCase: Failed to sync push token")
    }
}
