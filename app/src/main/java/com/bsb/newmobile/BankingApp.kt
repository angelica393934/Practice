package com.bsb.newmobile

import android.app.Application
import com.bsb.newmobile.core.analytics.Analytics
import com.bsb.newmobile.core.config.NbsConfig
import com.bsb.newmobile.core.config.provider.ConfigProvider
import com.bsb.newmobile.core.utils.RemoteConfigProvider
import com.bsb.newmobile.security.AppSecurity
import com.google.crypto.tink.aead.AeadConfig
import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.messaging.messaging
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class BankingApp : Application() {

    @Inject
    lateinit var analytics: Analytics

    @Inject
    @RemoteConfigProvider
    lateinit var remoteConfigProvider: ConfigProvider

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        System.loadLibrary("sqlcipher")
        AeadConfig.register()
        initFirebase()
        AppSecurity.init(this)
    }

    private fun initFirebase() {
        Firebase.crashlytics.setCustomKey("flavor", BuildConfig.FLAVOR)
        analytics.initAnalyticsSession()
        NbsConfig.init(remoteConfigProvider)

        if (BuildConfig.DEBUG) {
            // log the FCM token so it can be used for "Send test message" in the Firebase console
            Firebase.messaging.token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.tag("FCM").d("token: ${task.result}")
                } else {
                    Timber.tag("FCM").w(task.exception, "Failed to fetch FCM token")
                }
            }
        }
    }
}
