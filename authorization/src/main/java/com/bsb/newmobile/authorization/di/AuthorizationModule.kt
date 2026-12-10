package com.bsb.newmobile.authorization.di

import android.content.Context
import com.bsb.newmobile.authorization.data.remote.AuthorizationApiClient
import com.bsb.newmobile.authorization.data.remote.AuthorizationRemoteDataSource
import com.bsb.newmobile.authorization.data.remote.AuthorizationRemoteDataSourceImpl
import com.bsb.newmobile.authorization.data.repository.AuthorizationRepositoryImpl
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import com.bsb.newmobile.authorization.domain.usecase.ActivateBiometricUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.CreateMpinUseCase
import com.bsb.newmobile.authorization.domain.usecase.CreateMpinUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.DeactivateBiometricUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.DisableBiometricUseCase
import com.bsb.newmobile.authorization.domain.usecase.DisableBiometricUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.EnableBiometricUseCase
import com.bsb.newmobile.authorization.domain.usecase.EnableBiometricUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.RequestActivationOtpUseCase
import com.bsb.newmobile.authorization.domain.usecase.RequestActivationOtpUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.ResendOtpUseCase
import com.bsb.newmobile.authorization.domain.usecase.ResendOtpUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.ResetCredentialsUseCase
import com.bsb.newmobile.authorization.domain.usecase.ResetCredentialsUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.SyncBiometricEnrollmentUseCaseImpl
import com.bsb.newmobile.authorization.domain.usecase.VerifyActivationOtpUseCase
import com.bsb.newmobile.authorization.domain.usecase.VerifyActivationOtpUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.ActivateBiometricUseCase
import com.bsb.newmobile.shared.domain.usecase.DeactivateBiometricUseCase
import com.bsb.newmobile.shared.domain.usecase.SyncBiometricEnrollmentUseCase
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.util.BiometricUtils
import com.bsb.newmobile.core.datastore.PreferenceDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthorizationModule {

    @Binds
    abstract fun bindAuthorizationRemoteDataSource(
        impl: AuthorizationRemoteDataSourceImpl
    ): AuthorizationRemoteDataSource

    @Binds
    abstract fun bindAuthorizationRepository(
        impl: AuthorizationRepositoryImpl
    ): AuthorizationRepository

    @Binds
    abstract fun bindRequestActivationOtpUseCase(
        impl: RequestActivationOtpUseCaseImpl
    ): RequestActivationOtpUseCase

    @Binds
    abstract fun bindVerifyActivationOtpUseCase(
        impl: VerifyActivationOtpUseCaseImpl
    ): VerifyActivationOtpUseCase

    @Binds
    abstract fun bindResendOtpUseCase(
        impl: ResendOtpUseCaseImpl
    ): ResendOtpUseCase

    @Binds
    abstract fun bindCreateMpinUseCase(
        impl: CreateMpinUseCaseImpl
    ): CreateMpinUseCase

    @Binds
    abstract fun bindEnableBiometricUseCase(
        impl: EnableBiometricUseCaseImpl
    ): EnableBiometricUseCase

    @Binds
    abstract fun bindActivateBiometricUseCase(
        impl: ActivateBiometricUseCaseImpl
    ): ActivateBiometricUseCase

    @Binds
    abstract fun bindDeactivateBiometricUseCase(
        impl: DeactivateBiometricUseCaseImpl
    ): DeactivateBiometricUseCase

    @Binds
    abstract fun bindDisableBiometricUseCase(
        impl: DisableBiometricUseCaseImpl
    ): DisableBiometricUseCase

    @Binds
    abstract fun bindSyncBiometricEnrollmentUseCase(
        impl: SyncBiometricEnrollmentUseCaseImpl
    ): SyncBiometricEnrollmentUseCase

    @Binds
    abstract fun bindResetCredentialsUseCase(
        impl: ResetCredentialsUseCaseImpl
    ): ResetCredentialsUseCase

    companion object {
        @Provides
        @Singleton
        fun provideAuthorizationApiClient(retrofit: Retrofit): AuthorizationApiClient =
            retrofit.create(AuthorizationApiClient::class.java)

        @Provides
        @Singleton
        fun provideBiometricUtils(
            @ApplicationContext context: Context
        ): BiometricUtils = BiometricUtils(context)

        @Provides
        @Singleton
        fun provideBiometricStorage(
            preferenceDataStore: PreferenceDataStore
        ): BiometricStorage = BiometricStorage(preferenceDataStore)
    }
}
