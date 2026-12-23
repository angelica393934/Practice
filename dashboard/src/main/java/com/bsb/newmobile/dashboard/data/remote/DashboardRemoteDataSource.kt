package com.bsb.newmobile.dashboard.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.dashboard.data.model.request.GetNewsListRequest
import com.bsb.newmobile.dashboard.data.model.request.NewsDetailRequest
import com.bsb.newmobile.dashboard.data.model.request.NotificationDetailRequest
import com.bsb.newmobile.dashboard.data.model.response.MenuResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import com.bsb.newmobile.dashboard.data.model.request.UnreadNotificationCountRequest
import com.bsb.newmobile.dashboard.data.model.response.UnreadNotificationCountResponse

interface DashboardRemoteDataSource : RemoteDataSource {
    suspend fun getMenu(): ApiResponse<MenuResponse>
    suspend fun getNotifications(
        filter: String? = null,
        limit: Int = 20,
        skip: Int = 0,
    ): ApiResponse<NotificationResponse>
    suspend fun getNewsList(request: GetNewsListRequest): ApiResponse<Unit>
    suspend fun getNewsDetail(request: NewsDetailRequest): ApiResponse<Unit>
    suspend fun getUnreadNotificationCount(
        request: UnreadNotificationCountRequest = UnreadNotificationCountRequest()
    ): ApiResponse<UnreadNotificationCountResponse>
    suspend fun getNotificationDetail(request: NotificationDetailRequest): ApiResponse<Unit>
}
