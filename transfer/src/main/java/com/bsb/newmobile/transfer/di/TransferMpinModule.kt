package com.bsb.newmobile.transfer.di

import com.bsb.newmobile.shared.domain.strategy.MpinStrategy
import com.bsb.newmobile.transfer.presentation.mpin.strategy.TransferMpinStrategy
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class TransferMpinModule {

    @Binds
    @IntoSet
    abstract fun bindTransferMpinStrategy(
        impl: TransferMpinStrategy
    ): MpinStrategy
}
