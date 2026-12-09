package com.bsb.newmobile.membership.domain.repository

import com.bsb.newmobile.core.base.BaseRepository
import com.bsb.newmobile.membership.domain.model.CreateCredentialsData
import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.model.SetLoginPinData

interface MembershipRepository : BaseRepository {
    suspend fun loginWithPassword(userId: String, password: String): LoginData
    suspend fun loginWithPin(pin: String): LoginData
    suspend fun loginWithBiometric(timestamp: String, nonce: String, signature: String): LoginData
    suspend fun createCredentials(userId: String, password: String): CreateCredentialsData
    suspend fun setLoginPin(pin: String): SetLoginPinData
}
