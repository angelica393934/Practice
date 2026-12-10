package com.bsb.newmobile.transfer.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.core.utils.DAY_OF_WEEK_LABELS_INDONESIA
import com.bsb.newmobile.core.utils.MONTH_NAMES_INDONESIA
import com.bsb.newmobile.core.utils.MONTH_SHORT_NAMES_INDONESIA
import com.bsb.newmobile.core.utils.safeClickable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R

enum class DatePickerType {
    SINGLE_DATE,
    MONTHLY_DAY,
    START_MONTH,
    END_MONTH,
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleDatePickerBottomSheet(
    type: DatePickerType,
    initialValueText: String?,
    onValueSelected: (String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismissRequest,
        contentPadding = PaddingValues(
            start = Dimension.SIZE_24,
            end = Dimension.SIZE_24,
            bottom = Dimension.SIZE_32,
        ),
        modifier = modifier,
    ) {
        when (type) {
            DatePickerType.SINGLE_DATE -> {
                SingleDatePickerContent(
                    initialDateText = initialValueText,
                    onSelect = {
                        onValueSelected(it)
                        onDismissRequest()
                    },
                )
            }
            DatePickerType.MONTHLY_DAY -> {
                MonthlyDayPickerContent(
                    initialDayText = initialValueText,
                    onSelect = {
                        onValueSelected(it)
                        onDismissRequest()
                    },
                )
            }
            DatePickerType.START_MONTH -> {
                val today = remember { LocalDate.now() }
                MonthPickerContent(
                    title = stringResource(R.string.label_choose_starting_month),
                    initialYear = today.year,
                    initialMonthIndex = today.monthValue - 1,
                    isEndMonth = false,
                    onSelect = {
                        onValueSelected(it)
                        onDismissRequest()
                    },
                )
            }
            DatePickerType.END_MONTH -> {
                val today = remember { LocalDate.now() }
                val target = today.plusMonths(5)
                MonthPickerContent(
                    title = stringResource(R.string.label_choose_end_month),
                    initialYear = target.year,
                    initialMonthIndex = target.monthValue - 1,
                    isEndMonth = true,
                    onSelect = {
                        onValueSelected(it)
                        onDismissRequest()
                    },
                )
            }
        }
    }
}

@Composable
private fun SingleDatePickerContent(
    initialDateText: String?,
    onSelect: (String) -> Unit,
) {
    val today = remember { LocalDate.now() }
    val maxSelectableDate = remember(today) { today.plusYears(1).minusDays(1) }
    var currentYearMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDay by remember(initialDateText) {
        mutableStateOf(
            initialDateText?.filter { it.isDigit() }?.toIntOrNull()?.takeIf { it in 1..31 }
        )
    }

    val monthIndex = currentYearMonth.monthValue - 1
    val year = currentYearMonth.year
    val monthName = MONTH_NAMES_INDONESIA[monthIndex]
    val maxDateText = "${maxSelectableDate.dayOfMonth} ${MONTH_NAMES_INDONESIA[maxSelectableDate.monthValue - 1]} ${maxSelectableDate.year}"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
    ) {
        Text(
            text = stringResource(R.string.label_choose_transfer_date),
            style = Bsb.Font.BodyM.Bold,
            color = Bsb.Color.Text.Neutral950,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.chevronLeft),
                contentDescription = null,
                tint = Bsb.Color.Icons.Neutral400,
                modifier = Modifier
                    .size(Dimension.SIZE_24)
                    .safeClickable {
                        val prev = currentYearMonth.minusMonths(1)
                        if (!prev.isBefore(YearMonth.from(today))) {
                            currentYearMonth = prev
                        }
                    },
            )

            Text(
                text = "$monthName $year",
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
            )

