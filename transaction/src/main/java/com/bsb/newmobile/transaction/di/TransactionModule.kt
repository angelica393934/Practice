package com.bsb.newmobile.transaction.di

import com.bsb.newmobile.shared.domain.strategy.MpinStrategy
import com.bsb.newmobile.transaction.data.remote.TransactionApiClient
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSource
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSourceImpl
import com.bsb.newmobile.transaction.data.repository.TransactionRepositoryImpl
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import com.bsb.newmobile.transaction.domain.usecase.ConfirmVirtualAccountUseCase
import com.bsb.newmobile.transaction.domain.usecase.ConfirmVirtualAccountUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.DeleteVirtualAccountSavedUseCase
import com.bsb.newmobile.transaction.domain.usecase.DeleteVirtualAccountSavedUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.EditVirtualAccountSavedUseCase
import com.bsb.newmobile.transaction.domain.usecase.EditVirtualAccountSavedUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountCategoriesUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountCategoriesUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountRecentTransactionsUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountRecentTransactionsUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountSavedListUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountSavedListUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountTransactionDetailUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountTransactionDetailUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountsUseCase
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountsUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.InquireVirtualAccountUseCase
import com.bsb.newmobile.transaction.domain.usecase.InquireVirtualAccountUseCaseImpl
import com.bsb.newmobile.transaction.domain.usecase.QuoteVirtualAccountUseCase
import com.bsb.newmobile.transaction.domain.usecase.QuoteVirtualAccountUseCaseImpl
import com.bsb.newmobile.transaction.presentation.virtualaccount.mpin.VirtualAccountMpinStrategy
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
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

    @Binds
    abstract fun bindConfirmVirtualAccountUseCase(
        impl: ConfirmVirtualAccountUseCaseImpl
    ): ConfirmVirtualAccountUseCase

    @Binds
    abstract fun bindGetVirtualAccountSavedListUseCase(
        impl: GetVirtualAccountSavedListUseCaseImpl
    ): GetVirtualAccountSavedListUseCase

    @Binds
    abstract fun bindEditVirtualAccountSavedUseCase(
        impl: EditVirtualAccountSavedUseCaseImpl
    ): EditVirtualAccountSavedUseCase

    @Binds
    abstract fun bindDeleteVirtualAccountSavedUseCase(
        impl: DeleteVirtualAccountSavedUseCaseImpl
    ): DeleteVirtualAccountSavedUseCase

    @Binds
    @IntoSet
    abstract fun bindVirtualAccountMpinStrategy(
        impl: VirtualAccountMpinStrategy
    ): MpinStrategy

    companion object {
        @Provides
        @Singleton
        fun provideTransactionApiClient(retrofit: Retrofit): TransactionApiClient =
            retrofit.create(TransactionApiClient::class.java)
    }

    @Binds
    abstract fun bindQuoteVirtualAccountUseCase(
        impl: QuoteVirtualAccountUseCaseImpl
    ): QuoteVirtualAccountUseCase
}
