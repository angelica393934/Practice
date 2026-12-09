package com.bsb.newmobile.core.base

import android.content.Context
import androidx.core.app.NotificationCompat
import com.bsb.newmobile.core.notification.NotificationBuilder.Companion.BODY
import com.bsb.newmobile.core.notification.NotificationBuilder.Companion.TITLE

abstract class BaseNotificationBuilder(protected val context: Context) {
    protected fun getBaseNotificationBuilder(remoteData: Map<String?, String?>): NotificationCompat.Builder {
//        val notificationColor = context.getColor(R.color.notification_color)
        return NotificationCompat
//            .Builder(context, context.getString(R.string.notification_channel_id))
            .Builder(context, "channelId")
            // TODO: replace with a dedicated monochrome R.drawable.ic_notification
            .setSmallIcon(context.applicationInfo.icon)
//            .setColor(notificationColor)
            .setContentTitle(remoteData[TITLE])
            .setContentText(remoteData[BODY])
            .setStyle(NotificationCompat.BigTextStyle().bigText(remoteData[BODY]))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
    }
}
