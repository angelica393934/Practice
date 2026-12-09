package com.bsb.newmobile.dashboard.domain.repository

import androidx.paging.PagingData
import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.dashboard.domain.model.Account
import com.bsb.newmobile.dashboard.domain.model.Menu
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import com.bsb.newmobile.dashboard.domain.model.Promo
import kotlinx.coroutines.flow.Flow

interface DashboardRepository : BaseRepository {
    suspend fun getPrimaryAccount(): Account
    suspend fun getMenu(): Menu
    suspend fun getPromos(): List<Promo>
    suspend fun getPromoDetail(id: String): Promo?
    fun getNotifications(
        filter: String? = null,
        pageSize: Int = 20,
    ): Flow<PagingData<NotificationItem>>
}
