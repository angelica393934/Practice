package com.bsb.newmobile.transaction.domain.repository

import androidx.paging.PagingData
import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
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
    suspend fun inquireVirtualAccount(serviceCode: String, prefixCode: String, subscriberNumber: String, ): VirtualAccountInquiry
}
