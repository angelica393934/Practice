package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.corenetwork.BuildConfig
import com.bsb.newmobile.corenetwork.di.RefreshClient
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import dagger.Lazy
import java.util.Base64
import javax.inject.Inject

interface AnonymousTokenGenerator {
    suspend fun generate(waitForConnection: Boolean = true): AnonymousSessionDataResponse?

    suspend fun renew(): String
}

class AnonymousTokenGeneratorImpl @Inject constructor(
    private val apiClient: Lazy<AnonymousTokenApiClient>,
    @RefreshClient private val renewalApiClient: AnonymousTokenApiClient,
    private val sessionStore: SessionStore,
) : AnonymousTokenGenerator {

    override suspend fun generate(waitForConnection: Boolean): AnonymousSessionDataResponse? {
        // Read before the call, so a login that finishes during it is kept
        val refreshToken = sessionStore.refreshToken()
        val data = safeApiCall {
            if (waitForConnection) {
                apiClient.get().generateAnonymousSession(BASIC_AUTH)
            } else {
                apiClient.get().generateAnonymousSessionWithoutRetry(BASIC_AUTH)
            }
        }.data
        sessionStore.saveAnonymous(data?.accessToken.orEmpty(), refreshToken)
        return data
    }

    override suspend fun renew(): String {
        val refreshToken = sessionStore.refreshToken()
        val data = safeApiCall {
            renewalApiClient.generateAnonymousSessionWithoutRetry(BASIC_AUTH)
        }.data
        return sessionStore.saveAnonymous(data?.accessToken.orEmpty(), refreshToken)
    }

    private companion object {
        val BASIC_AUTH: String = "Basic " + Base64.getEncoder().encodeToString(
            "${BuildConfig.ANONYMOUS_USERNAME}:${BuildConfig.ANONYMOUS_PASSWORD}".toByteArray()
        )
    }
}
