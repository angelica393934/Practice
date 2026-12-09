package com.bsb.newmobile.accountsummary.di

import com.bsb.newmobile.accountsummary.data.TransactionHistoryRepositoryImpl
import com.bsb.newmobile.accountsummary.data.remote.TransactionHistoryRemoteDataSource
import com.bsb.newmobile.accountsummary.data.remote.TransactionHistoryRemoteDataSourceImpl
import com.bsb.newmobile.accountsummary.domain.TransactionHistoryRepository
import com.bsb.newmobile.accountsummary.domain.usecase.GetTransactionHistoryUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AccountSummaryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionHistoryRemoteDataSource(
        impl: TransactionHistoryRemoteDataSourceImpl,
    ): TransactionHistoryRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindTransactionHistoryRepository(
        impl: TransactionHistoryRepositoryImpl,
    ): TransactionHistoryRepository

    @Binds
    @Singleton
    abstract fun bindGetTransactionHistoryUseCase(
        impl: GetTransactionHistoryUseCaseImpl,
    ): GetTransactionHistoryUseCase
}
