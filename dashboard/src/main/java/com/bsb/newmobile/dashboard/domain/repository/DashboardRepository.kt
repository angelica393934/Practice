package com.bsb.newmobile.dashboard.domain.repository

import androidx.paging.PagingData
import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.dashboard.data.model.request.GetNewsListRequest
import com.bsb.newmobile.dashboard.data.model.request.NewsDetailRequest
import com.bsb.newmobile.dashboard.data.model.request.NotificationDetailRequest
import com.bsb.newmobile.dashboard.domain.model.Menu
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import com.bsb.newmobile.dashboard.domain.model.Promo
import kotlinx.coroutines.flow.Flow

interface DashboardRepository : BaseRepository {
    suspend fun getMenu(): Menu
    suspend fun getPromos(): List<Promo>
    suspend fun getPromoDetail(id: String): Promo?
    fun getNotifications(
        filter: String? = null,
        pageSize: Int = 20,
    ): Flow<PagingData<NotificationItem>>

    suspend fun getNewsList(request: GetNewsListRequest = GetNewsListRequest()): Result<Unit>
    suspend fun getNewsDetail(request: NewsDetailRequest): Result<Unit>
    suspend fun getUnreadNotificationCount(category: NotificationCategory? = null): Result<Int>
    suspend fun getMessageUnreadCount(): Result<Int>
    fun getNotificationsByCategory(
        category: NotificationCategory,
        pageSize: Int = 20,
    ): Flow<PagingData<NotificationItem>>
    suspend fun markAllNotificationsAsRead(category: NotificationCategory): Result<Unit>
    suspend fun markMessageAsRead(id: String): Result<Unit>
    suspend fun markNotificationAsRead(id: String): Result<Unit>
    suspend fun getNotificationDetail(request: NotificationDetailRequest): Result<Unit>
}
