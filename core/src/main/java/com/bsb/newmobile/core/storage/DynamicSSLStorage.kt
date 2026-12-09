package com.bsb.newmobile.core.storage

import com.bsb.newmobile.core.datastore.PreferenceDataStore
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.encryption.encryptedKey
import com.bsb.newmobile.core.model.DynamicSSL
import javax.inject.Inject

class DynamicSSLStorage @Inject constructor(
    override val preferenceDataStore: PreferenceDataStore,
    override val securePreferenceDataStore: SecuredPreferenceDataStore,
    override val inMemoryStorage: InMemoryStorage,
) : ScopedStorage {
    suspend fun save(data: DynamicSSL) {
        securePreferenceDataStore.save(SECURE_DATA, data)
    }

    // Not getEager: its in-memory state can still be empty on a cold start
    suspend fun load(): DynamicSSL? = securePreferenceDataStore.get(SECURE_DATA)

    override suspend fun clear() {
        securePreferenceDataStore.remove(SECURE_DATA)
    }
}

private val SECURE_DATA = encryptedKey<DynamicSSL>("DynamicSSL")