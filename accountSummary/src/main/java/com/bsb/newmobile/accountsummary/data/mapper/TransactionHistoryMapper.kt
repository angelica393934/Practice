package com.bsb.newmobile.accountsummary.data.mapper

import com.bsb.newmobile.accountsummary.domain.model.TransactionDirection
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.shared.data.model.response.TransactionItemResponse
import com.bsb.newmobile.shared.data.model.response.TransferItemResponse
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

private val INDONESIAN_MONTHS = arrayOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

fun TransactionItemResponse.toDomain(fallbackAccountNumber: String? = null): TransactionHistoryItem {
    val rawDate = transactedAt ?: postedAt.orEmpty()
    val dateGroup = extractDateGroup(rawDate)
    val headerDate = formatDateHeader(dateGroup)

    val amountDouble = amount.toDoubleOrNull() ?: 0.0
    val amountLong = amountDouble.toLong()

    val dir = TransactionDirection.fromString(direction)
    val formattedAmountStr = formatAmount(amountLong, dir)

    val itemCategory = category.orEmpty()
    val itemCategoryLabel = categoryLabel ?: category.orEmpty()

    return TransactionHistoryItem(
        id = id,
        transactedAt = rawDate,
        dateGroupKey = dateGroup,
        formattedDateHeader = headerDate,
        category = itemCategory,
        categoryLabel = itemCategoryLabel,
        title = title.orEmpty(),
        description = description.orEmpty(),
        accountNumber = accountNumber ?: fallbackAccountNumber.orEmpty(),
        direction = dir,
        amount = amountLong,
        formattedAmount = formattedAmountStr,
        reference = reference,
        status = status,
        sourceAccount = sourceAccount,
        destinationAccount = destinationAccount,
        // TODO(unconfirmed): a missing isRead is treated as read (U9)
        isRead = isRead ?: true,
    )
}

fun TransferItemResponse.toDomain(): TransactionHistoryItem {
    val rawDate = transactedAt.orEmpty()
    val dateGroup = extractDateGroup(rawDate)
    val amountLong = (amount.toDoubleOrNull() ?: 0.0).toLong()

    val dir = TransactionDirection.DEBIT
    val itemCategory = transferType.orEmpty()

    return TransactionHistoryItem(
        id = reference,
        transactedAt = rawDate,
        dateGroupKey = dateGroup,
        formattedDateHeader = formatDateHeader(dateGroup),
        category = itemCategory,
        categoryLabel = itemCategory,
        title = title.orEmpty(),
        description = listOfNotNull(destinationName, destinationAccountNumber).joinToString(" · "),
        accountNumber = sourceAccountNumber.orEmpty(),
        direction = dir,
        amount = amountLong,
        formattedAmount = formatAmount(amountLong, dir),
        reference = reference,
        status = status,
        sourceAccount = sourceAccountNumber,
        destinationAccount = destinationAccountNumber,
        // TODO(unconfirmed): a missing isRead is treated as read (U9)
        isRead = isRead ?: true,
    )
}

fun extractDateGroup(rawDate: String?): String {
    if (rawDate.isNullOrBlank()) return ""

    val epochSeconds = rawDate.toLongOrNull()
    if (epochSeconds != null) {
        val millis = if (rawDate.length <= 10) epochSeconds * 1000L else epochSeconds
        val instant = Instant.ofEpochMilli(millis)
        val zonedDateTime = instant.atZone(ZoneId.of("Asia/Jakarta"))
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            zonedDateTime.year,
            zonedDateTime.monthValue,
            zonedDateTime.dayOfMonth
        )
    }

    if (rawDate.length >= 10 && rawDate[4] == '-' && rawDate[7] == '-') {
        return rawDate.substring(0, 10)
    }

    return rawDate
}

fun formatDateHeader(dateGroup: String): String {
    val parts = dateGroup.split("-")
    if (parts.size == 3) {
        val year = parts[0]
        val monthIndex = (parts[1].toIntOrNull() ?: 1) - 1
        val day = parts[2].toIntOrNull() ?: 1
        val monthName = INDONESIAN_MONTHS.getOrElse(monthIndex) { parts[1] }
        return "$day $monthName $year"
    }
    return dateGroup
}

fun formatAmount(amount: Long, direction: TransactionDirection): String {
    val sign = if (direction == TransactionDirection.CREDIT) "+" else "-"
    val formattedNumber = String.format(Locale.US, "%,d", amount)
    return "$sign Rp$formattedNumber"
}
