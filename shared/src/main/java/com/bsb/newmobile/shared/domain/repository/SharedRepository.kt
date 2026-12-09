package com.bsb.newmobile.shared.domain.repository

import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.model.Profile

interface SharedRepository {
    suspend fun generateAnonymousToken(waitForConnection: Boolean = true): AnonymousSessionData
    suspend fun logout()
    suspend fun getProfile(): Profile
}
