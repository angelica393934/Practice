package com.bsb.newmobile.core.storage

import com.bsb.newmobile.core.datastore.PreferenceDataStore
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore

interface ScopedStorage {
    val preferenceDataStore: PreferenceDataStore
    val securePreferenceDataStore: SecuredPreferenceDataStore
    val inMemoryStorage: InMemoryStorage

    suspend fun clear()
}
