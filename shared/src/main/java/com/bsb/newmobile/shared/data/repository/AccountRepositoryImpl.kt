package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.core.extensions.suspendRunCatching
import com.bsb.newmobile.shared.data.mapper.toDomain
import com.bsb.newmobile.shared.data.remote.AccountRemoteDataSource
import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val remoteDataSource: AccountRemoteDataSource,
) : AccountRepository {

    private val _isBalanceVisible = MutableStateFlow(false)
    override val isBalanceVisible: StateFlow<Boolean> = _isBalanceVisible.asStateFlow()

    override fun setBalanceVisible(isVisible: Boolean) {
        _isBalanceVisible.value = isVisible
    }

    override suspend fun getAccounts(): Result<List<UserAccount>> = suspendRunCatching {
        val response = remoteDataSource.getAccounts()
        val items = (response.data ?: response.payload)?.items.orEmpty()
        items.map { it.toDomain() }
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }

    override suspend fun getPrimaryAccount(): Result<UserAccount> = suspendRunCatching {
        val response = remoteDataSource.getPrimaryAccount()
        val item = response.data ?: response.payload ?: throw IllegalStateException("Primary account data is null")
        item.toDomain()
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }

    override suspend fun setPrimaryAccount(accountNumber: String): Result<SetPrimaryAccountResult> =
        suspendRunCatching {
        val response = remoteDataSource.setPrimaryAccount(accountNumber)
        val data = (response.data ?: response.payload)
            ?: throw IllegalStateException("Response body is null")
        data.toDomain()
    }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }
}
