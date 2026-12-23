package com.bsb.newmobile.dashboard.presentation.message

import com.bsb.newmobile.accountsummary.domain.model.TransactionDirection
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.accountsummary.domain.model.formatIndonesianDate
import com.bsb.newmobile.dashboard.domain.model.NotificationAction
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId

fun NotificationAction.toUi(): MessageActionUi = MessageActionUi(
    type = type,
    label = label,
    url = url,
)

fun NotificationItem.toUiModel(): MessageItem {
    val localDate = parseEpochToLocalDate(createdAt)
    val dateIso = localDate.toString()
    val formattedHeader = formatIndonesianDate(dateIso)
    val parsedAmount = extractAmountFromBody(body)
    val messageStatus = determineStatus(title, body)

    return MessageItem(
        id = id,
        title = title,
        sourceAccount = "-",
        destinationAccount = reference ?: "-",
        amount = parsedAmount,
        isDebit = true,
        status = messageStatus,
        category = category,
        body = body,
        isRead = isRead,
        createdAt = createdAt,
        date = localDate,
        dateGroupKey = dateIso,
        formattedDateHeader = formattedHeader,
        reference = reference,
        action = action?.toUi(),
    )
}

fun TransactionHistoryItem.toMessageItem(): MessageItem {
    val localDate = runCatching { LocalDate.parse(dateGroupKey) }
        .getOrElse { parseEpochToLocalDate(transactedAt) }

    val srcAcc = sourceAccount.orEmpty().ifBlank { "-" }
    val destAcc = destinationAccount.orEmpty().ifBlank { "-" }
    val msgStatus = determineStatus(status, title, description)

    return MessageItem(
        id = id,
        title = title.ifBlank { "-" },
        sourceAccount = srcAcc,
        destinationAccount = destAcc,
        amount = amount,
        isDebit = direction == TransactionDirection.DEBIT,
        status = msgStatus,
        category = category,
        body = description,
        isRead = isRead,
        createdAt = transactedAt,
        date = localDate,
        dateGroupKey = dateGroupKey,
        formattedDateHeader = formattedDateHeader,
        reference = reference,
        action = null,
    )
}

internal fun parseEpochToLocalDate(createdAt: String): LocalDate {
    val epoch = createdAt.toLongOrNull()
    return if (epoch != null) {
        val instant = if (epoch < 100_000_000_000L) {
            Instant.ofEpochSecond(epoch)
        } else {
            Instant.ofEpochMilli(epoch)
        }
        instant.atZone(ZoneId.of("Asia/Jakarta")).toLocalDate()
    } else {
        runCatching { LocalDate.parse(createdAt) }
            .getOrElse {
                runCatching { OffsetDateTime.parse(createdAt).toLocalDate() }
                    .getOrElse { LocalDate.now() }
            }
    }
}

private val amountRegex = Regex("""Rp\s*([0-9.,]+)""", RegexOption.IGNORE_CASE)

internal fun extractAmountFromBody(body: String): Long {
    val match = amountRegex.find(body) ?: return 0L
    val numberStr = match.groupValues[1]
        .replace(".", "")
        .replace(",", "")
    return numberStr.toLongOrNull() ?: 0L
}

internal fun determineStatus(statusStr: String?, title: String, body: String): MessageStatus {
    if (!statusStr.isNullOrBlank()) {
        val s = statusStr.trim().uppercase()
        when {
            s in listOf("SUCCESS", "SUCCESSFUL", "BERHASIL", "SETTLED", "DONE", "COMPLETED", "OK") -> return MessageStatus.SUCCESS
            s in listOf("FAILED", "FAILURE", "GAGAL", "REJECTED", "ERROR", "CANCELLED", "CANCELED", "DECLINED") -> return MessageStatus.FAILED
            s in listOf(
                "PENDING", "IN_PROGRESS", "IN_PROCESS", "IN_PROSES", "PROSES", "DIPROSES", "DI_PROSES",
                "DALAM PROSES", "DALAM_PROSES", "PENDING_PROCESS", "PROCESSING", "WAITING",
                "SETTLEMENT_PENDING", "BELUM_PASTI", "INPROGRESS", "INPROCESS"
            ) || s.contains("PENDING") || s.contains("PROSES") || s.contains("PROCESS") || s.contains("WAITING") -> return MessageStatus.IN_PROGRESS
        }
    }
    return determineStatus(title, body)
}

internal fun determineStatus(title: String, body: String): MessageStatus {
    val text = "$title $body".lowercase()
    return when {
        text.contains("gagal") || text.contains("failed") || text.contains("batal") || text.contains("rejected") || text.contains("error") -> MessageStatus.FAILED
        text.contains("proses") || text.contains("process") || text.contains("pending") || text.contains("diproses") || text.contains("tunggu") || text.contains("menunggu") || text.contains("dalam proses") -> MessageStatus.IN_PROGRESS
        else -> MessageStatus.SUCCESS
    }
}

fun MessageItem.matchesFilter(filter: MessageFilterState): Boolean {
    if (filter.isDefault) return true

    val start = filter.startDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val end = filter.endDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val status = filter.statusFilter.status

    val isInDateRange = (start == null || !date.isBefore(start)) &&
            (end == null || !date.isAfter(end))
    if (!isInDateRange) return false

    if (status != null && this.status != status) return false

    return true
}

