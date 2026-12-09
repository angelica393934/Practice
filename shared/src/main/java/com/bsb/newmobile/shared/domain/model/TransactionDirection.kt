package com.bsb.newmobile.shared.domain.model

enum class TransactionDirection {
    DEBIT,
    CREDIT;

    companion object {
        fun fromString(value: String?): TransactionDirection =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: DEBIT
    }
}
