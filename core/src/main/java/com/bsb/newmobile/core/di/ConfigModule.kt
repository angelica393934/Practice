package com.bsb.newmobile.core.di

import android.content.Context
import com.bsb.newmobile.core.config.ConfigDefaults
import com.bsb.newmobile.core.config.provider.ConfigProvider
import com.bsb.newmobile.core.config.provider.FirebaseConfigProvider
import com.bsb.newmobile.core.config.provider.LocalConfigProvider
import com.bsb.newmobile.core.utils.FeatureFlagProvider
import com.bsb.newmobile.core.utils.RemoteConfigProvider
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ConfigModule {
    private const val SIXTY_MILLIS = 60000L

    @Provides
    @Singleton
    fun provideFirebaseConfig(json: Json, configDefaults: ConfigDefaults): FirebaseConfigProvider =
        FirebaseConfigProvider(Firebase.remoteConfig, json, configDefaults)

    @Provides
    @Singleton
    fun provideLocalConfig(context: Context, json: Json): LocalConfigProvider = LocalConfigProvider(context, json)

//    // TODO: Replace with real credentials
//    @Provides
//    @Singleton
//    fun provideUnleashConfig(context: Context): UnleashConfigProvider = UnleashConfigProvider(
//        unleash = DefaultUnleash(
//            androidContext = context,
//            unleashConfig = UnleashConfig
//                .newBuilder(appName = "test-android-app")
//                .proxyUrl("https://unleash.danamon.co.id/api/frontend")
//                .clientKey("default:development.unleash-insecure-frontend-api-token")
//                .pollingStrategy
//                .interval(SIXTY_MILLIS)
//                .localStorageConfig
//                .enabled(true)
//                .metricsStrategy
//                .interval(SIXTY_MILLIS)
//                .httpClient(
//                    OkHttpClient
//                        .Builder()
//                        .addInterceptor(ChuckerInterceptor(context))
//                        .build(),
//                ).build(),
//        ),
//    )

    @Provides
    @FeatureFlagProvider
    @Singleton
    fun provideFeatureFlagConfigProvider(
        firebaseConfigProvider: FirebaseConfigProvider,
        localConfigProvider: LocalConfigProvider
    ): ConfigProvider = localConfigProvider
//        FlavorType.provideByFlavor(
//        dev = { localConfigProvider },
//        staging = { firebaseConfigProvider },
//        prod = { firebaseConfigProvider },
//    )

    @Provides
    @RemoteConfigProvider
    @Singleton
    fun provideRemoteConfigConfigProvider(
        firebaseConfigProvider: FirebaseConfigProvider,
    ): ConfigProvider = firebaseConfigProvider
}
