package com.bsb.newmobile.core.database.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

// todo reset this before releasing to playstore

val MIGRATION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `recent_recipients` (
                `bankCode` TEXT NOT NULL,
                `accountNumber` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `bankName` TEXT NOT NULL,
                `alias` TEXT NOT NULL,
                `lastTransferAt` INTEGER NOT NULL,
                PRIMARY KEY(`bankCode`, `accountNumber`)
            )
            """.trimIndent()
        )
    }
}

// Drops the table of the removed sample note demo
val MIGRATION_2_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `sample_notes`")
    }
}
