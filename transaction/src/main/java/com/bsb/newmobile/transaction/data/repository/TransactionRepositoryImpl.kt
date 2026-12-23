package com.bsb.newmobile.transaction.data.repository

import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.bsb.newmobile.core.pagination.model.PagingResult
import com.bsb.newmobile.core.pagination.paginatedFlow
import com.bsb.newmobile.core.pagination.strategy.OffsetLimitStrategy
import com.bsb.newmobile.core.pagination.strategy.PagingRefreshPolicy
import com.bsb.newmobile.transaction.data.mapper.toDomain
import com.bsb.newmobile.transaction.data.mapper.toVirtualAccountSavedItems
import com.bsb.newmobile.transaction.data.mapper.toVirtualAccountServices
import com.bsb.newmobile.transaction.data.model.request.ConfirmVirtualAccountRequest
import com.bsb.newmobile.transaction.data.model.request.DeleteVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.EditVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountRecentTransactionsRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountSavedListRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountTransactionDetailRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountsRequest
import com.bsb.newmobile.transaction.data.model.request.SaveVirtualAccountRecipientRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountInquiryRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountInquirySourceContextRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountQuoteRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountQuoteSaveRecipientRequest
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSource
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.domain.model.VirtualAccountConfirmReceipt
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountQuote
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Singleton so the category icons outlive the category screen that loaded them
@Singleton
class TransactionRepositoryImpl @Inject constructor(
    override val remoteDataSource: TransactionRemoteDataSource,
) : TransactionRepository {

    /** Icon url by category id, from the last loaded categories. */
    @Volatile
    private var categoryIconUrls: Map<String, String> = emptyMap()

    override suspend fun getVirtualAccountCategories(): List<VirtualAccountCategory> {
        return remoteDataSource.getVirtualAccountCategories().result.toDomain()
            .also { categories -> categoryIconUrls = categories.associate { it.id to it.iconUrl } }
    }

    override suspend fun getVirtualAccountRecentTransactions(): List<VirtualAccountTransaction> {
        val request = GetVirtualAccountRecentTransactionsRequest(limit = RECENT_TRANSACTIONS_LIMIT)
        return remoteDataSource.getVirtualAccountRecentTransactions(request).result.toDomain()
    }

    override suspend fun getVirtualAccountTransactionDetail(
        transactionId: String,
    ): VirtualAccountTransactionDetail {
        val request = GetVirtualAccountTransactionDetailRequest(transactionId = transactionId)
        return remoteDataSource.getVirtualAccountTransactionDetail(request).result
            ?.toDomain(transactionId) ?: error("Empty VA transaction detail")
    }

    override suspend fun confirmVirtualAccount(
        inquiryId: String,
        quoteId: String,
        mpin: String,
        idempotencyKey: String,
        saveRecipientAlias: String?,
    ): VirtualAccountConfirmReceipt {
        val request = ConfirmVirtualAccountRequest(
            inquiryId = inquiryId,
            quoteId = quoteId,
            mpin = mpin,
            saveRecipient = saveRecipientAlias
                ?.takeIf { it.isNotBlank() }
                ?.let { SaveVirtualAccountRecipientRequest(enabled = true, alias = it) },
        )
        return remoteDataSource.confirmVirtualAccount(idempotencyKey, request).result
            ?.toDomain(requestedId = quoteId) ?: error("Empty VA confirm receipt")
    }

    // skip is the number of items to skip, starting from 0
    override fun getVirtualAccounts(
        categoryId: String?,
        keyword: String,
    ): Flow<PagingData<VirtualAccountService>> = paginatedFlow(
        strategy = OffsetLimitStrategy(PagingRefreshPolicy.RESET_TO_INITIAL),
        pagingConfig = PagingConfig(
            pageSize = VIRTUAL_ACCOUNT_PAGE_SIZE,
            initialLoadSize = VIRTUAL_ACCOUNT_PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false,
        ),
        fetch = { offset, limit ->
            val request = GetVirtualAccountsRequest(
                categoryId = categoryId.orEmpty(),
                skip = offset,
                limit = limit,
                keyword = keyword,
            )
            val response = remoteDataSource.getVirtualAccounts(request).result
            val items = response?.items.orEmpty()
            // Suggestions are not part of the page, so they must not affect the last page check
            PagingResult(
                items = items + response?.suggestions.orEmpty(),
                fetchedCount = items.size,
            )
        },
        mapper = { it },
    ).map { pagingData ->
        pagingData.toVirtualAccountServices()
            .map { it.copy(categoryIconUrl = categoryIconUrls[it.categoryId].orEmpty()) }
    }

    // skip is the number of items to skip, starting from 0
    override fun getVirtualAccountSavedList(
        keyword: String,
    ): Flow<PagingData<VirtualAccountSavedItem>> = paginatedFlow(
        strategy = OffsetLimitStrategy(PagingRefreshPolicy.RESET_TO_INITIAL),
        pagingConfig = PagingConfig(
            pageSize = VIRTUAL_ACCOUNT_PAGE_SIZE,
            initialLoadSize = VIRTUAL_ACCOUNT_PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false,
        ),
        fetch = { offset, limit ->
            val request = GetVirtualAccountSavedListRequest(
                skip = offset,
                limit = limit,
                keyword = keyword,
            )
            val response = remoteDataSource.getVirtualAccountSavedList(request).result
            PagingResult(items = response?.items.orEmpty())
        },
        mapper = { it },
    ).map { pagingData ->
        pagingData.toVirtualAccountSavedItems()
            .map { it.copy(categoryIconUrl = categoryIconUrls[it.categoryId].orEmpty()) }
    }

    override suspend fun editVirtualAccountSaved(
        savedRecipientId: String,
        alias: String,
    ): VirtualAccountSavedItem {
        val request = EditVirtualAccountSavedRequest(
            savedRecipientId = savedRecipientId,
            alias = alias.trim(),
        )
        return remoteDataSource.editVirtualAccountSaved(request).result
            ?.toDomain() ?: error("Empty VA saved item")
    }

    override suspend fun deleteVirtualAccountSaved(savedRecipientId: String) {
        val request = DeleteVirtualAccountSavedRequest(savedRecipientId = savedRecipientId)
        remoteDataSource.deleteVirtualAccountSaved(request)
    }

    override suspend fun quoteVirtualAccount(
        inquiryId: String,
        sourceAccountNumber: String,
        billAmount: Long,
        adminFee: Long,
        totalAmount: Long,
        saveAlias: String?,
    ): VirtualAccountQuote {
        val request = VirtualAccountQuoteRequest(
            inquiryId = inquiryId,
            sourceAccountNumber = sourceAccountNumber,
            expectedBillAmount = billAmount,
            expectedAdminFee = adminFee,
            expectedTotalAmount = totalAmount,
            saveRecipient = VirtualAccountQuoteSaveRecipientRequest(
                enabled = saveAlias != null,
                alias = saveAlias,
            ),
        )
        return remoteDataSource.quoteVirtualAccount(request).result
            ?.toDomain(billAmount, adminFee, totalAmount) ?: error("Empty VA quote")
    }

    override suspend fun inquireVirtualAccount(
        serviceCode: String,
        prefixCode: String,
        subscriberNumber: String,
        savedRecipientId: String?,
    ): VirtualAccountInquiry {
        val normalizedSavedRecipientId = savedRecipientId?.takeIf { it.isNotBlank() }
        val request = VirtualAccountInquiryRequest(
            serviceCode = serviceCode,
            prefixCode = prefixCode,
            subscriberNumber = subscriberNumber,
            fullVaNumber = prefixCode + subscriberNumber,
            entryPoint = if (normalizedSavedRecipientId != null) {
                ENTRY_POINT_SAVED_RECIPIENT
            } else {
                ENTRY_POINT_MANUAL
            },
            sourceContext = VirtualAccountInquirySourceContextRequest(
                savedRecipientId = normalizedSavedRecipientId,
            ),
        )
        return remoteDataSource.getVirtualAccountInquiry(request).result
            ?.toDomain() ?: error("Empty VA inquiry")
    }

    private companion object {
        const val RECENT_TRANSACTIONS_LIMIT = 10
        const val VIRTUAL_ACCOUNT_PAGE_SIZE = 10
        const val PREFETCH_DISTANCE = 5
        const val ENTRY_POINT_MANUAL = "MANUAL"
        // TODO(va-inquiry-api): confirm exact enum value with backend when inquiry API is finalized
        const val ENTRY_POINT_SAVED_RECIPIENT = "SAVED_RECIPIENT"
    }
}
