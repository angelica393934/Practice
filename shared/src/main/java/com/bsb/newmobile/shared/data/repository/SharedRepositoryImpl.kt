package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.session.AnonymousTokenGenerator
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.shared.data.mapper.toDomain
import com.bsb.newmobile.shared.data.remote.SharedApiClient
import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.model.Profile
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import javax.inject.Inject

class SharedRepositoryImpl @Inject constructor(
    private val apiClient: SharedApiClient,
    private val anonymousTokenGenerator: AnonymousTokenGenerator,
    private val securedPreferenceDataStore: SecuredPreferenceDataStore
) : SharedRepository {
    override suspend fun generateAnonymousToken(waitForConnection: Boolean): AnonymousSessionData =
        anonymousTokenGenerator.generate(waitForConnection).toDomain()

    override suspend fun logout() {
        try {
            safeApiCall { apiClient.logout() }
        } finally {
            securedPreferenceDataStore.remove(
                TokenKeys.AUTH_TOKEN,
                TokenKeys.REFRESH_TOKEN,
                TokenKeys.ACTIVATION_TOKEN
            )
        }
    }

    override suspend fun getProfile(): Profile {
        val response = safeApiCall { apiClient.getProfile() }
        return response.data.toDomain()
    }
}