            Icon(
                painter = painterResource(id = Bsb.Icon.sys.chevronRight),
                contentDescription = null,
                tint = Bsb.Color.Icons.Neutral400,
                modifier = Modifier
                    .size(Dimension.SIZE_24)
                    .safeClickable {
                        val next = currentYearMonth.plusMonths(1)
                        if (!next.isAfter(YearMonth.from(maxSelectableDate))) {
                            currentYearMonth = next
                        }
                    },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            DAY_OF_WEEK_LABELS_INDONESIA.forEach { label ->
                Text(
                    text = label,
                    style = Bsb.Font.BodyXS.Regular,
                    color = Bsb.Color.Text.Neutral600,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val daysInMonth = currentYearMonth.lengthOfMonth()
        val firstDayOfWeek = currentYearMonth.atDay(1).dayOfWeek
        val startOffset = firstDayOfWeek.value % 7

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        ) {
            items(startOffset) {
                Spacer(modifier = Modifier.aspectRatio(1f))
            }

            items(daysInMonth) { index ->
                val day = index + 1
                val date = currentYearMonth.atDay(day)
                val isToday = (date == today)
                val isPastOrToday = !date.isAfter(today)
                val isSelected = selectedDay == day

                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .then(
                            when {
                                isSelected -> Modifier.background(Bsb.Color.Primitive.LegacyPrimary3)
                                isToday -> Modifier.border(
                                    Dimension.SIZE_1,
                                    Bsb.Color.Primitive.LegacyPrimary3,
                                    CircleShape
                                )

                                else -> Modifier
                            }
                        )
                        .safeClickable(enabled = !isPastOrToday) {
                            selectedDay = day
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$day",
                        style = if (isSelected || isToday) Bsb.Font.BodyS.Bold else Bsb.Font.BodyS.Regular,
                        color = when {
                            isSelected -> Bsb.Color.Text.NeutralFff
                            isPastOrToday -> Bsb.Color.Text.Neutral300
                            else -> Bsb.Color.Text.Neutral950
                        },
                        textDecoration = if (isPastOrToday) TextDecoration.LineThrough else TextDecoration.None,
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.message_selectable_date_range, maxDateText),
            style = Bsb.Font.BodyXS.Regular,
            color = Bsb.Color.Text.Neutral600,
        )

        val isEnabled = selectedDay != null

        val dayNameRes = selectedDay?.let { day ->
            val selectedDate = currentYearMonth.atDay(day)
            when (selectedDate.dayOfWeek) {
                DayOfWeek.MONDAY -> R.string.day_monday
                DayOfWeek.TUESDAY -> R.string.day_tuesday
                DayOfWeek.WEDNESDAY -> R.string.day_wednesday
                DayOfWeek.THURSDAY -> R.string.day_thursday
                DayOfWeek.FRIDAY -> R.string.day_friday
                DayOfWeek.SATURDAY -> R.string.day_saturday
                DayOfWeek.SUNDAY -> R.string.day_sunday
            }
        }
        val dayName = dayNameRes?.let { stringResource(it) }.orEmpty()

        BsbButton(
            text = stringResource(R.string.label_choose_date),
            enabled = isEnabled,
            onClick = {
                val day = selectedDay ?: return@BsbButton
                onSelect("$dayName, $day $monthName $year")
            },
            variant = BsbButtonVariant.PRIMARY,
            containerBrush = if (isEnabled) Bsb.Color.GradientButton.Primary else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_50),
        )
    }
}

@Composable
private fun MonthlyDayPickerContent(
    initialDayText: String?,
    onSelect: (String) -> Unit,
) {
    val currentYearMonth = remember { YearMonth.now() }
    val daysInMonth = currentYearMonth.lengthOfMonth()

    var selectedDay by remember(initialDayText) {
        mutableStateOf(
            initialDayText?.filter { it.isDigit() }?.toIntOrNull()?.takeIf { it in 1..31 }
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)) {
            Text(
                text = stringResource(R.string.label_choose_transfer_date),
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950,
            )

            Text(
                text = stringResource(R.string.desc_scheduled_transfer),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral600,
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        ) {
            items(daysInMonth) { index ->
                val day = index + 1
                val isSelected = selectedDay == day

                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(if (isSelected) Bsb.Color.Primitive.LegacyPrimary3 else Color.Transparent)
                        .safeClickable { selectedDay = day },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$day",
                        style = if (isSelected) Bsb.Font.BodyS.Bold else Bsb.Font.BodyS.Regular,
                        color = if (isSelected) Bsb.Color.Text.NeutralFff else Bsb.Color.Text.Neutral950,
                    )
                }
            }
        }

        val day = selectedDay
        if (day != null && day >= 29) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimension.SIZE_12),
                color = Bsb.Color.State.Info50,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimension.SIZE_12),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                ) {
                    Icon(
                        painter = painterResource(id = Bsb.Icon.sys.info),
                        contentDescription = null,
                        tint = Bsb.Color.Icons.Brand500,
                        modifier = Modifier.size(Dimension.SIZE_18),
                    )

                    Text(
                        text = stringResource(R.string.message_day_fallback_warning, day),
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral800,
                    )
                }
            }
        }

        val formattedMonthlyDayText = selectedDay?.let { day ->
            stringResource(R.string.format_scheduled_day_of_month, day)
        }
        val isEnabled = formattedMonthlyDayText != null

        BsbButton(
            text = stringResource(R.string.label_choose_date),
            enabled = isEnabled,
            onClick = {
                formattedMonthlyDayText?.let { onSelect(it) }
            },
            variant = BsbButtonVariant.PRIMARY,
            containerBrush = if (isEnabled) Bsb.Color.GradientButton.Primary else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_50),
        )
    }
}

