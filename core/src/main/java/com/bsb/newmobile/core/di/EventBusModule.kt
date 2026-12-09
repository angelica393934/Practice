package com.bsb.newmobile.core.di

import com.bsb.newmobile.core.eventbus.event.ApiErrorEventHandler
import com.bsb.newmobile.core.eventbus.event.ApiSuccessEventHandler
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEventHandler
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEventHandler
import com.bsb.newmobile.core.eventbus.event.LogoutEventHandler
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEventHandler
import com.bsb.newmobile.core.eventbus.event.SilentPushEventHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EventBusModule {
    @Provides
    @Singleton
    fun provideEventBusSilentPush(): SilentPushEventHandler = SilentPushEventHandler()

    @Provides
    @Singleton
    fun provideEventBusErrorHandler(): ApiErrorEventHandler = ApiErrorEventHandler()

    @Provides
    @Singleton
    fun provideEventBusTriggerHandler(): ApiSuccessEventHandler = ApiSuccessEventHandler()

    @Provides
    @Singleton
    fun provideEventBusLogoutHandler(): LogoutEventHandler = LogoutEventHandler()

    @Provides
    @Singleton
    fun provideEventBusSessionExpiredHandler(): SessionExpiredEventHandler =
        SessionExpiredEventHandler()

    @Provides
    @Singleton
    fun provideEventBusConnectionLostHandler(): ConnectionLostEventHandler =
        ConnectionLostEventHandler()

    @Provides
    @Singleton
    fun provideEventBusConnectionDecisionHandler(): ConnectionDecisionEventHandler =
        ConnectionDecisionEventHandler()
}
