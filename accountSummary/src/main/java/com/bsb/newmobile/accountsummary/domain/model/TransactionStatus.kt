package com.bsb.newmobile.accountsummary.domain.model

enum class TransactionStatus {
    PENDING,
    SUCCESS,
    FAILED;

    companion object {
        fun fromString(value: String?): TransactionStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SUCCESS
    }
}

