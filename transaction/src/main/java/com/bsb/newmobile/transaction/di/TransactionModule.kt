package com.bsb.newmobile.transaction.di

import com.bsb.newmobile.transaction.data.remote.TransactionApiClient
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSource
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSourceImpl
import com.bsb.newmobile.transaction.data.repository.TransactionRepositoryImpl
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountCategoriesUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountCategoriesUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountRecentTransactionsUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountRecentTransactionsUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountTransactionDetailUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountTransactionDetailUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountsUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountsUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.InquireVirtualAccountUseCase
import com.bsb.newmobile.transaction.domain.usecase.InquireVirtualAccountUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TransactionModule {

    @Binds
    abstract fun bindTransactionRemoteDataSource(
        impl: TransactionRemoteDataSourceImpl
    ): TransactionRemoteDataSource

    @Binds
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    abstract fun bindGetVirtualAccountCategoriesUseCase(
        impl: GetVirtualAccountCategoriesUseCaseImpl
    ): GetVirtualAccountCategoriesUseCase

    @Binds
    abstract fun bindGetVirtualAccountsUseCase(
        impl: GetVirtualAccountsUseCaseImpl
    ): GetVirtualAccountsUseCase

    @Binds
    abstract fun bindGetVirtualAccountRecentTransactionsUseCase(
        impl: GetVirtualAccountRecentTransactionsUseCaseImpl
    ): GetVirtualAccountRecentTransactionsUseCase

    @Binds
    abstract fun bindGetVirtualAccountTransactionDetailUseCase(
        impl: GetVirtualAccountTransactionDetailUseCaseImpl
    ): GetVirtualAccountTransactionDetailUseCase

    @Binds
    abstract fun bindInquireVirtualAccountUseCase(
        impl: InquireVirtualAccountUseCaseImpl
    ): InquireVirtualAccountUseCase
    companion object {
        @Provides
        @Singleton
        fun provideTransactionApiClient(retrofit: Retrofit): TransactionApiClient =
            retrofit.create(TransactionApiClient::class.java)
    }
}
