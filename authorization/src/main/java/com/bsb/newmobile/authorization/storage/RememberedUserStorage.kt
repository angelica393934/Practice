package com.bsb.newmobile.authorization.storage

import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.encryption.EncryptedKey
import com.bsb.newmobile.core.encryption.encryptedKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class RememberedUser(
    val userId: String,
    val name: String
)

/**
 * Persists the user chosen with "Ingat ID Pengguna" on the login screen.
 * Kept across logout, so it only resets when the user removes it or the app data is wiped.
 */
@Singleton
class RememberedUserStorage @Inject constructor(
    private val securedPreferenceDataStore: SecuredPreferenceDataStore
) {
    companion object {
        val KEY_REMEMBERED_USER: EncryptedKey<RememberedUser> = encryptedKey("remembered_user_key")
    }

    // Distinct because the secured store also emits on unrelated writes such as token updates
    val rememberedUser: Flow<RememberedUser?> =
        securedPreferenceDataStore.observeOrNull(KEY_REMEMBERED_USER).distinctUntilChanged()

    suspend fun save(user: RememberedUser) {
        securedPreferenceDataStore.save(KEY_REMEMBERED_USER, user)
    }

    suspend fun clear() {
        securedPreferenceDataStore.remove(KEY_REMEMBERED_USER)
    }
}
