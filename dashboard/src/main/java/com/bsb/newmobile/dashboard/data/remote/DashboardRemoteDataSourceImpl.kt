package com.bsb.newmobile.dashboard.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.dashboard.data.model.response.AccountResponse
import com.bsb.newmobile.dashboard.data.model.response.MenuResponse
import com.bsb.newmobile.dashboard.data.model.response.NotificationResponse
import javax.inject.Inject

class DashboardRemoteDataSourceImpl @Inject constructor(
    private val apiClient: DashboardApiClient
) : DashboardRemoteDataSource {

    override suspend fun getPrimaryAccount(): ApiResponse<AccountResponse> {
        return safeApiCall { apiClient.getPrimaryAccount() }
    }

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
                filter = filter,
                limit = limit,
                skip = skip,
            )
        }
    }
}
