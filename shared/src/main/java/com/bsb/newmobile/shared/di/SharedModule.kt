package com.bsb.newmobile.shared.di

import com.bsb.newmobile.shared.data.remote.SharedApiClient
import com.bsb.newmobile.shared.data.remote.SharedRemoteDataSource
import com.bsb.newmobile.shared.data.remote.SharedRemoteDataSourceImpl
import com.bsb.newmobile.shared.data.repository.SharedRepositoryImpl
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import com.bsb.newmobile.shared.domain.usecase.GenerateAnonymousTokenUseCase
import com.bsb.newmobile.shared.domain.usecase.GenerateAnonymousTokenUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetAccountDetailUseCase
import com.bsb.newmobile.shared.domain.usecase.GetAccountDetailUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetAccountStatementsPdfUseCase
import com.bsb.newmobile.shared.domain.usecase.GetAccountStatementsPdfUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetAccountStatementsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetAccountStatementsUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCase
import com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCase
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCase
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCase
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.UpdatePushFcmTokenUseCase
import com.bsb.newmobile.shared.domain.usecase.UpdatePushFcmTokenUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SharedModule {

    @Binds
    @Singleton
    abstract fun bindSharedRemoteDataSource(
        impl: SharedRemoteDataSourceImpl
    ): SharedRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindSharedRepository(
        impl: SharedRepositoryImpl
    ): SharedRepository

    @Binds
    @Singleton
    abstract fun bindGenerateAnonymousTokenUseCase(
        impl: GenerateAnonymousTokenUseCaseImpl
    ): GenerateAnonymousTokenUseCase

    @Binds
    @Singleton
    abstract fun bindGetAccountsUseCase(
        impl: GetAccountsUseCaseImpl
    ): GetAccountsUseCase

    @Binds
    @Singleton
    abstract fun bindGetPrimaryUserAccountUseCase(
        impl: GetPrimaryUserAccountUseCaseImpl
    ): GetPrimaryUserAccountUseCase

    @Binds
    @Singleton
    abstract fun bindGetBalanceVisibilityUseCase(
        impl: GetBalanceVisibilityUseCaseImpl
    ): GetBalanceVisibilityUseCase

    @Binds
    @Singleton
    abstract fun bindSetBalanceVisibilityUseCase(
        impl: SetBalanceVisibilityUseCaseImpl
    ): SetBalanceVisibilityUseCase

    @Binds
    abstract fun bindLogoutUseCase(
        impl: LogoutUseCaseImpl
    ): LogoutUseCase

    @Binds
    abstract fun bindGetProfileUseCase(
        impl: GetProfileUseCaseImpl
    ): GetProfileUseCase

    @Binds
    @Singleton
    abstract fun bindUpdatePushFcmTokenUseCase(
        impl: UpdatePushFcmTokenUseCaseImpl
    ): UpdatePushFcmTokenUseCase

    @Binds
    @Singleton
    abstract fun bindSyncPushFcmTokenUseCase(
        impl: SyncPushFcmTokenUseCaseImpl
    ): SyncPushFcmTokenUseCase

    @Binds
    @Singleton
    abstract fun bindSetPrimaryAccountUseCase(
        impl: SetPrimaryAccountUseCaseImpl
    ): SetPrimaryAccountUseCase

    @Binds
    @Singleton
    abstract fun bindGetAccountDetailUseCase(
        impl: GetAccountDetailUseCaseImpl
    ): GetAccountDetailUseCase

    @Binds
    @Singleton
    abstract fun bindGetAccountStatementsUseCase(
        impl: GetAccountStatementsUseCaseImpl
    ): GetAccountStatementsUseCase

    @Binds
    @Singleton
    abstract fun bindGetAccountStatementsPdfUseCase(
        impl: GetAccountStatementsPdfUseCaseImpl
    ): GetAccountStatementsPdfUseCase

    companion object {
        @Provides
        @Singleton
        fun provideSharedApiClient(retrofit: Retrofit): SharedApiClient =
            retrofit.create(SharedApiClient::class.java)
    }
}
