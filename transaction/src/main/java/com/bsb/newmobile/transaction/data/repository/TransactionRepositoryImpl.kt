package com.bsb.newmobile.transaction.data.repository

import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.pagination.model.PagingResult
import com.bsb.newmobile.core.pagination.paginatedFlow
import com.bsb.newmobile.core.pagination.strategy.PageSizeStrategy
import com.bsb.newmobile.core.pagination.strategy.PagingRefreshPolicy
import com.bsb.newmobile.transaction.data.mapper.toDomain
import com.bsb.newmobile.transaction.data.mapper.toVirtualAccountServices
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountRecentTransactionsRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountTransactionDetailRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountsRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountInquiryRequest
import com.bsb.newmobile.transaction.data.model.request.VirtualAccountInquirySourceContextRequest
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAdditionalInfoResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAmountComparisonResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAmountsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountDailyLimitInfoResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountFormatResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountListMetadataResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountFailureResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountInquiryBillingResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountInquiryRecipientResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountInquiryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecipientResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSaveRecipientResultResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedRecipientStateResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSourceAccountResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionDetailResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionResponse
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSource
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import com.bsb.newmobile.transaction.util.constants.VirtualAccountErrorCode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class TransactionRepositoryImpl @Inject constructor(
    override val remoteDataSource: TransactionRemoteDataSource,
) : TransactionRepository {

    // TODO(va-category-api): dummy mock until the API is ready. Replace the body with
    //  `return remoteDataSource.getCategories().result.toDomain()`
    override suspend fun getVirtualAccountCategories(): List<VirtualAccountCategory> {
        delay(MOCK_DELAY)
        return mockCategoriesResponse().toDomain()
    }

    override suspend fun getVirtualAccountRecentTransactions(): List<VirtualAccountTransaction> {
        val request = GetVirtualAccountRecentTransactionsRequest(limit = RECENT_TRANSACTIONS_LIMIT)
        // TODO(va-recent-transactions-api): dummy mock until the API is ready. Replace with
        //  `remoteDataSource.getVirtualAccountRecentTransactions(request).toDomain()`
        delay(MOCK_DELAY)
        return mockRecentTransactions(request).toDomain()
    }

    override suspend fun getVirtualAccountTransactionDetail(
        transactionId: String,
    ): VirtualAccountTransactionDetail {
        val request = GetVirtualAccountTransactionDetailRequest(transactionId = transactionId)
        // TODO(va-transaction-detail-api): dummy mock until the API is ready. Replace with
        //  `remoteDataSource.getVirtualAccountTransactionDetail(request).result
        //      ?.toDomain(transactionId) ?: error("Empty VA transaction detail")`
        delay(MOCK_DELAY)
        return mockTransactionDetail(request).toDomain(transactionId)
    }

    // skip is the 1-based page number, so PageSizeStrategy drives it
    override fun getVirtualAccounts(
        categoryId: String?,
        keyword: String,
    ): Flow<PagingData<VirtualAccountService>> = paginatedFlow(
        strategy = PageSizeStrategy(
            startPage = FIRST_PAGE,
            refreshPolicy = PagingRefreshPolicy.RESET_TO_INITIAL,
        ),
        pagingConfig = PagingConfig(
            pageSize = VIRTUAL_ACCOUNT_PAGE_SIZE,
            initialLoadSize = VIRTUAL_ACCOUNT_PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false,
        ),
        fetch = { page, limit ->
            val request = GetVirtualAccountsRequest(
                categoryId = categoryId.orEmpty(),
                skip = page,
                limit = limit,
                keyword = keyword,
            )
            // TODO(va-list-api): dummy mock until the API is ready. Replace with
            //  `remoteDataSource.getVirtualAccounts(request)`
            val response = mockVirtualAccounts(request)
            PagingResult(items = response.data.orEmpty())
        },
        mapper = { it },
    ).map { it.toVirtualAccountServices() }

    // TODO(va-category-api): remove with the dummy mock above
    private fun mockCategoriesResponse() = VirtualAccountCategoriesResponse(
        categories = MOCK_CATEGORIES.mapIndexed { index, (id, name) ->
            VirtualAccountCategoryResponse(
                categoryId = id,
                name = name,
                iconUrl = "$MOCK_ICON_BASE_URL${
                    id.removePrefix("CAT_").lowercase().replace('_', '-')
                }.png",
                displayOrder = index + 1,
                isActive = true,
            )
        }
    )

    // TODO(va-list-api): remove with the dummy mock above. A keyword that starts with a digit is
    //  treated as a VA number: one with non-digits fails as INVALID_VA_NUMBER, otherwise it matches
    //  by prefix code (also when a full VA number is pasted). Any other keyword matches by name.
    private suspend fun mockVirtualAccounts(request: GetVirtualAccountsRequest): VirtualAccountListResponse {
        delay(MOCK_DELAY)
        val keyword = request.keyword.trim()
        val isVaNumber =
            keyword.firstOrNull()?.isDigit() == true && keyword.none { it.isWhitespace() }
        if (isVaNumber && !keyword.all { it.isDigit() }) {
            throw ApiException(
                httpStatusCode = 400,
                code = VirtualAccountErrorCode.INVALID_VA_NUMBER,
                message = "Nomor VA tidak valid",
            )
        }
        val matches = MOCK_SERVICES
            .filter { request.categoryId.isBlank() || it.categoryId == request.categoryId }
            .filter { service ->
                val prefix = service.vaFormat?.prefixCode.orEmpty()
                when {
                    keyword.isEmpty() -> true
                    isVaNumber -> prefix.startsWith(keyword) || keyword.startsWith(prefix)
                    else -> service.name.orEmpty().contains(keyword, ignoreCase = true)
                }
            }
        val from = ((request.skip - FIRST_PAGE) * request.limit).coerceAtMost(matches.size)
        val to = (from + request.limit).coerceAtMost(matches.size)
        return VirtualAccountListResponse(
            data = matches.subList(from, to),
            metadata = VirtualAccountListMetadataResponse(
                limit = request.limit,
                skip = request.skip,
                count = matches.size,
            ),
        )
    }

    // TODO(va-recent-transactions-api): remove with the dummy mock above
    private fun mockRecentTransactions(
        request: GetVirtualAccountRecentTransactionsRequest,
    ): VirtualAccountRecentTransactionsResponse {
        val transactions = MOCK_RECENT_TRANSACTIONS.take(request.limit)
        return VirtualAccountRecentTransactionsResponse(
            data = transactions,
            metadata = VirtualAccountListMetadataResponse(
                limit = request.limit,
                skip = 0,
                count = transactions.size,
            ),
        )
    }

    // TODO(va-transaction-detail-api): remove with the dummy mock above. The backend proposal's sample;
    //  an id containing FAILED or PENDING returns that status so every ACK state can be checked
    private fun mockTransactionDetail(
        request: GetVirtualAccountTransactionDetailRequest,
    ): VirtualAccountTransactionDetailResponse {
        val status = when {
            request.transactionId.contains("FAILED", ignoreCase = true) -> "FAILED"
            request.transactionId.contains("PENDING", ignoreCase = true) -> "PENDING"
            else -> "SUCCESS"
        }
        return VirtualAccountTransactionDetailResponse(
            transactionId = request.transactionId,
            idempotencyKey = "b2e4d890-4a12-4c91-a31e-7a991c0d1122",
            referenceNumber = "BSB26120800091827",
            transactionStatus = status,
            transactionTime = "2026-12-08T02:30:12Z",
            sourceAccount = VirtualAccountSourceAccountResponse(
                accountId = "ACC-1029384756",
                accountName = "Tabungan Pesirah",
                accountNumberMasked = "•••• 4756",
            ),
            recipient = VirtualAccountRecipientResponse(
                serviceCode = "VA_PAJAK_BELITUNG",
                serviceName = "Pajak Daerah Belitung",
                categoryName = "Pajak Daerah",
                fullVaNumber = "905328000123456",
                customerName = "BUDI SANTOSO",
            ),
            amounts = VirtualAccountAmountsResponse(
                currency = "IDR",
                billAmount = 350_000,
                adminFee = 2_500,
                totalAmount = 352_500,
            ),
            additionalInfo = listOf(
                VirtualAccountAdditionalInfoResponse(label = "Jenis Pajak", value = "PBB-P2"),
                VirtualAccountAdditionalInfoResponse(label = "Masa Pajak", value = "2026"),
                VirtualAccountAdditionalInfoResponse(label = "NTPD", value = "190226120800012"),
            ),
            saveRecipientResult = VirtualAccountSaveRecipientResultResponse(
                requested = true,
                saved = true,
                savedRecipientId = "SAV-883920",
                alias = "Pajak Rumah Belitung",
            ),
            failure = VirtualAccountFailureResponse(
                message = "Pembayaran Virtual Account gagal. Cek riwayat transaksi sebelum mencoba lagi.",
            ).takeIf { status == "FAILED" },
        )
    }

    private companion object {
        const val RECENT_TRANSACTIONS_LIMIT = 10
        const val FIRST_PAGE = 1
        const val VIRTUAL_ACCOUNT_PAGE_SIZE = 50
        const val PREFETCH_DISTANCE = 5

        // TODO(va-category-api, va-list-api): remove everything below with the dummy mocks above
        val MOCK_DELAY = 1_000L.milliseconds
        const val MOCK_ICON_BASE_URL = "https://cdn.banksumselbabel.com/icons/va/"
        const val MOCK_EXTRA_PAJAK_DAERAH_COUNT = 52
        val MOCK_CATEGORIES = listOf(
            "CAT_PENDIDIKAN" to "Pendidikan",
            "CAT_E_COMMERCE" to "E-Commerce",
            "CAT_PAJAK_DAERAH" to "Pajak Daerah",
            "CAT_LAYANAN_KESEHATAN" to "Layanan Kesehatan",
            "CAT_TIKET_TRAVEL" to "Tiket dan Travel",
            "CAT_INTERNET_TV_KABEL" to "Internet dan TV Kabel",
            "CAT_PDAM" to "PDAM",
            "CAT_LEMBAGA_ORGANISASI" to "Lembaga dan Organisasi",
            "CAT_ZISWAF" to "ZISWAF",
            "CAT_DISTRIBUTOR_RETAILER" to "Distributor dan Retailer",
            "CAT_BPJS" to "BPJS",
            "CAT_IPL_PROPERTI" to "IPL dan Properti",
        )

        // Grouped by category, like the API is expected to sort them, so search headers stay together
        val MOCK_SERVICES: List<VirtualAccountResponse> = buildList {
            add(
                mockService(
                    "VA_PAJAK_BELITUNG",
                    "Pajak Daerah Belitung",
                    "CAT_PAJAK_DAERAH",
                    "90532"
                )
            )
            add(mockService("VA_PBB_PALEMBANG", "PBB-Palembang", "CAT_PAJAK_DAERAH", "90458"))
            add(mockService("VA_BPHTB_PALEMBANG", "BPHTB-Palembang", "CAT_PAJAK_DAERAH", "90040"))
            add(mockService("VA_PBB_LUBUKLINGGAU", "PBB-Lubuklinggau", "CAT_PAJAK_DAERAH", "90119"))
            add(mockService("VA_PBB_OGAN_ILIR", "PBB-OGAN ILIR", "CAT_PAJAK_DAERAH", "90100"))
            add(
                mockService(
                    "VA_PBB_BANDARLAMPUNG",
                    "PBB-Bandarlampung",
                    "CAT_PAJAK_DAERAH",
                    "90060"
                )
            )
            add(
                mockService(
                    "VA_DLH_BELITUNG",
                    "Dinas Lingkungan Hidup Kab. Belitung",
                    "CAT_PAJAK_DAERAH",
                    "90047"
                )
            )
            add(
                mockService(
                    "VA_DLH_PALEMBANG",
                    "Dinas Lingkungan Hidup Kota Palembang",
                    "CAT_PAJAK_DAERAH",
                    "90533"
                )
            )
            // Extra rows so Pajak Daerah spans more than one page
            repeat(MOCK_EXTRA_PAJAK_DAERAH_COUNT) { index ->
                val number = index + 1
                add(
                    mockService(
                        serviceCode = "VA_PAJAK_CONTOH_$number",
                        name = "Pajak Daerah Contoh $number",
                        categoryId = "CAT_PAJAK_DAERAH",
                        prefixCode = (91000 + number).toString(),
                    )
                )
            }
            add(
                mockService(
                    "VA_UNIV_PALEMBANG",
                    "Universitas Contoh Palembang",
                    "CAT_PENDIDIKAN",
                    "92001"
                )
            )
            add(
                mockService(
                    "VA_UNIV_BANGKA",
                    "Universitas Contoh Bangka",
                    "CAT_PENDIDIKAN",
                    "92002"
                )
            )
            add(mockService("VA_PDAM_PALEMBANG", "PDAM Tirta Musi Palembang", "CAT_PDAM", "93001"))
            add(mockService("VA_BPJS_KESEHATAN", "BPJS Kesehatan", "CAT_BPJS", "94001"))
        }

        // TODO(va-recent-transactions-api): the design's five transactions, newest first
        val MOCK_RECENT_TRANSACTIONS: List<VirtualAccountTransactionResponse> = listOf(
            mockTransaction(
                1,
                "VA_PAJAK_BELITUNG",
                "Pajak Daerah Belitung",
                "9053280000123456",
                350_000
            ),
            mockTransaction(2, "VA_PBB_PALEMBANG", "PBB Palembang", "9045800000123457", 275_000),
            mockTransaction(
                3,
                "VA_BPHTB_PALEMBANG",
                "BPHTB Palembang",
                "9004000000123458",
                1_250_000
            ),
            mockTransaction(
                4,
                "VA_PBB_LUBUKLINGGAU",
                "PBB Lubuklinggau",
                "9011900000123459",
                180_000
            ),
            mockTransaction(5, "VA_PBB_OGAN_ILIR", "PBB Ogan Ilir", "9010000000123460", 95_000),
        )

        fun mockTransaction(
            index: Int,
            serviceCode: String,
            serviceName: String,
            vaNumber: String,
            billAmount: Long,
        ) = VirtualAccountTransactionResponse(
            transactionId = "TRX-VA-2026120809301200$index",
            transactionStatus = "SUCCESS",
            transactionTime = "2026-12-0${9 - index}T02:30:12Z",
            serviceCode = serviceCode,
            serviceName = serviceName,
            categoryName = "Pajak Daerah",
            logoUrl = "$MOCK_ICON_BASE_URL${serviceCode.lowercase()}.png",
            fullVaNumber = "VA $vaNumber",
            customerName = "BUDI SANTOSO",
            billAmount = billAmount,
            adminFee = 2_500,
            totalAmount = billAmount + 2_500,
            currency = "IDR",
            canPayAgain = true,
        )

        fun mockService(
            serviceCode: String,
            name: String,
            categoryId: String,
            prefixCode: String,
        ) = VirtualAccountResponse(
            serviceCode = serviceCode,
            name = name,
            categoryId = categoryId,
            categoryName = MOCK_CATEGORIES.firstOrNull { it.first == categoryId }?.second,
            logoUrl = "$MOCK_ICON_BASE_URL${serviceCode.lowercase()}.png",
            vaFormat = VirtualAccountFormatResponse(
                prefixCode = prefixCode,
                fullNumberLengths = listOf(15),
                subscriberNumberMinLength = 10,
                subscriberNumberMaxLength = 10,
                stripPrefixOnceOnly = true,
                inputHint = "Masukkan 10 digit nomor pelanggan",
            ),
            billingModeHint = "FIXED",
        )
    }


    override suspend fun inquireVirtualAccount(
        serviceCode: String,
        prefixCode: String,
        subscriberNumber: String,
    ): VirtualAccountInquiry {
        val ENTRY_POINT_MANUAL = "MANUAL"

        val request = VirtualAccountInquiryRequest(
            serviceCode = serviceCode,
            prefixCode = prefixCode,
            subscriberNumber = subscriberNumber,
            fullVaNumber = prefixCode + subscriberNumber,
            entryPoint = ENTRY_POINT_MANUAL,
            sourceContext = VirtualAccountInquirySourceContextRequest(),
        )
        // TODO(va-inquiry-api): dummy mock sampai API siap. Ganti tiga baris di bawah dengan
        //  return remoteDataSource.getVirtualAccountInquiry(request).result
        //      ?.toDomain() ?: error("Empty VA inquiry")
        delay(MOCK_DELAY)
        return mockInquiry(request).toDomain() ?: error("Empty VA inquiry")
    }

    // TODO(va-inquiry-api): hapus bersama delay(MOCK_DELAY) di inquireVirtualAccount
    private fun mockInquiry(request: VirtualAccountInquiryRequest): VirtualAccountInquiryResponse {
        val service = MOCK_SERVICES.firstOrNull { it.serviceCode == request.serviceCode }
        return VirtualAccountInquiryResponse(
            inquiryId = "INQ-20261208-00981234",
            inquiryExpiresAt = "2026-12-08T02:40:00Z",
            billStatus = "ACTIVE",
            recipient = VirtualAccountInquiryRecipientResponse(
                serviceCode = request.serviceCode,
                serviceName = service?.name,
                categoryId = service?.categoryId,
                categoryName = service?.categoryName,
                fullVaNumber = request.fullVaNumber,
                prefixCode = request.prefixCode,
                subscriberNumber = request.subscriberNumber,
                customerName = "BUDI SANTOSO",
                billerReference = "BILL-BLT-202612-8821",
            ),
            billing = VirtualAccountInquiryBillingResponse(
                billingType = "FIXED", // bisa ubah selain fixed untuk memasukan nominal
                currency = "IDR",
                billAmount = 350_000,
                adminFee = 2_500,
                totalAmount = 352_500,
                billExpiresAt = "2026-12-10T16:59:59Z",
            ),
            amountComparison = VirtualAccountAmountComparisonResponse(
                hasAmountChanged = false,
                currentBillAmount = 350_000,
            ),
            additionalInfo = listOf(
                VirtualAccountAdditionalInfoResponse(label = "Jenis Pajak", value = "PBB-P2"),
                VirtualAccountAdditionalInfoResponse(label = "Masa Pajak", value = "2026"),
            ),
            savedRecipientState = VirtualAccountSavedRecipientStateResponse(
                isAlreadySaved = false,
                currentSavedCount = 14,
                maxSavedLimit = 20,
                canSaveMore = true,
            ),
            dailyLimitInfo = VirtualAccountDailyLimitInfoResponse(
                dailyLimit = 50_000_000,
                usedToday = 1_200_000,
                remainingDailyLimit = 48_800_000,
            ),
        )
    }
}