package com.bsb.newmobile.core.database.entitiy

import androidx.room3.Entity
import kotlin.time.Instant

@Entity(
    tableName = "recent_recipients",
    primaryKeys = ["bankCode", "accountNumber"]
)
data class RecentRecipientEntity(
    val bankCode: String,
    val accountNumber: String,
    val name: String,
    val bankName: String,
    val alias: String,
    val lastTransferAt: Instant
)
