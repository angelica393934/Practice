package com.bsb.newmobile.navigation.di

import com.bsb.newmobile.navigation.utils.NavigationDataManager
import com.bsb.newmobile.navigation.utils.NavigationDataManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NavigationModule {

    @Singleton
    @Binds
    abstract fun bindNavigationDataManager(
        impl: NavigationDataManagerImpl
    ): NavigationDataManager
}