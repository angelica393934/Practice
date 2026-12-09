package com.bsb.newmobile.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.bsb.newmobile.core.database.entitiy.RecentRecipientEntity

@Dao
interface RecentRecipientDao {
    @Query("SELECT * FROM recent_recipients ORDER BY lastTransferAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<RecentRecipientEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentRecipientEntity)

    @Query(
        "DELETE FROM recent_recipients WHERE rowid NOT IN " +
                "(SELECT rowid FROM recent_recipients ORDER BY lastTransferAt DESC LIMIT :keep)"
    )
    suspend fun trimTo(keep: Int)

    @Query("DELETE FROM recent_recipients")
    suspend fun clear()
}
