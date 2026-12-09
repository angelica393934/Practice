package com.bsb.newmobile.accountsummary.domain.model

enum class TransactionCategoryFilter(
    val label: String,
    val apiStatus: String?,
    val apiDirection: String?,
) {
    ALL("Semua", null, null),
    INCOME("Uang Masuk", null, "CREDIT"),
    OUTCOME("Uang Keluar", null, "DEBIT");
}

data class TransactionFilterState(
    val startDate: String? = null,
    val endDate: String? = null,
    val categoryFilter: TransactionCategoryFilter = TransactionCategoryFilter.ALL,
    val days: Int? = null,
) {
    val isDefault: Boolean
        get() = startDate == null && endDate == null &&
                categoryFilter == TransactionCategoryFilter.ALL &&
                days == null

    val hasDate: Boolean get() = !startDate.isNullOrBlank() && !endDate.isNullOrBlank()
    val hasCategory: Boolean get() = categoryFilter != TransactionCategoryFilter.ALL

    fun formattedDisplayRange(): String? {
        if (!hasDate) return null
        val startFormatted = formatIndonesianDate(startDate!!)
        val endFormatted = formatIndonesianDate(endDate!!)
        return "$startFormatted – $endFormatted"
    }

    fun formattedChipRange(): String? {
        if (!hasDate) return null
        val startSlash = formatSlashDate(startDate!!)
        val endSlash = formatSlashDate(endDate!!)
        return "$startSlash – $endSlash"
    }

    companion object {
        val DEFAULT = TransactionFilterState()
    }
}

private val MONTH_NAMES = arrayOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

fun formatIndonesianDate(isoDate: String): String {
    val parts = isoDate.split("-")
    if (parts.size == 3) {
        val year = parts[0]
        val month = (parts[1].toIntOrNull() ?: 1) - 1
        val day = parts[2].toIntOrNull() ?: 1
        val monthName = MONTH_NAMES.getOrElse(month) { parts[1] }
        return "$day $monthName $year"
    }
    return isoDate
}

fun formatSlashDate(isoDate: String): String {
    val parts = isoDate.split("-")
    if (parts.size == 3) {
        val year = parts[0]
        val month = parts[1].toIntOrNull() ?: 1
        val day = parts[2].toIntOrNull() ?: 1
        return "$day/$month/$year"
    }
    return isoDate
}

