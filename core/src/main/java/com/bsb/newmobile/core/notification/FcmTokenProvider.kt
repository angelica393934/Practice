package com.bsb.newmobile.core.notification

import com.bsb.newmobile.core.storage.NotificationStorage
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume

interface FcmTokenProvider {
    suspend fun getPushToken(): String?
}

class FcmTokenProviderImpl @Inject constructor(
    private val notificationStorage: NotificationStorage,
) : FcmTokenProvider {

    override suspend fun getPushToken(): String? = try {
        suspendCancellableCoroutine { continuation ->
            Firebase.messaging.token.addOnCompleteListener { task ->
                if (continuation.isActive) {
                    if (task.isSuccessful && !task.result.isNullOrEmpty()) {
                        val token = task.result
                        continuation.resume(token)
                    } else {
                        continuation.resume(notificationStorage.getFcmToken())
                    }
                }
            }
        }
    } catch (e: Exception) {
        Timber.w(e, "Failed to get FCM token from Firebase, fallback to NotificationStorage")
        notificationStorage.getFcmToken()
    }
}

