package com.bsb.newmobile.shared.di

import com.bsb.newmobile.shared.data.remote.AccountApiClient
import com.bsb.newmobile.shared.data.remote.AccountRemoteDataSource
import com.bsb.newmobile.shared.data.remote.AccountRemoteDataSourceImpl
import com.bsb.newmobile.shared.data.remote.DeviceApiClient
import com.bsb.newmobile.shared.data.remote.DeviceRemoteDataSource
import com.bsb.newmobile.shared.data.remote.DeviceRemoteDataSourceImpl
import com.bsb.newmobile.shared.data.remote.SharedApiClient
import com.bsb.newmobile.shared.data.repository.AccountRepositoryImpl
import com.bsb.newmobile.shared.data.repository.DeviceRepositoryImpl
import com.bsb.newmobile.shared.data.repository.SharedRepositoryImpl
import com.bsb.newmobile.shared.domain.repository.AccountRepository
import com.bsb.newmobile.shared.domain.repository.DeviceRepository
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import com.bsb.newmobile.shared.domain.usecase.GenerateAnonymousTokenUseCase
import com.bsb.newmobile.shared.domain.usecase.GenerateAnonymousTokenUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCase
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCase
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.UpdatePushFcmTokenUseCase
import com.bsb.newmobile.shared.domain.usecase.UpdatePushFcmTokenUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCase
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCaseImpl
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
    abstract fun bindAccountRemoteDataSource(
        impl: AccountRemoteDataSourceImpl
    ): AccountRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        impl: AccountRepositoryImpl
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindGetAccountsUseCase(
        impl: GetAccountsUseCaseImpl
    ): GetAccountsUseCase

    @Binds
    @Singleton
    abstract fun bindGetPrimaryUserAccountUseCase(
        impl: com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCaseImpl
    ): com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCase

    @Binds
    @Singleton
    abstract fun bindGetBalanceVisibilityUseCase(
        impl: com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCaseImpl
    ): com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCase

    @Binds
    @Singleton
    abstract fun bindSetBalanceVisibilityUseCase(
        impl: com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCaseImpl
    ): com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCase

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
    abstract fun bindDeviceRemoteDataSource(
        impl: DeviceRemoteDataSourceImpl
    ): DeviceRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindDeviceRepository(
        impl: DeviceRepositoryImpl
    ): DeviceRepository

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

    companion object {
        @Provides
        @Singleton
        fun provideAccountApiClient(retrofit: Retrofit): AccountApiClient =
            retrofit.create(AccountApiClient::class.java)

        @Provides
        @Singleton
        fun provideSharedApiClient(retrofit: Retrofit): SharedApiClient =
            retrofit.create(SharedApiClient::class.java)

        @Provides
        @Singleton
        fun provideDeviceApiClient(retrofit: Retrofit): DeviceApiClient =
            retrofit.create(DeviceApiClient::class.java)

        @Provides
        @Singleton
        fun provideTransactionHistoryApiClient(retrofit: Retrofit): com.bsb.newmobile.shared.data.remote.TransactionHistoryApiClient =
            retrofit.create(com.bsb.newmobile.shared.data.remote.TransactionHistoryApiClient::class.java)
    }
}
