package com.bsb.newmobile.shared.domain.repository

import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.model.Profile
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.model.UserAccount
import kotlinx.coroutines.flow.StateFlow

interface SharedRepository : BaseRepository {
    suspend fun generateAnonymousToken(waitForConnection: Boolean = true): AnonymousSessionData
    suspend fun logout()
    suspend fun getProfile(): Profile

    val isBalanceVisible: StateFlow<Boolean>
    fun setBalanceVisible(isVisible: Boolean)
    suspend fun getAccounts(): Result<List<UserAccount>>
    suspend fun getPrimaryAccount(): Result<UserAccount>
    suspend fun setPrimaryAccount(accountNumber: String): Result<SetPrimaryAccountResult>
    suspend fun getAccountDetail(accountNumber: String): Result<UserAccount>
    suspend fun getAccountStatements(accountNumber: String, period: String): Result<Unit>
    suspend fun getAccountStatementsPdf(accountNumber: String, period: String): Result<Unit>

    suspend fun updatePushToken(request: PushFcmTokenRequest): Result<PushFcmToken>
    suspend fun updatePushToken(
        pushToken: String,
        platform: String = "ANDROID",
        permissionGranted: Boolean = true,
    ): Result<PushFcmToken>
}
