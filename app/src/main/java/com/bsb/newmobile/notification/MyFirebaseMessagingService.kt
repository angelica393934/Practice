package com.bsb.newmobile.notification

import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.bsb.newmobile.core.analytics.Analytics
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.error.AppException
import com.bsb.newmobile.core.eventbus.event.NotificationData
import com.bsb.newmobile.core.eventbus.event.SilentPushEvent
import com.bsb.newmobile.core.eventbus.event.SilentPushEventHandler
import com.bsb.newmobile.core.extensions.orTrue
import com.bsb.newmobile.core.notification.NotificationBuilder
import com.bsb.newmobile.core.notification.NotificationManager
import com.bsb.newmobile.core.notification.NotificationPermissionChecker
import com.bsb.newmobile.core.notification.parseCustomActions
import com.bsb.newmobile.core.notification.toNotificationData
import com.bsb.newmobile.core.storage.NotificationStorage
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.shared.domain.usecase.UpdatePushFcmTokenUseCase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var json: Json

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var analytics: Analytics

    @Inject
    lateinit var silentPushEventBusHandler: SilentPushEventHandler

    @Inject
    lateinit var notificationStorage: NotificationStorage

    @Inject
    lateinit var notificationPermissionChecker: NotificationPermissionChecker

    @Inject
    lateinit var updatePushFcmTokenUseCase: UpdatePushFcmTokenUseCase

    @Inject
    lateinit var securedPreferenceDataStore: SecuredPreferenceDataStore

    /**
     * Called if the FCM registration token is updated. This may occur if the security of
     * the previous token had been compromised. Note that this is called when the
     * FCM registration token is initially generated so this is where you would retrieve the token.
     */
    @Deprecated("Overriding member in FirebaseMessagingService", ReplaceWith("onNewToken(token)"))
    override fun onNewToken(token: String) {
        Timber.i("onNewToken: $token")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                notificationStorage.setFcmToken(token)
                // Only a logged in session has a refresh token. Without one the token stays in
                // storage and SyncPushFcmTokenUseCase registers it after login or create MPIN.
                if (securedPreferenceDataStore.get(TokenKeys.REFRESH_TOKEN).isNullOrEmpty()) {
                    Timber.i("onNewToken::Not logged in, skip storing push token on server")
                    return@launch
                }
                val permissionGranted = try {
                    notificationPermissionChecker.isPermissionGranted()
                } catch (e: Exception) {
                    NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()
                }
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = permissionGranted
                ).onSuccess {
                    Timber.i("onNewToken::Push token successfully stored on server: $it")
                }.onFailure { error ->
                    Timber.w(error, "onNewToken::Failed to store push token on server")
                }
            } catch (e: Exception) {
                Timber.e(e, "onNewToken::Exception while storing push token")
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Timber.i("onMessageReceived::firebaseMessage: $remoteMessage")
        Timber.i("onMessageReceived::data: ${remoteMessage.data}")

        val notificationData = remoteMessage.toNotificationData(json)

        Timber.i("onMessageReceived::notificationData: $notificationData")

        notificationData?.let { notification ->
            when {
                notification.isShowNotification.orTrue() -> {
                    showNotification(remoteMessage)
                }

                else -> {
                    Timber.i("onMessageReceived::notification not shown, no topic match or isShowNotification is false")
                }
            }

            if (notification.customActions != null) {
                val customAction = parseCustomActions(notification.customActions, json) ?: return

                CoroutineScope(Dispatchers.IO).launch {
                    silentPushEventBusHandler.publish(
                        SilentPushEvent(
                            message = customAction.actionType.orEmpty(),
                            deeplink = notification.deeplink,
                            notificationData = NotificationData(
                                title = customAction.actionParameters?.get("title").orEmpty(),
                                desc = customAction.actionParameters?.get("desc").orEmpty(),
                                type = customAction.actionParameters?.get("type").orEmpty(),
                            ),
                        ),
                    )
                }
            }
        }
    }

    private fun showNotification(remoteMessage: RemoteMessage) {
        remoteMessage.data.let { data ->
            notificationManager.sendNotification(
                applicationContext,
                data,
            )
        }
    }

    @Suppress("DEPRECATION")
    override fun handleIntent(intent: Intent) {
        try {
            if (intent.action == FCM_NEW_TOKEN) {
                super.handleIntent(intent)
                return
            }
            val extras = intent.extras
            if (extras != null && !extras.isEmpty) {
                val builder = RemoteMessage.Builder("MyFirebaseMessagingService")

                // keep title/body of notification payloads (e.g. Firebase console test messages)
                extras.getString(GCM_NOTIFICATION_TITLE)
                    ?.let { builder.addData(NotificationBuilder.TITLE, it) }
                extras.getString(GCM_NOTIFICATION_BODY)
                    ?.let { builder.addData(NotificationBuilder.BODY, it) }

                extras.keySet().forEach { key ->
                    if (!key.startsWith("google.") && !key.startsWith("gcm.")) {
                        extras.getString(key)?.let { value ->
                            builder.addData(key, value)
                        } ?: Timber.w("Value for key '$key' is null or not a String, skipping.")
                    }
                }

                extras.getString("token")?.let { token ->
                    onNewToken(token)
                }

                onMessageReceived(builder.build())
            } else {
                super.handleIntent(intent)
            }
        } catch (e: AppException) {
            Timber.e(e, "Error handling intent")
            super.handleIntent(intent)
        }
    }

    private companion object {
        const val GCM_NOTIFICATION_TITLE = "gcm.notification.title"
        const val GCM_NOTIFICATION_BODY = "gcm.notification.body"
        const val FCM_NEW_TOKEN = "com.google.firebase.messaging.NEW_TOKEN"
    }
}
