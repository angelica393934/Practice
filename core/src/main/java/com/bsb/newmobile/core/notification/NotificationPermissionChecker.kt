package com.bsb.newmobile.core.notification

import androidx.core.app.NotificationManagerCompat
import com.bsb.newmobile.core.utils.ContextProvider
import javax.inject.Inject

interface NotificationPermissionChecker {
    fun isPermissionGranted(): Boolean
}

class NotificationPermissionCheckerImpl @Inject constructor(
    private val contextProvider: ContextProvider,
) : NotificationPermissionChecker {
    override fun isPermissionGranted(): Boolean =
        NotificationManagerCompat.from(contextProvider.getContext()).areNotificationsEnabled()
}

