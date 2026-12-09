package com.bsb.newmobile.dashboard.di

import com.bsb.newmobile.dashboard.data.remote.DashboardApiClient
import com.bsb.newmobile.dashboard.data.remote.DashboardRemoteDataSource
import com.bsb.newmobile.dashboard.data.remote.DashboardRemoteDataSourceImpl
import com.bsb.newmobile.dashboard.data.repository.DashboardRepositoryImpl
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import com.bsb.newmobile.dashboard.domain.usecase.GetMenuUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetMenuUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.GetMessagesUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetMessagesUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DashboardModule {

    @Binds
    abstract fun bindDashboardRemoteDataSource(
        impl: DashboardRemoteDataSourceImpl
    ): DashboardRemoteDataSource

    @Binds
    abstract fun bindDashboardRepository(
        impl: DashboardRepositoryImpl
    ): DashboardRepository

    @Binds
    abstract fun bindGetMenuUseCase(
        impl: GetMenuUseCaseImpl
    ): GetMenuUseCase

    @Binds
    abstract fun bindGetMessagesUseCase(
        impl: GetMessagesUseCaseImpl
    ): GetMessagesUseCase

    @Binds
    abstract fun bindGetPromosUseCase(
        impl: com.bsb.newmobile.dashboard.domain.usecase.GetPromosUseCaseImpl
    ): com.bsb.newmobile.dashboard.domain.usecase.GetPromosUseCase

    @Binds
    abstract fun bindGetPromoDetailUseCase(
        impl: com.bsb.newmobile.dashboard.domain.usecase.GetPromoDetailUseCaseImpl
    ): com.bsb.newmobile.dashboard.domain.usecase.GetPromoDetailUseCase

    companion object {
        @Provides
        @Singleton
        fun provideDashboardApiClient(retrofit: Retrofit): DashboardApiClient =
            retrofit.create(DashboardApiClient::class.java)
    }
}
