package com.bsb.newmobile.dashboard.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.dashboard.data.model.request.GetNewsListRequest
import com.bsb.newmobile.dashboard.data.model.request.GetNotificationsRequest
import com.bsb.newmobile.dashboard.data.model.request.NewsDetailRequest
import com.bsb.newmobile.dashboard.data.model.request.NotificationDetailRequest
import com.bsb.newmobile.dashboard.data.model.response.MenuResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import com.bsb.newmobile.dashboard.data.model.request.UnreadNotificationCountRequest
import com.bsb.newmobile.dashboard.data.model.response.UnreadNotificationCountResponse
import javax.inject.Inject

class DashboardRemoteDataSourceImpl @Inject constructor(
    private val apiClient: DashboardApiClient,
) : DashboardRemoteDataSource {

    override suspend fun getMenu(): ApiResponse<MenuResponse> {
        return safeApiCall { apiClient.getMenu() }
    }

    override suspend fun getNotifications(
        filter: String?,
        limit: Int,
        skip: Int,
    ): ApiResponse<NotificationResponse> {
        return safeApiCall {
            apiClient.getNotifications(
                GetNotificationsRequest(
                    filter = filter ?: "ALL",
                    limit = limit,
                    skip = skip
                )
            )
        }
    }

    override suspend fun getNewsList(request: GetNewsListRequest): ApiResponse<Unit> {
        return safeApiCall { apiClient.getNewsList(request) }
    }

    override suspend fun getNewsDetail(request: NewsDetailRequest): ApiResponse<Unit> {
        return safeApiCall { apiClient.getNewsDetail(request) }
    }

    override suspend fun getUnreadNotificationCount(
        request: UnreadNotificationCountRequest
    ): ApiResponse<UnreadNotificationCountResponse> {
        return safeApiCall { apiClient.getUnreadNotificationCount(request) }
    }

    override suspend fun getNotificationDetail(request: NotificationDetailRequest): ApiResponse<Unit> {
        return safeApiCall { apiClient.getNotificationDetail(request) }
    }
}
