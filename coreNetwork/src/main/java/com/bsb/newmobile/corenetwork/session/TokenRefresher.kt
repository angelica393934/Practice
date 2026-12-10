package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.request.RefreshTokenRequest
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

sealed interface TokenRefreshResult {
    data class Refreshed(val accessToken: String) : TokenRefreshResult

    /** The session cannot be renewed, so the user has to log in again. */
    data object Expired : TokenRefreshResult

    /**
     * The session the request was sent with was already ended, e.g. by a logout, which starts its
     * own anonymous session. Nothing is renewed and the user is not told the session expired.
     */
    data object Ended : TokenRefreshResult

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

@Singleton
class TokenRefresherImpl @Inject constructor(
    private val apiClient: RefreshTokenApiClient,
    private val anonymousTokenGenerator: AnonymousTokenGenerator,
    private val sessionStore: SessionStore,
) : TokenRefresher {

    // One renewal at a time, so requests that fail together share its result
    private val lock = Mutex()

    override suspend fun refresh(failedAccessToken: String): TokenRefreshResult =
        withSessionLock {
            val accessToken = sessionStore.accessToken()
            val refreshToken = sessionStore.refreshToken()
            when {
                // A logout ended the session after this request was sent
                sessionStore.isEnded(failedAccessToken) || accessToken.isNullOrEmpty() ->
                    TokenRefreshResult.Ended

                // A concurrent request already renewed the session while this one waited
                accessToken != failedAccessToken -> TokenRefreshResult.Refreshed(accessToken)

                refreshToken.isNullOrEmpty() -> requestNewAnonymousToken()
                else -> requestNewTokens(refreshToken)
            }
        }

    override suspend fun restore(): TokenRefreshResult =
        withSessionLock {
            val accessToken = sessionStore.accessToken()
            // A concurrent request may have restored the session while this one waited. A refresh
            // token alone is a leftover: login saves both in one write, and the renewal here
            // removes it so the app cannot stay without a session.
            if (accessToken.isNullOrEmpty()) {
                requestNewAnonymousToken()
            } else {
                TokenRefreshResult.Refreshed(accessToken)
            }
        }

    private suspend fun withSessionLock(block: suspend () -> TokenRefreshResult): TokenRefreshResult =
        lock.withLock {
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
        if (newAccessToken.isEmpty()) return TokenRefreshResult.Expired

        val isSaved = sessionStore.saveRefreshed(
            expectedRefreshToken = refreshToken,
            accessToken = newAccessToken,
            refreshToken = data?.refreshToken.orEmpty(),
        )
        return if (isSaved) TokenRefreshResult.Refreshed(newAccessToken) else TokenRefreshResult.Ended
    }

    private companion object {
        val CLIENT_ERROR_CODES = 400..499
        val TEMPORARY_ERROR_CODES = setOf(408, 429)
    }
}
