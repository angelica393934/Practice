package com.bsb.newmobile.core.di

import android.app.Application
import android.content.Context
import android.media.AudioManager
import com.bsb.newmobile.core.notification.FcmTokenProvider
import com.bsb.newmobile.core.notification.FcmTokenProviderImpl
import com.bsb.newmobile.core.notification.NotificationBuilder
import com.bsb.newmobile.core.notification.NotificationManager
import com.bsb.newmobile.core.notification.NotificationPermissionChecker
import com.bsb.newmobile.core.notification.NotificationPermissionCheckerImpl
import com.bsb.newmobile.core.storage.InMemoryStorage
import com.bsb.newmobile.core.utils.AppJson
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.ContextProvider
import com.bsb.newmobile.core.utils.JsonLoader
import com.bsb.newmobile.core.utils.LocationManager
import com.bsb.newmobile.core.utils.LocationTracker
import com.bsb.newmobile.core.utils.StatusBarTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideAppCoroutineScope(): CoroutineScope =
        CoroutineScope(Dispatchers.Default + SupervisorJob())

    @Provides
    @Singleton
    fun provideJson(): Json = AppJson

    @Provides
    @Singleton
    fun providesFusedLocationProviderClient(application: Application): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(application)

    @Provides
    @Singleton
    fun providesLocationTracker(
        fusedLocationProviderClient: FusedLocationProviderClient,
        @ApplicationContext context: Context
    ): LocationTracker =
        LocationManager(
            fusedLocationProviderClient = fusedLocationProviderClient,
            context = context,
        )

    @Provides
    fun provideLocationManager(@ApplicationContext context: Context): android.location.LocationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager

    @Singleton
    @Provides
    fun provideNotificationBuilder(@ApplicationContext context: Context): NotificationBuilder =
        NotificationBuilder(context)

    @Singleton
    @Provides
    fun provideNotificationManager(notificationBuilder: NotificationBuilder): NotificationManager =
        NotificationManager(notificationBuilder)

    @Singleton
    @Provides
    fun provideFcmTokenProvider(impl: FcmTokenProviderImpl): FcmTokenProvider = impl

    @Singleton
    @Provides
    fun provideNotificationPermissionChecker(impl: NotificationPermissionCheckerImpl): NotificationPermissionChecker = impl

    @Singleton
    @Provides
    fun provideCommonUtils(): CommonUtils = CommonUtils

    @Singleton
    @Provides
    fun provideContextProvider(@ApplicationContext context: Context): ContextProvider =
        ContextProvider(context)

//    @Provides
//    @Singleton
//    fun provideLanguageManager(
//        contextProvider: ContextProvider,
//        deviceStorage: DeviceStorage,
//        appScope: CoroutineScope,
//        dataStoreHandler: DataStoreHandler,
//    ): LanguageManager = LanguageManager(contextProvider, deviceStorage, appScope, dataStoreHandler)

    @Provides
    @Singleton
    fun provideInMemoryStore(): InMemoryStorage = InMemoryStorage

    @Provides
    @Singleton
    fun provideJsonLoader(@ApplicationContext context: Context): JsonLoader = JsonLoader(context)

    // Disabled: unused, and its SMS/call log/contact queries get flagged by security scans (MobSF).
//    @Provides
//    @Singleton
//    fun providePhoneBookManager(@ApplicationContext context: Context): PhoneBookManager =
//        PhoneBookManager(context.contentResolver)

    @Provides
    @Singleton
    fun provideStatusBarTheme(): StatusBarTheme = StatusBarTheme()


    @Provides
    @Singleton
    fun provideAudioManager(@ApplicationContext context: Context): AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
}
