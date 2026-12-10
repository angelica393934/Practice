package com.bsb.newmobile.authorization.di

import com.bsb.newmobile.authorization.presentation.otp.strategy.ActivationOtpStrategy
import com.bsb.newmobile.shared.domain.strategy.OtpStrategy
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthorizationOtpModule {

    @Binds
    @IntoSet
    abstract fun bindActivationOtpStrategy(
        impl: ActivationOtpStrategy
    ): OtpStrategy
}
