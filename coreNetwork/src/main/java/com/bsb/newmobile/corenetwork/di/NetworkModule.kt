package com.bsb.newmobile.corenetwork.di

import android.content.Context
import com.bsb.newmobile.core.utils.ContextProvider
import com.bsb.newmobile.corenetwork.BuildConfig
import com.bsb.newmobile.corenetwork.core.OkHttpClientFactory
import com.bsb.newmobile.corenetwork.encryption.PayloadEncryptor
import com.bsb.newmobile.corenetwork.helper.ConnectivityChecker
import com.bsb.newmobile.corenetwork.helper.ConnectivityCheckerImpl
import com.bsb.newmobile.corenetwork.helper.ssl.DynamicSSLProvider
import com.bsb.newmobile.corenetwork.helper.ssl.DynamicSSLProviderImpl
import com.bsb.newmobile.corenetwork.interceptor.AnalyticsInterceptor
import com.bsb.newmobile.corenetwork.interceptor.ConnectivityInterceptor
import com.bsb.newmobile.corenetwork.interceptor.DynamicPinningInterceptor
import com.bsb.newmobile.corenetwork.interceptor.ApiVersionInterceptor
import com.bsb.newmobile.corenetwork.interceptor.HeaderInterceptor
import com.bsb.newmobile.corenetwork.interceptor.NonJsonResponseInterceptor
import com.bsb.newmobile.corenetwork.interceptor.PayloadEncryptionInterceptor
import com.bsb.newmobile.corenetwork.interceptor.SessionInterceptor
import com.bsb.newmobile.corenetwork.interceptor.TokenRefreshInterceptor
import com.bsb.newmobile.corenetwork.session.AnonymousTokenApiClient
import com.bsb.newmobile.corenetwork.session.AnonymousTokenGenerator
import com.bsb.newmobile.corenetwork.session.AnonymousTokenGeneratorImpl
import com.bsb.newmobile.corenetwork.session.RefreshTokenApiClient
import com.bsb.newmobile.corenetwork.session.SessionStore
import com.bsb.newmobile.corenetwork.session.SessionStoreImpl
import com.bsb.newmobile.corenetwork.session.TokenRefresher
import com.bsb.newmobile.corenetwork.session.TokenRefresherImpl
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object NetworkModule {
    private const val CHUCKER_MAX_CONTENT_LENGTH = 250000L

    @Provides
    @Singleton
    fun provideOkHttpClient(
        analyticsInterceptor: AnalyticsInterceptor,
        connectivityInterceptor: ConnectivityInterceptor,
        nonJsonResponseInterceptor: NonJsonResponseInterceptor,
        headerInterceptor: HeaderInterceptor,
        sessionInterceptor: SessionInterceptor,
        apiVersionInterceptor: ApiVersionInterceptor,
        payloadEncryptionInterceptor: PayloadEncryptionInterceptor,
        tokenRefreshInterceptor: TokenRefreshInterceptor,
        chuckerInterceptor: ChuckerInterceptor,
        dynamicPinningInterceptor: DynamicPinningInterceptor,
    ): OkHttpClient {
        val interceptors = buildList {
            add(analyticsInterceptor)
            add(connectivityInterceptor)
            add(nonJsonResponseInterceptor)
            add(headerInterceptor)
            add(sessionInterceptor)
            add(tokenRefreshInterceptor)
            // Before Chucker so it logs the /v3 URL actually called
            add(apiVersionInterceptor)
            if (BuildConfig.DEBUG) {
                add(chuckerInterceptor)
            }
            // Innermost so a token-refresh retry is sealed again and Chucker logs plain JSON
            add(payloadEncryptionInterceptor)
        }

        return OkHttpClientFactory.create(
            interceptors = interceptors,
            networkInterceptors = listOf(dynamicPinningInterceptor),
            showDebugLog = BuildConfig.DEBUG,
        )
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        json: Json,
        okHttpClient: OkHttpClient
    ): Retrofit = buildRetrofit(json, okHttpClient)

    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshOkHttpClient(
        analyticsInterceptor: AnalyticsInterceptor,
        nonJsonResponseInterceptor: NonJsonResponseInterceptor,
        headerInterceptor: HeaderInterceptor,
        apiVersionInterceptor: ApiVersionInterceptor,
        payloadEncryptionInterceptor: PayloadEncryptionInterceptor,
        chuckerInterceptor: ChuckerInterceptor,
        dynamicPinningInterceptor: DynamicPinningInterceptor,
    ): OkHttpClient {
        val interceptors = buildList {
            add(analyticsInterceptor)
            add(nonJsonResponseInterceptor)
            add(headerInterceptor)
            add(apiVersionInterceptor)
            if (BuildConfig.DEBUG) {
                add(chuckerInterceptor)
            }
            add(payloadEncryptionInterceptor)
        }

        return OkHttpClientFactory.create(
            interceptors = interceptors,
            networkInterceptors = listOf(dynamicPinningInterceptor),
            showDebugLog = BuildConfig.DEBUG,
        )
    }

    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshRetrofit(
        json: Json,
        @RefreshClient okHttpClient: OkHttpClient
    ): Retrofit = buildRetrofit(json, okHttpClient)

    @Provides
    @Singleton
    fun provideRefreshTokenApiClient(@RefreshClient retrofit: Retrofit): RefreshTokenApiClient =
        retrofit.create(RefreshTokenApiClient::class.java)

    @Provides
    @Singleton
    fun provideAnonymousTokenApiClient(retrofit: Retrofit): AnonymousTokenApiClient =
        retrofit.create(AnonymousTokenApiClient::class.java)

    @Provides
    @Singleton
    @RefreshClient
    fun provideRefreshAnonymousTokenApiClient(@RefreshClient retrofit: Retrofit): AnonymousTokenApiClient =
        retrofit.create(AnonymousTokenApiClient::class.java)

    @Provides
    fun provideAnonymousTokenGenerator(implementation: AnonymousTokenGeneratorImpl): AnonymousTokenGenerator =
        implementation

    @Provides
    fun provideTokenRefresher(implementation: TokenRefresherImpl): TokenRefresher =
        implementation

    @Provides
    @Singleton
    fun provideHeaderInterceptor(contextProvider: ContextProvider): HeaderInterceptor =
        HeaderInterceptor(contextProvider)

    @Provides
    @Singleton
    fun provideSessionInterceptor(
        sessionStore: SessionStore,
        tokenRefresher: TokenRefresher,
    ): SessionInterceptor = SessionInterceptor(sessionStore, tokenRefresher)

    @Provides
    fun provideSessionStore(implementation: SessionStoreImpl): SessionStore = implementation

    @Provides
    @Singleton
    fun providePayloadEncryptionInterceptor(
        payloadEncryptor: PayloadEncryptor
    ): PayloadEncryptionInterceptor = PayloadEncryptionInterceptor(payloadEncryptor)

    @Provides
    fun providesChuckerInterceptor(@ApplicationContext context: Context): ChuckerInterceptor =
        ChuckerInterceptor
            .Builder(context)
            .collector(ChuckerCollector(context))
            .maxContentLength(CHUCKER_MAX_CONTENT_LENGTH)
            .redactHeaders(emptySet())
            .alwaysReadResponseBody(false)
            .build()

    @Provides
    fun provideConnectivityChecker(implementation: ConnectivityCheckerImpl): ConnectivityChecker =
        implementation

    @Provides
    fun provideDynamicSSLProvider(implementation: DynamicSSLProviderImpl): DynamicSSLProvider =
        implementation

    private fun buildRetrofit(json: Json, okHttpClient: OkHttpClient): Retrofit = Retrofit
        .Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .client(okHttpClient)
        .build()
}
