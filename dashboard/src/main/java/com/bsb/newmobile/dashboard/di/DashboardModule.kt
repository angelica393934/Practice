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
import com.bsb.newmobile.dashboard.domain.usecase.GetNewsListUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetNewsListUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.GetNewsDetailUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetNewsDetailUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.GetUnreadNotificationCountUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetUnreadNotificationCountUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationDetailUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationDetailUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.GetMessageUnreadCountUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetMessageUnreadCountUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationUnreadSummaryUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationUnreadSummaryUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationsUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetNotificationsUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.MarkAllNotificationsAsReadUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkAllNotificationsAsReadUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.MarkMessageAsReadUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkMessageAsReadUseCaseImpl
import com.bsb.newmobile.dashboard.domain.usecase.MarkNotificationAsReadUseCase
import com.bsb.newmobile.dashboard.domain.usecase.MarkNotificationAsReadUseCaseImpl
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

    @Binds
    abstract fun bindGetNewsListUseCase(
        impl: GetNewsListUseCaseImpl
    ): GetNewsListUseCase

    @Binds
    abstract fun bindGetNewsDetailUseCase(
        impl: GetNewsDetailUseCaseImpl
    ): GetNewsDetailUseCase

    @Binds
    abstract fun bindGetUnreadNotificationCountUseCase(
        impl: GetUnreadNotificationCountUseCaseImpl
    ): GetUnreadNotificationCountUseCase

    @Binds
    abstract fun bindGetNotificationDetailUseCase(
        impl: GetNotificationDetailUseCaseImpl
    ): GetNotificationDetailUseCase

    @Binds
    abstract fun bindGetMessageUnreadCountUseCase(
        impl: GetMessageUnreadCountUseCaseImpl
    ): GetMessageUnreadCountUseCase

    @Binds
    abstract fun bindGetNotificationUnreadSummaryUseCase(
        impl: GetNotificationUnreadSummaryUseCaseImpl
    ): GetNotificationUnreadSummaryUseCase

    @Binds
    abstract fun bindGetNotificationsUseCase(
        impl: GetNotificationsUseCaseImpl
    ): GetNotificationsUseCase

    @Binds
    abstract fun bindMarkAllNotificationsAsReadUseCase(
        impl: MarkAllNotificationsAsReadUseCaseImpl
    ): MarkAllNotificationsAsReadUseCase

    @Binds
    abstract fun bindMarkMessageAsReadUseCase(
        impl: MarkMessageAsReadUseCaseImpl
    ): MarkMessageAsReadUseCase

    @Binds
    abstract fun bindMarkNotificationAsReadUseCase(
        impl: MarkNotificationAsReadUseCaseImpl
    ): MarkNotificationAsReadUseCase

    companion object {
        @Provides
        @Singleton
        fun provideDashboardApiClient(retrofit: Retrofit): DashboardApiClient =
            retrofit.create(DashboardApiClient::class.java)
    }
}
