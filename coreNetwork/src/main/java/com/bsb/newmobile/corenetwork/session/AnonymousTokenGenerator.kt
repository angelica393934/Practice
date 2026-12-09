package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.BuildConfig
import com.bsb.newmobile.corenetwork.di.RefreshClient
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import dagger.Lazy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Base64
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

interface AnonymousTokenGenerator {
    suspend fun generate(waitForConnection: Boolean = true): AnonymousSessionDataResponse?

    suspend fun renew(): String
}

class AnonymousTokenGeneratorImpl @Inject constructor(
    private val apiClient: Lazy<AnonymousTokenApiClient>,
    @RefreshClient private val renewalApiClient: AnonymousTokenApiClient,
    private val securedPreferenceDataStore: SecuredPreferenceDataStore
) : AnonymousTokenGenerator {

    override suspend fun generate(waitForConnection: Boolean): AnonymousSessionDataResponse? {
        val refreshToken = securedPreferenceDataStore.getEager(TokenKeys.REFRESH_TOKEN)
        val data = safeApiCall {
            if (waitForConnection) {
                apiClient.get().generateAnonymousSession(BASIC_AUTH)
            } else {
                apiClient.get().generateAnonymousSessionWithoutRetry(BASIC_AUTH)
            }
        }.data
        saveSession(data?.accessToken.orEmpty(), refreshToken)
        return data
    }

    override suspend fun renew(): String {
        val refreshToken = securedPreferenceDataStore.getEager(TokenKeys.REFRESH_TOKEN)
        val data = safeApiCall {
            renewalApiClient.generateAnonymousSessionWithoutRetry(BASIC_AUTH)
        }.data
        return saveSession(data?.accessToken.orEmpty(), refreshToken)
    }

    private suspend fun saveSession(accessToken: String, previousRefreshToken: String?): String =
        AnonymousTokenLock.get().withLock {
            val isLoggedIn =
                securedPreferenceDataStore.getEager(TokenKeys.REFRESH_TOKEN) != previousRefreshToken
            when {
                isLoggedIn -> securedPreferenceDataStore.getEager(TokenKeys.AUTH_TOKEN).orEmpty()
                accessToken.isEmpty() -> ""
                else -> {
                    securedPreferenceDataStore.remove(TokenKeys.REFRESH_TOKEN)
                    securedPreferenceDataStore.save(TokenKeys.AUTH_TOKEN, accessToken)
                    awaitStoredTokens(accessToken)
                    accessToken
                }
            }
        }

    private suspend fun awaitStoredTokens(accessToken: String) {
        withTimeoutOrNull(STORE_SYNC_TIMEOUT_MILLIS.milliseconds) {
            securedPreferenceDataStore.observeOrNull(TokenKeys.AUTH_TOKEN)
                .first { it == accessToken }
            securedPreferenceDataStore.observeOrNull(TokenKeys.REFRESH_TOKEN)
                .first { it.isNullOrEmpty() }
        }
    }

    private companion object {
        const val STORE_SYNC_TIMEOUT_MILLIS = 1_000L
        val BASIC_AUTH: String = "Basic " + Base64.getEncoder().encodeToString(
            "${BuildConfig.ANONYMOUS_USERNAME}:${BuildConfig.ANONYMOUS_PASSWORD}".toByteArray()
        )
    }
}
