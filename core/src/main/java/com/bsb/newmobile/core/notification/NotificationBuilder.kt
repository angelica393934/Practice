package com.bsb.newmobile.core.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.bsb.newmobile.core.base.BaseNotificationBuilder
import timber.log.Timber
import javax.inject.Inject

class NotificationBuilder @Inject constructor(context: Context) : BaseNotificationBuilder(context) {
    companion object {
        const val MAIN_ACTIVITY = "com.bsb.newmobile.main.MainActivity"
        const val ACTION_OPEN_NOTIFICATION = "com.bsb.newmobile.action.OPEN_NOTIFICATION"
        const val DEEPLINK = "deeplink"
        const val IMAGE_URL = "image"
        const val TITLE = "title"
        const val BODY = "body"
    }

    fun createCommonNotification(remoteData: Map<String?, String?>): NotificationCompat.Builder {
        try {
            val deeplink = remoteData[DEEPLINK].orEmpty()
            Timber.d("Remote message: $remoteData")
            Timber.d("Deeplink: $deeplink")

            val intent = Intent(context, Class.forName(MAIN_ACTIVITY)).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                action = ACTION_OPEN_NOTIFICATION
                data = deeplink.toUri()
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE,
            )

            return getBaseNotificationBuilder(remoteData).setContentIntent(pendingIntent)
        } catch (e: Exception) {
            Timber.e(e)
            return getBaseNotificationBuilder(remoteData)
        }
    }
}
