package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.bsb.newmobile.accountsummary.R
import com.bsb.newmobile.core.extensions.isNull
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val MONTH_NAMES_INDONESIA = arrayOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private val DAY_OF_WEEK_LABELS = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDatePickerBottomSheet(
    initialStartDate: String?,
    initialEndDate: String?,
    onDateRangeSelected: (startDate: String, endDate: String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxDate: LocalDate = LocalDate.now(),
    onExceed30DaysChanged: (Boolean) -> Unit = {},
) {
    val colors = Bsb.Color.baseColor

    val parsedInitialStart = remember(initialStartDate, maxDate) {
        initialStartDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }?.let {
            if (it.isAfter(maxDate)) maxDate else it
        }
    }
    val parsedInitialEnd = remember(initialEndDate, maxDate) {
        initialEndDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }?.let {
            if (it.isAfter(maxDate)) maxDate else it
        }
    }

    var selectedStart by remember { mutableStateOf(parsedInitialStart) }
    var selectedEnd by remember { mutableStateOf(parsedInitialEnd) }

    var currentYearMonth by remember {
        mutableStateOf(
            selectedStart?.let { YearMonth.of(it.year, it.month) } ?: YearMonth.from(maxDate)
        )
    }

    var showMonthYearPickerDialog by remember { mutableStateOf(false) }

    val daysDifference = if (selectedStart != null && selectedEnd != null) {
        ChronoUnit.DAYS.between(selectedStart, selectedEnd) + 1
    } else 0L

    val isExceed30Days = daysDifference > 30

    LaunchedEffect(isExceed30Days) {
        onExceed30DaysChanged(isExceed30Days)
    }

    BsbBottomSheet(
        onDismissRequest = {
            onExceed30DaysChanged(false)
            onDismissRequest()
        },
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = {
            onExceed30DaysChanged(false)
            onDismissRequest()
        },
        modifier = modifier,
        onPrimaryClick = {
            val start = selectedStart ?: maxDate
            val end = selectedEnd ?: start
            val formatter = DateTimeFormatter.ISO_LOCAL_DATE
            onExceed30DaysChanged(false)
            onDateRangeSelected(start.format(formatter), end.format(formatter))
        },
        primaryButtonText = stringResource(R.string.action_select_date),
        primaryButtonEnabled = selectedStart != null && selectedEnd != null && !isExceed30Days,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        ) {
            // Range Display Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.label_start),
                        style = if (selectedStart.isNull()) Bsb.Font.text3 else Bsb.Font.caption1,
                        color = if (selectedStart.isNull()) colors.gray950 else colors.gray400,
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                    Text(
                        text = selectedStart?.let { "${it.dayOfMonth} ${MONTH_NAMES_INDONESIA[it.monthValue - 1]}" } ?: "-",
                        style = Bsb.Font.heading2,
                        color = colors.gray950,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.label_end),
                        style = if (selectedEnd.isNull()) Bsb.Font.text3 else Bsb.Font.caption1,
                        color = colors.gray400,
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                    Text(
                        text = selectedEnd?.let { "${it.dayOfMonth} ${MONTH_NAMES_INDONESIA[it.monthValue - 1]}" } ?: "-",
                        style = Bsb.Font.heading2,
                        color = colors.gray950,
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_4))

            // Month Navigator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.safeClickable {
                        showMonthYearPickerDialog = true
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
                ) {
                    Text(
                        text = "${MONTH_NAMES_INDONESIA[currentYearMonth.monthValue - 1]} ${currentYearMonth.year}",
                        style = Bsb.Font.text5,
                        color = colors.gray950,
                    )
                    Icon(
                        painter = painterResource(id = Bsb.Icon.sys.arrowDropdown),
                        contentDescription = null,
                        modifier = Modifier.size(Dimension.SIZE_24),
                        tint = colors.gray950,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                    Box(
                        modifier = Modifier
                            .size(Dimension.SIZE_36)
                            .clip(CircleShape)
                            .border(Dimension.SIZE_1, colors.gray200, CircleShape)
                            .safeClickable(
                                role = Role.Button,
                                onClick = { currentYearMonth = currentYearMonth.minusMonths(1) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_chevron_left),
                            contentDescription = "Previous Month",
                            modifier = Modifier.size(Dimension.SIZE_18),
                            tint = colors.gray700,
                        )
                    }

                    val isNextMonthEnabled = currentYearMonth.isBefore(YearMonth.from(maxDate))

                    Box(
                        modifier = Modifier
                            .size(Dimension.SIZE_36)
                            .clip(CircleShape)
                            .border(
                                Dimension.SIZE_1,
                                if (isNextMonthEnabled) colors.gray200 else colors.gray100,
                                CircleShape
                            )
                            .safeClickable(
                                role = Role.Button,
                                enabled = isNextMonthEnabled,
                                onClick = { currentYearMonth = currentYearMonth.plusMonths(1) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_chevron_right),
                            contentDescription = "Next Month",
                            modifier = Modifier.size(Dimension.SIZE_18),
                            tint = if (isNextMonthEnabled) colors.gray700 else colors.gray300,
                        )
                    }
                }
            }

            // Days of Week Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                DAY_OF_WEEK_LABELS.forEachIndexed { index, dayLabel ->
                    Text(
                        text = dayLabel,
                        style = Bsb.Font.text5,
                        color = if (index == 0) colors.red500 else colors.gray700,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Calendar Grid
            CalendarMonthGrid(
                yearMonth = currentYearMonth,
                selectedStart = selectedStart,
                selectedEnd = selectedEnd,
                maxDate = maxDate,
                onDateClick = { clickedDate ->
                    if (clickedDate.isAfter(maxDate)) return@CalendarMonthGrid
                    when {
                        selectedStart == null -> {
                            selectedStart = clickedDate
                            selectedEnd = null
                        }

                        selectedEnd == null -> {
                            if (clickedDate.isBefore(selectedStart)) {
                                selectedStart = clickedDate
                                selectedEnd = null
                            } else {
                                selectedEnd = clickedDate
                            }
                        }

                        else -> {
                            // Reset and set new start date
                            selectedStart = clickedDate
                            selectedEnd = null
                        }
                    }
                },
            )
        }
    }

    if (showMonthYearPickerDialog) {
        MonthYearPickerDialog(
            selectedYearMonth = currentYearMonth,
            onMonthYearSelected = { newYearMonth ->
                currentYearMonth = newYearMonth
                showMonthYearPickerDialog = false
            },
            onDismissRequest = {
                showMonthYearPickerDialog = false
            },
            maxDate = maxDate,
        )
    }
}

