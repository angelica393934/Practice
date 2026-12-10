package com.bsb.newmobile.transfer.di

import com.bsb.newmobile.transfer.data.local.TransferLocalDataSource
import com.bsb.newmobile.transfer.data.local.TransferLocalDataSourceImpl
import com.bsb.newmobile.transfer.data.remote.TransferApiClient
import com.bsb.newmobile.transfer.data.remote.TransferRemoteDataSource
import com.bsb.newmobile.transfer.data.remote.TransferRemoteDataSourceImpl
import com.bsb.newmobile.transfer.data.repository.TransferRepositoryImpl
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import com.bsb.newmobile.transfer.domain.usecase.DeleteSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.DeleteSavedRecipientsUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.ExecuteTransferUseCase
import com.bsb.newmobile.transfer.domain.usecase.ExecuteTransferUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.GetBanksUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetBanksUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.GetRecentRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetRecentRecipientsUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.GetSavedRecipientsUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetSavedRecipientsUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.GetTempRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetTempRecipientUseCaseImpl
import com.bsb.newmobile.shared.domain.usecase.GetTransferQuoteUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetTransferQuoteUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.GetTransferReceiptUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetTransferReceiptUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.InquireRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.InquireRecipientUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.SaveRecentRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveRecentRecipientUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.SaveTempRecipientUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveTempRecipientUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.UpdateSavedRecipientAliasUseCase
import com.bsb.newmobile.transfer.domain.usecase.UpdateSavedRecipientAliasUseCaseImpl
import com.bsb.newmobile.transfer.domain.usecase.GetTransferServicesUseCase
import com.bsb.newmobile.transfer.domain.usecase.GetTransferServicesUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TransferModule {

    @Binds
    abstract fun bindTransferRemoteDataSource(
        impl: TransferRemoteDataSourceImpl
    ): TransferRemoteDataSource

    @Binds
    abstract fun bindTransferLocalDataSource(
        impl: TransferLocalDataSourceImpl
    ): TransferLocalDataSource

    @Binds
    abstract fun bindTransferRepository(
        impl: TransferRepositoryImpl
    ): TransferRepository

    @Binds
    abstract fun bindGetRecentRecipientsUseCase(
        impl: GetRecentRecipientsUseCaseImpl
    ): GetRecentRecipientsUseCase

    @Binds
    abstract fun bindSaveRecentRecipientUseCase(
        impl: SaveRecentRecipientUseCaseImpl
    ): SaveRecentRecipientUseCase

    @Binds
    abstract fun bindGetSavedRecipientsUseCase(
        impl: GetSavedRecipientsUseCaseImpl
    ): GetSavedRecipientsUseCase

    @Binds
    abstract fun bindUpdateSavedRecipientAliasUseCase(
        impl: UpdateSavedRecipientAliasUseCaseImpl
    ): UpdateSavedRecipientAliasUseCase

    @Binds
    abstract fun bindDeleteSavedRecipientsUseCase(
        impl: DeleteSavedRecipientsUseCaseImpl
    ): DeleteSavedRecipientsUseCase

    @Binds
    abstract fun bindInquireRecipientUseCase(
        impl: InquireRecipientUseCaseImpl
    ): InquireRecipientUseCase

    @Binds
    abstract fun bindGetBanksUseCase(
        impl: GetBanksUseCaseImpl
    ): GetBanksUseCase

    @Binds
    abstract fun bindGetTransferServicesUseCase(
        impl: GetTransferServicesUseCaseImpl
    ): GetTransferServicesUseCase

    @Binds
    abstract fun bindGetTransferQuoteUseCase(
        impl: GetTransferQuoteUseCaseImpl
    ): GetTransferQuoteUseCase

    @Binds
    abstract fun bindExecuteTransferUseCase(
        impl: ExecuteTransferUseCaseImpl
    ): ExecuteTransferUseCase

    @Binds
    abstract fun bindGetTransferReceiptUseCase(
        impl: GetTransferReceiptUseCaseImpl
    ): GetTransferReceiptUseCase

    @Binds
    abstract fun bindSaveTempRecipientUseCase(
        impl: SaveTempRecipientUseCaseImpl
    ): SaveTempRecipientUseCase

    @Binds
    abstract fun bindGetTempRecipientUseCase(
        impl: GetTempRecipientUseCaseImpl
    ): GetTempRecipientUseCase

    companion object {
        @Provides
        @Singleton
        fun provideTransferApiClient(retrofit: Retrofit): TransferApiClient =
            retrofit.create(TransferApiClient::class.java)

    }
}
