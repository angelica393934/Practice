package com.bsb.newmobile.shared.domain.repository

import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.model.UserAccount
import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    // ponytail: in-memory session visibility; upgrade to persistent DataStore if cross-session state is requested
    val isBalanceVisible: StateFlow<Boolean>
    fun setBalanceVisible(isVisible: Boolean)
    suspend fun getAccounts(): Result<List<UserAccount>>
    suspend fun getPrimaryAccount(): Result<UserAccount>
    suspend fun setPrimaryAccount(accountNumber: String): Result<SetPrimaryAccountResult>
}
