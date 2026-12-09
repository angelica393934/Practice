package com.bsb.newmobile.authorization.di

import com.bsb.newmobile.authorization.presentation.mpin.strategy.CreateMpinStrategy
import com.bsb.newmobile.shared.domain.strategy.MpinStrategy
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthorizationMpinModule {

    @Binds
    @IntoSet
    abstract fun bindCreateMpinStrategy(
        impl: CreateMpinStrategy
    ): MpinStrategy
}
