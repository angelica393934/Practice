package com.bsb.newmobile.transfer.presentation.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.core.utils.MONTH_NAMES_INDONESIA
import com.bsb.newmobile.core.utils.MONTH_SHORT_NAMES_INDONESIA
import com.bsb.newmobile.core.utils.parseYearMonthIndonesian
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.transfer.R
import java.time.DayOfWeek
import java.time.temporal.ChronoUnit
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleTransferBottomSheet(
    initialScheduledDate: ScheduledDate?,
    onScheduledDateSelected: (ScheduledDate) -> Unit,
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
        contentPadding = PaddingValues(0.dp),
        modifier = modifier,
    ) {
        ScheduleTransferBottomSheetContent(
            initialScheduledDate = initialScheduledDate,
            onScheduledDateSelected = onScheduledDateSelected,
        )
    }
}

@Composable
fun ScheduleTransferBottomSheetContent(
    initialScheduledDate: ScheduledDate?,
    onScheduledDateSelected: (ScheduledDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var frequency by remember {
        mutableStateOf(initialScheduledDate?.frequency ?: ScheduledFrequency.ONCE)
    }

    var selectedOnceDateText by remember {
        mutableStateOf(
            if (initialScheduledDate?.frequency == ScheduledFrequency.ONCE) {
                initialScheduledDate.dateText
            } else null
        )
    }

    var selectedMonthlyDayText by remember {
        mutableStateOf(
            if (initialScheduledDate?.frequency == ScheduledFrequency.MONTHLY) {
                initialScheduledDate.dateText
            } else null
        )
    }

    var selectedStartMonthText by remember {
        mutableStateOf(initialScheduledDate?.startMonthText)
    }

    var selectedEndMonthText by remember {
        mutableStateOf(initialScheduledDate?.endMonthText)
    }

    var activePickerType by remember { mutableStateOf<DatePickerType?>(null) }

    val isOnceValid = frequency == ScheduledFrequency.ONCE && !selectedOnceDateText.isNullOrBlank()

    val startYearMonth = selectedStartMonthText.parseYearMonthIndonesian()
    val endYearMonth = selectedEndMonthText.parseYearMonthIndonesian()

    val hasMonthlyEndBeforeStartError = frequency == ScheduledFrequency.MONTHLY &&
            startYearMonth != null &&
            endYearMonth != null &&
            endYearMonth.isBefore(startYearMonth)

    val isMonthlyValid = frequency == ScheduledFrequency.MONTHLY &&
            !selectedMonthlyDayText.isNullOrBlank() &&
            !selectedStartMonthText.isNullOrBlank() &&
            !selectedEndMonthText.isNullOrBlank() &&
            !hasMonthlyEndBeforeStartError

    val isFormValid = if (frequency == ScheduledFrequency.ONCE) isOnceValid else isMonthlyValid

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(
                start = Dimension.SIZE_24,
                end = Dimension.SIZE_24,
                bottom = Dimension.SIZE_32,
            ),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
    ) {
        Text(
            text = stringResource(R.string.label_set_transfer_schedule),
            style = Bsb.Font.BodyM.Bold,
            color = Bsb.Color.Text.Neutral950,
        )

        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
            Text(
                text = stringResource(R.string.label_frequent),
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_48),
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
            ) {
                FrequencyTab(
                    title = stringResource(R.string.label_once),
                    isSelected = frequency == ScheduledFrequency.ONCE,
                    onClick = { frequency = ScheduledFrequency.ONCE },
                    modifier = Modifier.weight(1f),
                )

                FrequencyTab(
                    title = stringResource(R.string.label_every_month),
                    isSelected = frequency == ScheduledFrequency.MONTHLY,
                    onClick = { frequency = ScheduledFrequency.MONTHLY },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (frequency == ScheduledFrequency.ONCE) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_6)) {
                Text(
                    text = stringResource(R.string.label_transfer_date),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                ScheduleDropdownField(
                    placeholder = stringResource(R.string.label_choose_date),
                    valueText = selectedOnceDateText,
                    onClick = {
                        activePickerType = DatePickerType.SINGLE_DATE
                    },
                )

                if (selectedOnceDateText.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.label_choose_date_from_tomorrow),
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral600,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.desc_selected_once_date),
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral600,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_6)) {
                Text(
                    text = stringResource(R.string.label_transfer_date),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                ScheduleDropdownField(
                    placeholder = stringResource(R.string.label_choose_date),
                    valueText = selectedMonthlyDayText,
                    onClick = {
                        activePickerType = DatePickerType.MONTHLY_DAY
                    },
                )

                val monthlyDay = selectedMonthlyDayText?.filter { it.isDigit() }?.toIntOrNull()
                if (monthlyDay != null && monthlyDay >= 29) {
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
                                text = stringResource(R.string.message_day_fallback_warning, monthlyDay),
                                style = Bsb.Font.BodyXS.Regular,
                                color = Bsb.Color.Text.Neutral800,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_6)) {
                Text(
                    text = stringResource(R.string.label_start_month),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                ScheduleDropdownField(
                    placeholder = stringResource(R.string.label_choose_month),
                    valueText = selectedStartMonthText,
                    onClick = {
                        activePickerType = DatePickerType.START_MONTH
                    },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_6)) {
                Text(
                    text = stringResource(R.string.label_end_month),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                ScheduleDropdownField(
                    placeholder = stringResource(R.string.label_choose_month),
                    valueText = selectedEndMonthText,
                    isError = hasMonthlyEndBeforeStartError,
                    onClick = {
                        activePickerType = DatePickerType.END_MONTH
                    },
                )

                if (hasMonthlyEndBeforeStartError) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_6),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_info_outline_red),
                            contentDescription = null,
                            tint = Bsb.Color.Icons.Danger500,
                            modifier = Modifier.size(Dimension.SIZE_16),
                        )

                        Text(
                            text = stringResource(R.string.error_end_month_before_start_month),
                            style = Bsb.Font.BodyXS.Regular,
                            color = Bsb.Color.Text.Danger500,
                        )
                    }
                }
            }

            if (isMonthlyValid && startYearMonth != null && endYearMonth != null) {
                val count = (ChronoUnit.MONTHS.between(startYearMonth, endYearMonth) + 1).toInt()
                val dayNum = selectedMonthlyDayText?.filter { it.isDigit() }?.toIntOrNull() ?: 1
                val startDate = try {
                    startYearMonth.atDay(minOf(dayNum, startYearMonth.lengthOfMonth()))
                } catch (e: Exception) {
                    startYearMonth.atDay(1)
                }
                val dayNameRes = when (startDate.dayOfWeek) {
                    DayOfWeek.MONDAY -> R.string.day_monday
                    DayOfWeek.TUESDAY -> R.string.day_tuesday
                    DayOfWeek.WEDNESDAY -> R.string.day_wednesday
                    DayOfWeek.THURSDAY -> R.string.day_thursday
                    DayOfWeek.FRIDAY -> R.string.day_friday
                    DayOfWeek.SATURDAY -> R.string.day_saturday
                    DayOfWeek.SUNDAY -> R.string.day_sunday
                }
                val dayName = stringResource(dayNameRes)
                val monthName = MONTH_NAMES_INDONESIA[startDate.monthValue - 1]
                val formattedStart = "$dayName, ${startDate.dayOfMonth} $monthName ${startDate.year}"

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
                            text = stringResource(R.string.format_monthly_schedule_summary, count, formattedStart),
                            style = Bsb.Font.BodyXS.Regular,
                            color = Bsb.Color.Text.Neutral800,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_6),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clock),
                        contentDescription = null,
                        tint = Bsb.Color.Icons.Neutral400,
                        modifier = Modifier.size(Dimension.SIZE_16),
                    )

                    Text(
                        text = stringResource(R.string.desc_processed_time_monthly_schedule),
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral600,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_8))

        BsbButton(
            text = stringResource(R.string.action_save_schedule),
            enabled = isFormValid,
            onClick = {
                if (isFormValid) {
                    val scheduledDate = if (frequency == ScheduledFrequency.ONCE) {
                        ScheduledDate(
                            frequency = ScheduledFrequency.ONCE,
                            dateText = selectedOnceDateText.orEmpty(),
                            rangeText = selectedOnceDateText.orEmpty(),
                        )
                    } else {
                        val dayNum = selectedMonthlyDayText?.filter { it.isDigit() }?.toIntOrNull() ?: 1
                        val count = if (startYearMonth != null && endYearMonth != null) {
                            ChronoUnit.MONTHS.between(startYearMonth, endYearMonth) + 1
                        } else 1
                        val startShort = startYearMonth?.let { MONTH_SHORT_NAMES_INDONESIA[it.monthValue - 1] + " " + it.year }.orEmpty()
                        val endShort = endYearMonth?.let { MONTH_SHORT_NAMES_INDONESIA[it.monthValue - 1] + " " + it.year }.orEmpty()
                        val rangeText = if (startShort.isNotBlank() && endShort.isNotBlank()) {
                            "$startShort–$endShort ($count kali)"
                        } else selectedMonthlyDayText.orEmpty()

                        ScheduledDate(
                            frequency = ScheduledFrequency.MONTHLY,
                            dayOfMonth = dayNum,
                            dateText = selectedMonthlyDayText.orEmpty(),
                            startMonthText = selectedStartMonthText,
                            endMonthText = selectedEndMonthText,
                            rangeText = rangeText,
                        )
                    }
                    onScheduledDateSelected(scheduledDate)
                }
            },
            variant = BsbButtonVariant.PRIMARY,
            containerBrush = if (isFormValid) Bsb.Color.GradientButton.Primary else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_50),
        )
    }

    activePickerType?.let { pickerType ->
        val initialVal = when (pickerType) {
            DatePickerType.SINGLE_DATE -> selectedOnceDateText
            DatePickerType.MONTHLY_DAY -> selectedMonthlyDayText
            DatePickerType.START_MONTH -> selectedStartMonthText
            DatePickerType.END_MONTH -> selectedEndMonthText
        }

        ScheduleDatePickerBottomSheet(
            type = pickerType,
            initialValueText = initialVal,
            onValueSelected = { selectedVal ->
                when (pickerType) {
                    DatePickerType.SINGLE_DATE -> selectedOnceDateText = selectedVal
                    DatePickerType.MONTHLY_DAY -> selectedMonthlyDayText = selectedVal
                    DatePickerType.START_MONTH -> selectedStartMonthText = selectedVal
                    DatePickerType.END_MONTH -> selectedEndMonthText = selectedVal
                }
                activePickerType = null
            },
            onDismissRequest = { activePickerType = null },
        )
    }
}

