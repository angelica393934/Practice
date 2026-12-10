package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.core.datastore.SecuredEditor
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Owns the session tokens. Each change is a single write that checks the session it expects in the
 * same transaction, so a login, logout or renewal is never half saved, and a late caller cannot
 * undo a newer session.
 */
interface SessionStore {
    suspend fun accessToken(): String?

    suspend fun refreshToken(): String?

    suspend fun activationToken(): String?

    /** Saves the session the login API started. */
    suspend fun saveLogin(accessToken: String, refreshToken: String)

    suspend fun saveActivationToken(token: String)

    /** Ends the activation and saves the session that create MPIN started. */
    suspend fun finishActivation(accessToken: String, refreshToken: String)

    /**
     * Saves renewed tokens for the session that held [expectedRefreshToken]. Returns false, saving
     * nothing, when that session was ended meanwhile, e.g. by a logout during the refresh call.
     */
    suspend fun saveRefreshed(
        expectedRefreshToken: String,
        accessToken: String,
        refreshToken: String,
    ): Boolean

    /**
     * Starts an anonymous session with [accessToken], replacing a leftover login session.
     * [expectedRefreshToken] is the refresh token read before the anonymous token was requested.
     * When it changed meanwhile a login finished, so that session is kept instead.
     *
     * @return the access token now in use, or empty when there is none
     */
    suspend fun saveAnonymous(accessToken: String, expectedRefreshToken: String?): String

    /** Ends the session, e.g. on logout. */
    suspend fun clear()

    /** Whether [accessToken] belonged to the session that [clear] ended last in this process. */
    fun isEnded(accessToken: String): Boolean
}

@Singleton
class SessionStoreImpl @Inject constructor(
    private val dataStore: SecuredPreferenceDataStore,
) : SessionStore {

    // A request still in flight when the session ended carries this token
    @Volatile
    private var endedAccessToken: String? = null

    override suspend fun accessToken(): String? = dataStore.get(TokenKeys.AUTH_TOKEN)

    override suspend fun refreshToken(): String? = dataStore.get(TokenKeys.REFRESH_TOKEN)

    override suspend fun activationToken(): String? = dataStore.get(TokenKeys.ACTIVATION_TOKEN)

    override suspend fun saveLogin(accessToken: String, refreshToken: String) {
        dataStore.edit { putSession(accessToken, refreshToken) }
    }

    override suspend fun saveActivationToken(token: String) {
        dataStore.save(TokenKeys.ACTIVATION_TOKEN, token)
    }

    override suspend fun finishActivation(accessToken: String, refreshToken: String) {
        dataStore.edit {
            remove(TokenKeys.ACTIVATION_TOKEN)
            putSession(accessToken, refreshToken)
        }
    }

    override suspend fun saveRefreshed(
        expectedRefreshToken: String,
        accessToken: String,
        refreshToken: String,
    ): Boolean {
        var isSaved = false
        dataStore.edit {
            if (this[TokenKeys.REFRESH_TOKEN] != expectedRefreshToken) return@edit
            putSession(accessToken, refreshToken)
            isSaved = true
        }
        return isSaved
    }

    override suspend fun saveAnonymous(accessToken: String, expectedRefreshToken: String?): String {
        var accessTokenInUse = ""
        dataStore.edit {
            accessTokenInUse = when {
                this[TokenKeys.REFRESH_TOKEN] != expectedRefreshToken ->
                    this[TokenKeys.AUTH_TOKEN].orEmpty()

                accessToken.isEmpty() -> ""
                else -> {
                    remove(TokenKeys.REFRESH_TOKEN)
                    this[TokenKeys.AUTH_TOKEN] = accessToken
                    accessToken
                }
            }
        }
        return accessTokenInUse
    }

    override suspend fun clear() {
        var clearedAccessToken: String? = null
        dataStore.edit {
            clearedAccessToken = this[TokenKeys.AUTH_TOKEN]
            remove(TokenKeys.AUTH_TOKEN, TokenKeys.REFRESH_TOKEN, TokenKeys.ACTIVATION_TOKEN)
        }
        clearedAccessToken?.let { endedAccessToken = it }
    }

    override fun isEnded(accessToken: String): Boolean = accessToken == endedAccessToken

    // An empty token from the API keeps the stored one
    private fun SecuredEditor.putSession(
        accessToken: String,
        refreshToken: String,
    ) {
        if (accessToken.isNotEmpty()) this[TokenKeys.AUTH_TOKEN] = accessToken
        if (refreshToken.isNotEmpty()) this[TokenKeys.REFRESH_TOKEN] = refreshToken
    }
}
