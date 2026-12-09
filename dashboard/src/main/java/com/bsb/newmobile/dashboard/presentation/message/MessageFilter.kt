package com.bsb.newmobile.dashboard.presentation.message

import androidx.annotation.StringRes
import com.bsb.newmobile.accountsummary.domain.model.formatIndonesianDate
import com.bsb.newmobile.accountsummary.domain.model.formatSlashDate
import com.bsb.newmobile.dashboard.R
import java.time.LocalDate

enum class MessageQuickDateOption(
    val days: Int,
    @StringRes val labelRes: Int,
) {
    TODAY(1, R.string.label_message_filter_today),
    THREE_DAYS(3, R.string.label_message_filter_three_days),
    SEVEN_DAYS(7, R.string.label_message_filter_seven_days),
}

enum class MessageStatusFilter(
    @StringRes val labelRes: Int,
    val status: MessageStatus?,
) {
    ALL(R.string.label_message_filter_all, null),
    SUCCESS(R.string.label_message_status_success, MessageStatus.SUCCESS),
    FAILED(R.string.label_message_status_failed, MessageStatus.FAILED),
    IN_PROGRESS(R.string.label_message_status_in_progress, MessageStatus.IN_PROGRESS),
}

data class MessageFilterState(
    val startDate: String? = null,
    val endDate: String? = null,
    val statusFilter: MessageStatusFilter = MessageStatusFilter.ALL,
    val quickDateOption: MessageQuickDateOption? = null,
) {
    val isDefault: Boolean
        get() = !hasDate && statusFilter == MessageStatusFilter.ALL && quickDateOption == null

    val hasDate: Boolean get() = !startDate.isNullOrBlank() && !endDate.isNullOrBlank()

    fun formattedDisplayRange(): String? {
        if (!hasDate) return null
        return "${formatIndonesianDate(startDate!!)} – ${formatIndonesianDate(endDate!!)}"
    }

    fun formattedChipRange(): String? {
        if (!hasDate) return null
        return "${formatSlashDate(startDate!!)} – ${formatSlashDate(endDate!!)}"
    }

    fun withQuickDateOption(option: MessageQuickDateOption, anchorDate: LocalDate = LocalDate.now()): MessageFilterState =
        if (quickDateOption == option) {
            copy(startDate = null, endDate = null, quickDateOption = null)
        } else {
            copy(
                startDate = anchorDate.minusDays(option.days.toLong() - 1).toString(),
                endDate = anchorDate.toString(),
                quickDateOption = option,
            )
        }

    companion object {
        val DEFAULT = MessageFilterState()
    }
}

fun List<MessageDateGroup>.applyFilter(filter: MessageFilterState): List<MessageDateGroup> {
    if (filter.isDefault) return this

    val start = filter.startDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val end = filter.endDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val status = filter.statusFilter.status

    return mapNotNull { group ->
        val isInDateRange = (start == null || !group.date.isBefore(start)) &&
                (end == null || !group.date.isAfter(end))
        if (!isInDateRange) return@mapNotNull null

        val items = if (status == null) group.items else group.items.filter { it.status == status }
        if (items.isEmpty()) null else group.copy(items = items)
    }
}