@Composable
private fun FrequencyTab(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (isSelected) Bsb.Color.State.Info50 else Color.Transparent
    val textColor = if (isSelected) Bsb.Color.Primitive.LegacyPrimary3 else Bsb.Color.Text.Neutral600

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(Dimension.SIZE_12))
            .background(backgroundColor)
            .safeClickable(onClick = onClick)
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_10),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = if (isSelected) Bsb.Font.BodyS.Bold else Bsb.Font.BodyS.Medium,
            color = textColor,
        )
    }
}

@Composable
private fun ScheduleDropdownField(
    placeholder: String,
    valueText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    val borderColor = if (isError) Bsb.Color.Border.Danger500 else Bsb.Color.Border.Light100

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(onClick = onClick),
        shape = RoundedCornerShape(Dimension.SIZE_12),
        color = Color.White,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_14),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.date),
                contentDescription = null,
                tint = Bsb.Color.Icons.Neutral400,
                modifier = Modifier.size(Dimension.SIZE_20),
            )

            Spacer(modifier = Modifier.size(Dimension.SIZE_10))

            Text(
                text = valueText ?: placeholder,
                style = if (valueText != null) Bsb.Font.BodyS.Medium else Bsb.Font.BodyS.Regular,
                color = if (valueText != null) Bsb.Color.Text.Neutral950 else Bsb.Color.Text.Neutral400,
                modifier = Modifier.weight(1f),
            )

            Icon(
                painter = painterResource(id = Bsb.Icon.sys.arrowDropdown),
                contentDescription = null,
                tint = Bsb.Color.Icons.Neutral600,
                modifier = Modifier.size(Dimension.SIZE_16),
            )
        }
    }
}

@Preview(name = "Schedule Transfer BottomSheet - Sekali", showBackground = true, widthDp = 393)
@Composable
private fun ScheduleTransferBottomSheetOncePreview() {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
    ) {
        ScheduleTransferBottomSheetContent(
            initialScheduledDate = ScheduledDate(
                frequency = ScheduledFrequency.ONCE,
                dateText = "Jumat, 25 Desember 2026",
            ),
            onScheduledDateSelected = {},
        )
    }
}

@Preview(name = "Schedule Transfer BottomSheet - Setiap Bulan", showBackground = true, widthDp = 393)
@Composable
private fun ScheduleTransferBottomSheetMonthlyPreview() {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
    ) {
        ScheduleTransferBottomSheetContent(
            initialScheduledDate = ScheduledDate(
                frequency = ScheduledFrequency.MONTHLY,
                dayOfMonth = 25,
                dateText = "Tanggal 25 setiap bulan",
                startMonthText = "Desember 2026",
                endMonthText = "Mei 2027",
                rangeText = "Des 2026–Mei 2027 (6 kali)",
            ),
            onScheduledDateSelected = {},
        )
    }
}
