package com.bsb.newmobile.core.storage

import androidx.datastore.preferences.core.stringPreferencesKey
import com.bsb.newmobile.core.datastore.PreferenceDataStore
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.datastore.objectPreferencesKey
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import javax.inject.Inject

class NotificationStorage @Inject constructor(
    override val preferenceDataStore: PreferenceDataStore,
    override val securePreferenceDataStore: SecuredPreferenceDataStore,
    override val inMemoryStorage: InMemoryStorage,
) : ScopedStorage {
    suspend fun setTopics(data: List<String>) {
        preferenceDataStore.saveObject(NOTIFICATION_TOPICS, data)
    }

    fun getTopics(): List<String> {
        return preferenceDataStore.getObjectEager(
            NOTIFICATION_TOPICS,
            emptyList()
        )
    }

    suspend fun setFcmToken(token: String) {
        preferenceDataStore.save(FCM_TOKEN, token)
    }

    fun getFcmToken(): String? {
        return preferenceDataStore.getEager(FCM_TOKEN)
    }

    override suspend fun clear() {
        preferenceDataStore.remove(NOTIFICATION_TOPICS.key)
        preferenceDataStore.remove(FCM_TOKEN)
    }
}

private val NOTIFICATION_TOPICS =
    objectPreferencesKey("notification_topics", ListSerializer(String.serializer()))

private val FCM_TOKEN = stringPreferencesKey("fcm_token")

