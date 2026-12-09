package com.bsb.newmobile.core.database

import android.content.Context
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import com.bsb.newmobile.core.BuildConfig
import com.bsb.newmobile.core.database.converter.InstantConverter
import com.bsb.newmobile.core.database.dao.RecentRecipientDao
import com.bsb.newmobile.core.database.entitiy.RecentRecipientEntity
import com.bsb.newmobile.core.database.migration.MIGRATION_1_2
import com.bsb.newmobile.core.database.migration.MIGRATION_2_3
import com.bsb.newmobile.core.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver

internal object DbConfig {
    const val DB_NAME = "nbs_banking_db"
    const val DATABASE_VERSION = 4
}

@Database(
    entities = [
        RecentRecipientEntity::class,
    ],
    version = DbConfig.DATABASE_VERSION,
    exportSchema = false,
)
@ColumnTypeConverters(InstantConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recentRecipientDao(): RecentRecipientDao

    companion object {

        @Volatile
        private var dBankProDatabaseInstance: AppDatabase? = null

        fun getInstance(
            context: Context,
            sqlLiteDriver: SQLiteDriver,
            @IoDispatcher ioDispatcher: CoroutineDispatcher
        ): AppDatabase =
            dBankProDatabaseInstance ?: synchronized(this) {
                val passphrase: ByteArray = BuildConfig.DB_CIPHER_KEY.toByteArray()
                val driver = SQLCipherDriver(
                    passphrase,
                    null,
                    null
                )

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DbConfig.DB_NAME,
                )
                    .setDriver(sqlLiteDriver)
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .setQueryCoroutineContext(ioDispatcher)
                    .build()
                dBankProDatabaseInstance = instance
                instance
            }
    }
}
