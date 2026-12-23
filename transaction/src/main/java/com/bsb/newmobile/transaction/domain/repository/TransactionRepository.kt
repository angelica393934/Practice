package com.bsb.newmobile.transaction.domain.repository

import androidx.paging.PagingData
import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountQuote
import com.bsb.newmobile.transaction.domain.model.VirtualAccountConfirmReceipt
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail
import kotlinx.coroutines.flow.Flow

interface TransactionRepository : BaseRepository {
    suspend fun getVirtualAccountCategories(): List<VirtualAccountCategory>

    /** A null [categoryId] searches every category. */
    fun getVirtualAccounts(categoryId: String?, keyword: String): Flow<PagingData<VirtualAccountService>>

    /** The latest VA transactions, newest first, at most 10. */
    suspend fun getVirtualAccountRecentTransactions(): List<VirtualAccountTransaction>

    /** The receipt of one VA payment, for the VA ACK. */
    suspend fun getVirtualAccountTransactionDetail(transactionId: String): VirtualAccountTransactionDetail

    /** Cek tagihan satu nomor VA, dipanggil saat "Lanjutkan" di halaman Masukkan Nomor VA. */
    suspend fun inquireVirtualAccount(
        serviceCode: String,
        prefixCode: String,
        subscriberNumber: String,
        savedRecipientId: String? = null,
    ): VirtualAccountInquiry

    /** Hitung ulang tagihan sebelum bayar, dipanggil saat "Periksa Pembayaran". */
    suspend fun quoteVirtualAccount(
        inquiryId: String,
        sourceAccountNumber: String,
        billAmount: Long,
        adminFee: Long,
        totalAmount: Long,
        saveAlias: String?,
    ): VirtualAccountQuote

    /** Pays one VA bill with the M-PIN entered on the M-PIN screen. */
    suspend fun confirmVirtualAccount(
        inquiryId: String,
        quoteId: String,
        mpin: String,
        idempotencyKey: String,
        saveRecipientAlias: String? = null,
    ): VirtualAccountConfirmReceipt

    /** Saved VA recipients, filtered by [keyword] when non-blank. */
    fun getVirtualAccountSavedList(keyword: String): Flow<PagingData<VirtualAccountSavedItem>>

    /** Updates the alias of one saved VA recipient. */
    suspend fun editVirtualAccountSaved(
        savedRecipientId: String,
        alias: String,
    ): VirtualAccountSavedItem

    /** Deletes one saved VA recipient. */
    suspend fun deleteVirtualAccountSaved(savedRecipientId: String)
}
