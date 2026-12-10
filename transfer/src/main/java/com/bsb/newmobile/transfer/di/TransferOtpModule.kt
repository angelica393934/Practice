package com.bsb.newmobile.transfer.di

import com.bsb.newmobile.shared.domain.strategy.OtpStrategy
import com.bsb.newmobile.transfer.domain.usecase.IsTransferOtpRequiredUseCase
import com.bsb.newmobile.transfer.domain.usecase.IsTransferOtpRequiredUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.RequestTransferOtpUseCase
import com.bsb.newmobile.transfer.domain.usecase.RequestTransferOtpUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.ResendTransferOtpUseCase
import com.bsb.newmobile.transfer.domain.usecase.ResendTransferOtpUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.VerifyTransferOtpUseCase
import com.bsb.newmobile.transfer.domain.usecase.VerifyTransferOtpUseCaseImpl
import com.bsb.newmobile.transfer.presentation.otp.strategy.TransferOtpStrategy
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class TransferOtpModule {

    @Binds
    @IntoSet
    abstract fun bindTransferOtpStrategy(
        impl: TransferOtpStrategy
    ): OtpStrategy

    @Binds
    abstract fun bindIsTransferOtpRequiredUseCase(
        impl: IsTransferOtpRequiredUseCaseImpl
    ): IsTransferOtpRequiredUseCase

    @Binds
    abstract fun bindRequestTransferOtpUseCase(
        impl: RequestTransferOtpUseCaseImpl
    ): RequestTransferOtpUseCase

    @Binds
    abstract fun bindVerifyTransferOtpUseCase(
        impl: VerifyTransferOtpUseCaseImpl
    ): VerifyTransferOtpUseCase

    @Binds
    abstract fun bindResendTransferOtpUseCase(
        impl: ResendTransferOtpUseCaseImpl
    ): ResendTransferOtpUseCase
}
