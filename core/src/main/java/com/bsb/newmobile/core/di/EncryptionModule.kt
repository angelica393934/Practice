package com.bsb.newmobile.core.di

import com.bsb.newmobile.core.encryption.AesEncryptionManager
import com.bsb.newmobile.core.encryption.EncryptionService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object EncryptionModule {
    @Singleton
    @Provides
    fun provideEncryptionService(): EncryptionService = AesEncryptionManager()
}
