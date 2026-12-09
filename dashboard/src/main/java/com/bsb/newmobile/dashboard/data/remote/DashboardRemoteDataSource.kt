package com.bsb.newmobile.dashboard.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.dashboard.data.model.response.AccountResponse
import com.bsb.newmobile.dashboard.data.model.response.MenuResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse

interface DashboardRemoteDataSource : RemoteDataSource {
    suspend fun getPrimaryAccount(): ApiResponse<AccountResponse>
    suspend fun getMenu(): ApiResponse<MenuResponse>
    suspend fun getNotifications(
        filter: String? = null,
        limit: Int = 20,
        skip: Int = 0,
    ): ApiResponse<NotificationResponse>
}
