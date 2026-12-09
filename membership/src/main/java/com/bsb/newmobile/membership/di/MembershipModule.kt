package com.bsb.newmobile.membership.di

import com.bsb.newmobile.shared.domain.usecase.CreateLoginPinUseCase
import com.bsb.newmobile.shared.domain.usecase.LoginWithBiometricProofUseCase
import com.bsb.newmobile.shared.domain.usecase.VerifyLoginPinUseCase
import com.bsb.newmobile.membership.data.remote.MembershipApiClient
import com.bsb.newmobile.membership.data.remote.MembershipRemoteDataSource
import com.bsb.newmobile.membership.data.remote.MembershipRemoteDataSourceImpl
import com.bsb.newmobile.membership.data.repository.MembershipRepositoryImpl
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import com.bsb.newmobile.membership.domain.usecase.CreateCredentialsUseCase
import com.bsb.newmobile.membership.domain.usecase.CreateCredentialsUseCaseImpl
import com.bsb.newmobile.membership.domain.usecase.CreateLoginPinUseCaseImpl
import com.bsb.newmobile.membership.domain.usecase.LoginWithBiometricProofUseCaseImpl
import com.bsb.newmobile.membership.domain.usecase.LoginWithBiometricUseCase
import com.bsb.newmobile.membership.domain.usecase.LoginWithBiometricUseCaseImpl
import com.bsb.newmobile.membership.domain.usecase.LoginWithPasswordUseCase
import com.bsb.newmobile.membership.domain.usecase.LoginWithPasswordUseCaseImpl
import com.bsb.newmobile.membership.domain.usecase.LoginWithPinUseCase
import com.bsb.newmobile.membership.domain.usecase.LoginWithPinUseCaseImpl
import com.bsb.newmobile.membership.domain.usecase.SetLoginPinUseCase
import com.bsb.newmobile.membership.domain.usecase.SetLoginPinUseCaseImpl
import com.bsb.newmobile.membership.domain.usecase.VerifyLoginPinUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MembershipModule {

    @Binds
    abstract fun bindMembershipRemoteDataSource(
        impl: MembershipRemoteDataSourceImpl
    ): MembershipRemoteDataSource

    @Binds
    abstract fun bindMembershipRepository(
        impl: MembershipRepositoryImpl
    ): MembershipRepository

    @Binds
    abstract fun bindLoginWithPasswordUseCase(
        impl: LoginWithPasswordUseCaseImpl
    ): LoginWithPasswordUseCase

    @Binds
    abstract fun bindLoginWithPinUseCase(
        impl: LoginWithPinUseCaseImpl
    ): LoginWithPinUseCase

    @Binds
    abstract fun bindLoginWithBiometricUseCase(
        impl: LoginWithBiometricUseCaseImpl
    ): LoginWithBiometricUseCase

    @Binds
    abstract fun bindLoginWithBiometricProofUseCase(
        impl: LoginWithBiometricProofUseCaseImpl
    ): LoginWithBiometricProofUseCase

    @Binds
    abstract fun bindCreateLoginPinUseCase(
        impl: CreateLoginPinUseCaseImpl
    ): CreateLoginPinUseCase

    @Binds
    abstract fun bindVerifyLoginPinUseCase(
        impl: VerifyLoginPinUseCaseImpl
    ): VerifyLoginPinUseCase

    @Binds
    abstract fun bindCreateCredentialsUseCase(
        impl: CreateCredentialsUseCaseImpl
    ): CreateCredentialsUseCase

    @Binds
    abstract fun bindSetLoginPinUseCase(
        impl: SetLoginPinUseCaseImpl
    ): SetLoginPinUseCase

    companion object {
        @Provides
        @Singleton
        fun provideMembershipApiClient(retrofit: Retrofit): MembershipApiClient =
            retrofit.create(MembershipApiClient::class.java)
    }
}
