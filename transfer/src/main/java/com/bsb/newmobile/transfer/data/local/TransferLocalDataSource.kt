package com.bsb.newmobile.transfer.data.local

import com.bsb.newmobile.core.base.LocalDataSource
import com.bsb.newmobile.core.database.dao.RecentRecipientDao
import com.bsb.newmobile.core.database.entitiy.RecentRecipientEntity
import com.bsb.newmobile.core.database.utils.safeDbCall
import com.bsb.newmobile.core.datastore.ObjectPreferenceKey
import com.bsb.newmobile.core.datastore.PreferenceDataStore
import com.bsb.newmobile.core.datastore.objectPreferencesKey
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data class TempRecipientData(
    val inquiryId: String,
    val name: String,
    val bankCode: String,
    val bankName: String,
    val accountNumber: String,
    val aliasName: String? = null,
)

interface TransferLocalDataSource : LocalDataSource {
    suspend fun saveTempRecipient(data: TempRecipientData)
    suspend fun getTempRecipient(): TempRecipientData?
    suspend fun clearTempRecipient()
    suspend fun getRecentRecipients(limit: Int): List<RecentRecipientEntity>
    suspend fun saveRecentRecipient(entity: RecentRecipientEntity, keep: Int)
}

class TransferLocalDataSourceImpl @Inject constructor(
    private val preferenceDataStore: PreferenceDataStore,
    private val recentRecipientDao: RecentRecipientDao,
) : TransferLocalDataSource {

    companion object {
        val TEMP_RECIPIENT: ObjectPreferenceKey<TempRecipientData> =
            objectPreferencesKey("TEMP_RECIPIENT", TempRecipientData.serializer())
    }

    override suspend fun saveTempRecipient(data: TempRecipientData) {
        preferenceDataStore.saveObject(TEMP_RECIPIENT, data)
    }

    override suspend fun getTempRecipient(): TempRecipientData? {
        return preferenceDataStore.getObject(TEMP_RECIPIENT)
    }

    override suspend fun clearTempRecipient() {
        preferenceDataStore.remove(TEMP_RECIPIENT.key)
    }

    override suspend fun getRecentRecipients(limit: Int): List<RecentRecipientEntity> = safeDbCall {
        recentRecipientDao.getRecent(limit)
    }

    override suspend fun saveRecentRecipient(entity: RecentRecipientEntity, keep: Int) =
        safeDbCall {
            recentRecipientDao.upsert(entity)
            recentRecipientDao.trimTo(keep)
        }
}
