package com.bsb.newmobile.di

import com.bsb.newmobile.navigation.deeplink.DeepLinkPolicy
import com.bsb.newmobile.navigation.deeplink.DeepLinkResolver
import com.bsb.newmobile.utils.deeplink.appDeepLinkMatchers
import com.bsb.newmobile.utils.deeplink.appDeepLinkPolicy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DeepLinkModule {
    @Provides
    @Singleton
    fun provideDeepLinkResolver(): DeepLinkResolver =
        DeepLinkResolver(appDeepLinkMatchers)

    @Provides
    @Singleton
    fun provideDeepLinkPolicy(): DeepLinkPolicy = appDeepLinkPolicy
}