package com.bsb.newmobile.core.database.di

import android.content.Context
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.bsb.newmobile.core.BuildConfig
import com.bsb.newmobile.core.database.AppDatabase
import com.bsb.newmobile.core.database.dao.RecentRecipientDao
import com.bsb.newmobile.core.di.IoDispatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val passphrase: ByteArray = BuildConfig.DB_CIPHER_KEY.toByteArray()

    @Provides
    @Singleton
    @StandardDriver
    fun provideDriver(): SQLiteDriver = AndroidSQLiteDriver()

    @Provides
    @Singleton
    @CipherDriver
    fun provideCipherDriver(): SQLiteDriver = SQLCipherDriver(passphrase, null, null)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        @CipherDriver sqlLiteDriver: SQLiteDriver,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): AppDatabase = AppDatabase.getInstance(context, sqlLiteDriver, ioDispatcher)

    @Provides
    fun provideRecentRecipientDao(database: AppDatabase): RecentRecipientDao =
        database.recentRecipientDao()
}
