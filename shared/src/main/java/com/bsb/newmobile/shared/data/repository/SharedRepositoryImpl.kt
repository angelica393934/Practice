package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.core.extensions.suspendRunCatching
import com.bsb.newmobile.corenetwork.session.AnonymousTokenGenerator
import com.bsb.newmobile.corenetwork.session.SessionStore
import com.bsb.newmobile.shared.data.mapper.toDomain
import com.bsb.newmobile.shared.data.model.request.AccountDetailRequest
import com.bsb.newmobile.shared.data.model.request.AccountStatementsRequest
import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.data.remote.SharedRemoteDataSource
import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.model.Profile
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class SharedRepositoryImpl @Inject constructor(
    override val remoteDataSource: SharedRemoteDataSource,
    private val anonymousTokenGenerator: AnonymousTokenGenerator,
    private val sessionStore: SessionStore
) : SharedRepository {

    private val _isBalanceVisible = MutableStateFlow(false)
    override val isBalanceVisible: StateFlow<Boolean> = _isBalanceVisible.asStateFlow()

    override fun setBalanceVisible(isVisible: Boolean) {
        _isBalanceVisible.value = isVisible
    }

    override suspend fun generateAnonymousToken(waitForConnection: Boolean): AnonymousSessionData =
        anonymousTokenGenerator.generate(waitForConnection).toDomain()

    override suspend fun logout() {
        try {
            remoteDataSource.logout()
        } finally {
            sessionStore.clear()
        }
    }

    override suspend fun getProfile(): Profile {
        val response = remoteDataSource.getProfile()
        return response.data.toDomain()
    }

    override suspend fun getAccounts(): Result<List<UserAccount>> = suspendRunCatching {
        val response = remoteDataSource.getAccounts()
        val items = (response.data ?: response.payload)?.items.orEmpty()
        items.map { it.toDomain() }
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun getPrimaryAccount(): Result<UserAccount> = suspendRunCatching {
        val response = remoteDataSource.getPrimaryAccount()
        val item = response.data ?: response.payload ?: throw IllegalStateException("Primary account data is null")
        item.toDomain()
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun setPrimaryAccount(accountNumber: String): Result<SetPrimaryAccountResult> =
        suspendRunCatching {
            val response = remoteDataSource.setPrimaryAccount(accountNumber)
            val data = (response.data ?: response.payload)
                ?: throw IllegalStateException("Response body is null")
            data.toDomain()
        }.onFailure { if (it is CancellationException) throw it }

    override suspend fun getAccountDetail(accountNumber: String): Result<UserAccount> = suspendRunCatching {
        val response = remoteDataSource.getAccountDetail(AccountDetailRequest(accountNumber))
        val item = response.data ?: response.payload ?: throw IllegalStateException("Account detail data is null")
        item.toDomain()
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun getAccountStatements(accountNumber: String, period: String): Result<Unit> = suspendRunCatching {
        remoteDataSource.getAccountStatements(AccountStatementsRequest(accountNumber, period))
        Unit
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun getAccountStatementsPdf(accountNumber: String, period: String): Result<Unit> = suspendRunCatching {
        remoteDataSource.getAccountStatementsPdf(AccountStatementsRequest(accountNumber, period))
        Unit
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun updatePushToken(request: PushFcmTokenRequest): Result<PushFcmToken> = runCatching {
        val response = remoteDataSource.updatePushToken(request)
        response.data.toDomain()
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun updatePushToken(
        pushToken: String,
        platform: String,
        permissionGranted: Boolean,
    ): Result<PushFcmToken> = updatePushToken(
        PushFcmTokenRequest(
            pushToken = pushToken,
            platform = platform,
            permissionGranted = permissionGranted,
        )
    )
}