@Composable
private fun CalendarMonthGrid(
    yearMonth: YearMonth,
    selectedStart: LocalDate?,
    selectedEnd: LocalDate?,
    maxDate: LocalDate,
    onDateClick: (LocalDate) -> Unit,
) {
    val colors = Bsb.Color.baseColor
    val firstDayOfMonth = yearMonth.atDay(1)
    val daysInMonth = yearMonth.lengthOfMonth()

    // Sunday = 0, Monday = 1, ..., Saturday = 6
    val firstDayOfWeekIndex = when (firstDayOfMonth.dayOfWeek) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
        else -> 0
    }

    val prevMonth = yearMonth.minusMonths(1)
    val daysInPrevMonth = prevMonth.lengthOfMonth()

    val totalCells = 42 // 6 weeks * 7 days
    val dates = buildList {
        // Prev month days
        for (i in (firstDayOfWeekIndex - 1) downTo 0) {
            val day = daysInPrevMonth - i
            add(CalendarDay(date = prevMonth.atDay(day), isCurrentMonth = false))
        }
        // Current month days
        for (day in 1..daysInMonth) {
            add(CalendarDay(date = yearMonth.atDay(day), isCurrentMonth = true))
        }
        // Next month days
        val nextMonth = yearMonth.plusMonths(1)
        val remaining = totalCells - size
        for (day in 1..remaining) {
            add(CalendarDay(date = nextMonth.atDay(day), isCurrentMonth = false))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)) {
        dates.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                week.forEachIndexed { colIndex, day ->
                    val isSunday = colIndex == 0
                    val isStart = selectedStart != null && day.date == selectedStart
                    val isEnd = selectedEnd != null && day.date == selectedEnd
                    val isInRange = selectedStart != null && selectedEnd != null &&
                            day.date.isAfter(selectedStart) && day.date.isBefore(selectedEnd)
                    val isEnabled = !day.date.isAfter(maxDate)

                    DayCell(
                        day = day,
                        isSunday = isSunday,
                        isStart = isStart,
                        isEnd = isEnd,
                        isInRange = isInRange,
                        hasBothRangeSelected = selectedStart != null && selectedEnd != null && selectedStart != selectedEnd,
                        isEnabled = isEnabled,
                        onDateClick = { onDateClick(day.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private data class CalendarDay(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
)

@Composable
private fun DayCell(
    day: CalendarDay,
    isSunday: Boolean,
    isStart: Boolean,
    isEnd: Boolean,
    isInRange: Boolean,
    hasBothRangeSelected: Boolean,
    isEnabled: Boolean,
    onDateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .safeClickable(
                role = Role.Button,
                enabled = isEnabled,
                onClick = onDateClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Range strip background
        if (hasBothRangeSelected) {
            when {
                isStart -> {
                    // Right half highlight
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(Dimension.SIZE_36)
                            .align(Alignment.CenterEnd)
                            .background(colors.primary7),
                    )
                }
                isEnd -> {
                    // Left half highlight
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(Dimension.SIZE_36)
                            .align(Alignment.CenterStart)
                            .background(colors.primary7),
                    )
                }
                isInRange -> {
                    // Full highlight
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimension.SIZE_36)
                            .background(colors.primary7),
                    )
                }
            }
        }

        // Circle indicator for start or end
        if (isStart || isEnd) {
            Box(
                modifier = Modifier
                    .size(Dimension.SIZE_36)
                    .background(colors.primary2, CircleShape),
            )
        }

        // Text
        val textColor = when {
            isStart || isEnd -> Color.White
            isInRange -> colors.primary2
            !day.isCurrentMonth || !isEnabled -> colors.gray300
            isSunday -> colors.red500
            else -> colors.gray950
        }

        Text(
            text = day.date.dayOfMonth.toString(),
            style = Bsb.Font.text6,
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}

