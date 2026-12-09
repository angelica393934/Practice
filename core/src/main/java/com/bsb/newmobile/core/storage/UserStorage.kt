package com.bsb.newmobile.core.storage

import com.bsb.newmobile.core.datastore.PreferenceDataStore
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import javax.inject.Inject

class UserStorage @Inject constructor(
    override val preferenceDataStore: PreferenceDataStore,
    override val securePreferenceDataStore: SecuredPreferenceDataStore,
    override val inMemoryStorage: InMemoryStorage,
) : ScopedStorage {

    override suspend fun clear() {

    }
}
