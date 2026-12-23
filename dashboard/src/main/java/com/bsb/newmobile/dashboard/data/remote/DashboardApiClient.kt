package com.bsb.newmobile.dashboard.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.dashboard.data.model.request.GetNewsListRequest
import com.bsb.newmobile.dashboard.data.model.request.GetNotificationsRequest
import com.bsb.newmobile.dashboard.data.model.request.NewsDetailRequest
import com.bsb.newmobile.dashboard.data.model.request.NotificationDetailRequest
import com.bsb.newmobile.dashboard.data.model.response.MenuResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import com.bsb.newmobile.dashboard.data.model.request.UnreadNotificationCountRequest
import com.bsb.newmobile.dashboard.data.model.response.UnreadNotificationCountResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface DashboardApiClient {
    @POST("v2/menus")
    suspend fun getMenu(): Response<ApiResponse<MenuResponse>>

    @POST("v2/notifications/list")
    suspend fun getNotifications(
        @Body request: GetNotificationsRequest = GetNotificationsRequest()
    ): Response<ApiResponse<NotificationResponse>>

    @POST("v2/notifications/unread-count")
    suspend fun getUnreadNotificationCount(
        @Body request: UnreadNotificationCountRequest = UnreadNotificationCountRequest()
    ): Response<ApiResponse<UnreadNotificationCountResponse>>

    @POST("v2/notifications/detail")
    suspend fun getNotificationDetail(
        @Body request: NotificationDetailRequest
    ): Response<ApiResponse<Unit>>

    @POST("v2/news/list")
    suspend fun getNewsList(
        @Body request: GetNewsListRequest = GetNewsListRequest()
    ): Response<ApiResponse<Unit>>

    @POST("v2/news/detail")
    suspend fun getNewsDetail(
        @Body request: NewsDetailRequest
    ): Response<ApiResponse<Unit>>
}
