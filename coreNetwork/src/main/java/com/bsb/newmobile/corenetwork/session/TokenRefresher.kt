package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.request.RefreshTokenRequest
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

sealed interface TokenRefreshResult {
    data class Refreshed(val accessToken: String) : TokenRefreshResult

    /** The session cannot be renewed, so the user has to log in again. */
    data object Expired : TokenRefreshResult

    /** The refresh could not finish, e.g. no connection, so the session is kept. */
    data object Failed : TokenRefreshResult
}

interface TokenRefresher {
    /**
     * Renews the session that rejected [failedAccessToken]. Only a session started by the login API
     * has a stored refresh token, so a session without one gets a new anonymous token instead.
     */
    suspend fun refresh(failedAccessToken: String): TokenRefreshResult

    /**
     * Starts the anonymous session that a failed token call left missing, so the app recovers
     * without going back to the splash.
     */
    suspend fun restore(): TokenRefreshResult
}

class TokenRefresherImpl @Inject constructor(
    private val apiClient: RefreshTokenApiClient,
    private val anonymousTokenGenerator: AnonymousTokenGenerator,
    private val securedPreferenceDataStore: SecuredPreferenceDataStore
) : TokenRefresher {

    override suspend fun refresh(failedAccessToken: String): TokenRefreshResult =
        withSessionLock {
            val refreshToken = securedPreferenceDataStore.getEager(TokenKeys.REFRESH_TOKEN)
            val accessToken = securedPreferenceDataStore.getEager(TokenKeys.AUTH_TOKEN)
            when {
                // A concurrent request already renewed the session while this one waited
                !accessToken.isNullOrEmpty() && accessToken != failedAccessToken ->
                    TokenRefreshResult.Refreshed(accessToken)

                // A logout cleared the session after this request was sent, and it makes its
                // own anonymous token, so a late failure must not start another one
                accessToken.isNullOrEmpty() -> TokenRefreshResult.Expired

                refreshToken.isNullOrEmpty() -> requestNewAnonymousToken()
                else -> requestNewTokens(refreshToken)
            }
        }

    override suspend fun restore(): TokenRefreshResult =
        withSessionLock {
            val accessToken = securedPreferenceDataStore.getEager(TokenKeys.AUTH_TOKEN)
            // A concurrent request may have restored the session while this one waited. A refresh
            // token alone is a leftover: login saves the access token first, and the renewal
            // here removes it so the app cannot stay without a session.
            if (accessToken.isNullOrEmpty()) {
                requestNewAnonymousToken()
            } else {
                TokenRefreshResult.Refreshed(accessToken)
            }
        }

    private suspend fun withSessionLock(block: suspend () -> TokenRefreshResult): TokenRefreshResult =
        RefreshSessionLock.get().withLock {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: ApiException) {
                Timber.e(e, "Session renewal rejected with status ${e.httpStatusCode}")
                if (e.httpStatusCode in CLIENT_ERROR_CODES && e.httpStatusCode !in TEMPORARY_ERROR_CODES) {
                    TokenRefreshResult.Expired
                } else {
                    TokenRefreshResult.Failed
                }
            } catch (e: Exception) {
                Timber.e(e, "Session renewal failed")
                TokenRefreshResult.Failed
            }
        }

    private suspend fun requestNewAnonymousToken(): TokenRefreshResult {
        val accessToken = anonymousTokenGenerator.renew()
        return if (accessToken.isEmpty()) {
            TokenRefreshResult.Expired
        } else {
            TokenRefreshResult.Refreshed(accessToken)
        }
    }

    private suspend fun requestNewTokens(refreshToken: String): TokenRefreshResult {
        val data = safeApiCall {
            apiClient.refreshToken(RefreshTokenRequest(refreshToken = refreshToken))
        }.data
        val newAccessToken = data?.accessToken.orEmpty()
        val newRefreshToken = data?.refreshToken.orEmpty()

        // A logout during the call cleared the session, so it must not be brought back
        val isSessionCleared =
            securedPreferenceDataStore.getEager(TokenKeys.REFRESH_TOKEN) != refreshToken
        if (newAccessToken.isEmpty() || isSessionCleared) return TokenRefreshResult.Expired

        if (newRefreshToken.isNotEmpty()) {
            securedPreferenceDataStore.save(TokenKeys.REFRESH_TOKEN, newRefreshToken)
        }
        securedPreferenceDataStore.save(TokenKeys.AUTH_TOKEN, newAccessToken)
        awaitStoredToken(newAccessToken)
        return TokenRefreshResult.Refreshed(newAccessToken)
    }

    // getEager reads an in-memory copy that updates after save returns. Without this wait the next
    // request in the queue would see the old tokens and spend the rotated refresh token again.
    private suspend fun awaitStoredToken(accessToken: String) {
        withTimeoutOrNull(STORE_SYNC_TIMEOUT_MILLIS.milliseconds) {
            securedPreferenceDataStore.observeOrNull(TokenKeys.AUTH_TOKEN)
                .first { it == accessToken }
        }
    }

    private companion object {
        val CLIENT_ERROR_CODES = 400..499
        val TEMPORARY_ERROR_CODES = setOf(408, 429)
        const val STORE_SYNC_TIMEOUT_MILLIS = 1_000L
    }
}