@Composable
private fun MonthPickerContent(
    title: String,
    initialYear: Int,
    initialMonthIndex: Int,
    isEndMonth: Boolean,
    onSelect: (String) -> Unit,
) {
    var year by remember { mutableIntStateOf(initialYear) }
    var selectedMonthIndex by remember { mutableStateOf<Int?>(initialMonthIndex) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
    ) {
        Text(
            text = title,
            style = Bsb.Font.BodyM.Bold,
            color = Bsb.Color.Text.Neutral950,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.chevronLeft),
                contentDescription = null,
                tint = Bsb.Color.Icons.Neutral400,
                modifier = Modifier
                    .size(Dimension.SIZE_24)
                    .safeClickable { year-- },
            )

            Text(
                text = "$year",
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
            )

            Icon(
                painter = painterResource(id = Bsb.Icon.sys.chevronRight),
                contentDescription = null,
                tint = Bsb.Color.Icons.Neutral400,
                modifier = Modifier
                    .size(Dimension.SIZE_24)
                    .safeClickable { year++ },
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
        ) {
            items(12) { index ->
                val shortName = MONTH_SHORT_NAMES_INDONESIA[index]
                val today = remember { LocalDate.now() }
                val currentYear = today.year
                val currentMonthIndex = today.monthValue - 1
                val isPast = !isEndMonth && (year < currentYear || (year == currentYear && index < currentMonthIndex))
                val isSelected = selectedMonthIndex == index

                val backgroundColor = when {
                    isSelected -> Bsb.Color.Primitive.LegacyPrimary3
                    isPast -> Bsb.Color.BG.Light100
                    else -> Bsb.Color.State.Info50
                }

                val textColor = when {
                    isSelected -> Bsb.Color.Text.NeutralFff
                    isPast -> Bsb.Color.Text.Neutral300
                    else -> Bsb.Color.Primitive.LegacyPrimary3
                }

                Box(
                    modifier = Modifier
                        .height(Dimension.SIZE_48)
                        .clip(RoundedCornerShape(Dimension.SIZE_12))
                        .background(backgroundColor)
                        .then(
                            if (isPast) {
                                Modifier.border(
                                    1.dp,
                                    Bsb.Color.Border.Light100,
                                    RoundedCornerShape(Dimension.SIZE_12)
                                )
                            } else Modifier
                        )
                        .safeClickable(enabled = !isPast) {
                            selectedMonthIndex = index
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = shortName,
                        style = if (isSelected) Bsb.Font.BodyS.Bold else Bsb.Font.BodyS.Medium,
                        color = textColor,
                        textDecoration = if (isPast) TextDecoration.LineThrough else TextDecoration.None,
                    )
                }
            }
        }

        if (isEndMonth) {
            Text(
                text = stringResource(R.string.message_max_period_12_months),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral600,
            )
        }

        val isEnabled = selectedMonthIndex != null

        BsbButton(
            text = stringResource(R.string.label_choose_month),
            enabled = isEnabled,
            onClick = {
                val monthIdx = selectedMonthIndex ?: return@BsbButton
                onSelect("${MONTH_NAMES_INDONESIA[monthIdx]} $year")
            },
            variant = BsbButtonVariant.PRIMARY,
            containerBrush = if (isEnabled) Bsb.Color.GradientButton.Primary else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_50),
        )
    }
}

@Preview(name = "Date Picker - Single Date Unselected (Foto 2)", showBackground = true, widthDp = 393)
@Composable
private fun SingleDatePickerUnselectedPreview() {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
    ) {
        Box(modifier = Modifier.padding(Dimension.SIZE_24)) {
            SingleDatePickerContent(
                initialDateText = null,
                onSelect = {},
            )
        }
    }
}

@Preview(name = "Date Picker - Single Date Selected (Foto 3)", showBackground = true, widthDp = 393)
@Composable
private fun SingleDatePickerSelectedPreview() {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
    ) {
        Box(modifier = Modifier.padding(Dimension.SIZE_24)) {
            SingleDatePickerContent(
                initialDateText = "Jumat, 25 Desember 2026",
                onSelect = {},
            )
        }
    }
}

@Preview(name = "Date Picker - Monthly Day Selected (Foto 4)", showBackground = true, widthDp = 393)
@Composable
private fun MonthlyDayPickerPreview() {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
    ) {
        Box(modifier = Modifier.padding(Dimension.SIZE_24)) {
            MonthlyDayPickerContent(
                initialDayText = "Tanggal 31 setiap bulan",
                onSelect = {},
            )
        }
    }
}

@Preview(name = "Date Picker - Start Month (Foto 5)", showBackground = true, widthDp = 393)
@Composable
private fun StartMonthPickerPreview() {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
    ) {
        Box(modifier = Modifier.padding(Dimension.SIZE_24)) {
            MonthPickerContent(
                title = "Pilih Bulan Mulai",
                initialYear = 2026,
                initialMonthIndex = 11,
                isEndMonth = false,
                onSelect = {},
            )
        }
    }
}

@Preview(name = "Date Picker - End Month (Foto 6)", showBackground = true, widthDp = 393)
@Composable
private fun EndMonthPickerPreview() {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
    ) {
        Box(modifier = Modifier.padding(Dimension.SIZE_24)) {
            MonthPickerContent(
                title = "Pilih Bulan Akhir",
                initialYear = 2027,
                initialMonthIndex = 4,
                isEndMonth = true,
                onSelect = {},
            )
        }
    }
}
