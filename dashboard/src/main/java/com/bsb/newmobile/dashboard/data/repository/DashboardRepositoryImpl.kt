package com.bsb.newmobile.dashboard.data.repository

import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.bsb.newmobile.core.extensions.suspendRunCatching
import com.bsb.newmobile.core.pagination.model.PagingResult
import com.bsb.newmobile.core.pagination.paginatedFlow
import com.bsb.newmobile.core.pagination.strategy.OffsetLimitStrategy
import com.bsb.newmobile.core.pagination.strategy.PagingRefreshPolicy
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.data.mapper.toDomain
import com.bsb.newmobile.dashboard.data.mock.DashboardNotificationMock
import com.bsb.newmobile.dashboard.data.model.request.UnreadNotificationCountRequest
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.data.model.request.GetNewsListRequest
import com.bsb.newmobile.dashboard.data.model.request.NewsDetailRequest
import com.bsb.newmobile.dashboard.data.model.request.NotificationDetailRequest
import com.bsb.newmobile.dashboard.data.remote.DashboardRemoteDataSource
import com.bsb.newmobile.dashboard.domain.model.Menu
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import com.bsb.newmobile.dashboard.domain.model.Promo
import com.bsb.newmobile.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
    override val remoteDataSource: DashboardRemoteDataSource
) : DashboardRepository {

    override suspend fun getMenu(): Menu {
        val response = remoteDataSource.getMenu()
        return response.data.toDomain()
    }

    override suspend fun getPromos(): List<Promo> {
        // ponytail: static dummy promo until PromoApiClient/CMS endpoint is ready
        val defaultDescription = """
            Dapatkan diskon hingga Rp100.000 saat berbelanja di Rumah Busana Tria dengan menggunakan BSB Mobile (QRIS On Us) atau Debit EDC Bank Sumsel Babel.

            Belanja mulai Rp600.000 – Rp2.500.000
            Promo berlaku hingga Desember 2026
            Berlaku 2 kali transaksi per rekening/orang/hari

            Ayo segera download dan gunakan selalu BSB Mobile untuk transaksi belanja Anda agar lebih praktis, aman, dan nikmati promo menarik lainnya.

            Info produk & layanan perbankan:
            BSB Call Center 1500711
            @banksumselbabelofficial @bsb.marcom
        """.trimIndent()

        return listOf(
            Promo(
                id = "1",
                title = "Belanja Makin Hemat Hidup Makin Nikmat",
                date = "22 Mei 2026",
                imageRes = R.drawable.img_news1,
                description = defaultDescription,
            ),
            Promo(
                id = "2",
                title = "Waktunya Upgrade Lemarimu",
                date = "22 Mei 2026",
                imageRes = R.drawable.img_news2,
                description = defaultDescription,
            ),
            Promo(
                id = "3",
                title = "Undian Super Grand Prize",
                date = "22 Mei 2026",
                imageRes = R.drawable.img_news3,
                description = defaultDescription,
            ),
        )
    }

    override suspend fun getPromoDetail(id: String): Promo? =
        getPromos().firstOrNull { it.id == id }

    override fun getNotifications(
        filter: String?,
        pageSize: Int,
    ): Flow<PagingData<NotificationItem>> = paginatedFlow(
        strategy = OffsetLimitStrategy(PagingRefreshPolicy.RESET_TO_INITIAL),
        pagingConfig = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            prefetchDistance = 1,
            enablePlaceholders = false,
        ),
        fetch = { offset, limit ->
            val response = remoteDataSource.getNotifications(
                filter = filter,
                limit = limit,
                skip = offset,
            )
            val items = response.data?.items.orEmpty()
            PagingResult(items = items)
        },
        mapper = { it.toDomain() },
    )

    override suspend fun getNewsList(request: GetNewsListRequest): Result<Unit> = suspendRunCatching {
        remoteDataSource.getNewsList(request)
        Unit
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }

    override suspend fun getNewsDetail(request: NewsDetailRequest): Result<Unit> = suspendRunCatching {
        remoteDataSource.getNewsDetail(request)
        Unit
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }

    override suspend fun getUnreadNotificationCount(category: NotificationCategory?): Result<Int> = suspendRunCatching {
        remoteDataSource.getUnreadNotificationCount(
            UnreadNotificationCountRequest(filter = category?.apiValue)
        ).data?.unreadCount ?: 0
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }

    // TODO(unconfirmed): no API for the Pesan unread count yet (U1)
    override suspend fun getMessageUnreadCount(): Result<Int> =
        Result.success(DashboardNotificationMock.MESSAGE_UNREAD_COUNT)

    // TODO(unconfirmed): mocked; real call is remoteDataSource.getNotifications(filter = category.apiValue) (U4)
    override fun getNotificationsByCategory(
        category: NotificationCategory,
        pageSize: Int,
    ): Flow<PagingData<NotificationItem>> = paginatedFlow(
        strategy = OffsetLimitStrategy(PagingRefreshPolicy.RESET_TO_INITIAL),
        pagingConfig = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            prefetchDistance = 1,
            enablePlaceholders = false,
        ),
        fetch = { offset, limit ->
            PagingResult(
                items = DashboardNotificationMock.notifications(category).drop(offset).take(limit)
            )
        },
        mapper = { it },
    )

    // TODO(unconfirmed): no "mark all as read" endpoint yet (U7)
    override suspend fun markAllNotificationsAsRead(category: NotificationCategory): Result<Unit> {
        delay(300)
        return Result.success(Unit)
    }

    // TODO(unconfirmed): no mark-read endpoint yet (U5)
    override suspend fun markMessageAsRead(id: String): Result<Unit> = Result.success(Unit)

    // TODO(unconfirmed): no mark-read endpoint yet (U5)
    override suspend fun markNotificationAsRead(id: String): Result<Unit> = Result.success(Unit)

    override suspend fun getNotificationDetail(request: NotificationDetailRequest): Result<Unit> = suspendRunCatching {
        remoteDataSource.getNotificationDetail(request)
        Unit
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }
}
