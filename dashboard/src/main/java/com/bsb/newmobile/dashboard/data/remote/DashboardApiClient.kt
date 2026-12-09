package com.bsb.newmobile.dashboard.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.dashboard.data.model.response.AccountResponse
import com.bsb.newmobile.dashboard.data.model.response.MenuResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface DashboardApiClient {
    @GET("v1/accounts/primary")
    suspend fun getPrimaryAccount(): Response<ApiResponse<AccountResponse>>

    @GET("v1/menus")
    suspend fun getMenu(): Response<ApiResponse<MenuResponse>>

    @GET("v1/notifications")
    suspend fun getNotifications(
        @Query("filter") filter: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("skip") skip: Int = 0,
    ): Response<ApiResponse<NotificationResponse>>
}
