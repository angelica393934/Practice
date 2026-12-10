package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import com.bsb.newmobile.accountsummary.R
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.interaction.trackUserInteraction
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MonthYearPickerDialog(
    selectedYearMonth: YearMonth,
    onMonthYearSelected: (YearMonth) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxDate: LocalDate = LocalDate.now(),
    minYear: Int = 2000,
) {
    var displayedYear by remember(selectedYearMonth) {
        mutableIntStateOf(selectedYearMonth.year)
    }

    val maxYearMonth = YearMonth.from(maxDate)
    val maxYear = maxYearMonth.year
    val isNextYearEnabled = displayedYear < maxYear
    val isPrevYearEnabled = displayedYear > minYear

    val monthNames = stringArrayResource(id = R.array.array_picker_months)

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .trackUserInteraction(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            colors = CardDefaults.cardColors(
                containerColor = Bsb.Color.BG.LightFff,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Year Navigation Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(Dimension.SIZE_36)
                            .clip(CircleShape)
                            .border(
                                width = Dimension.SIZE_1,
                                color = if (isPrevYearEnabled) Bsb.Color.Border.Light200 else Bsb.Color.Border.Light100,
                                shape = CircleShape,
                            )
                            .safeClickable(
                                role = Role.Button,
                                enabled = isPrevYearEnabled,
                                onClick = { displayedYear -= 1 },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_chevron_left),
                            contentDescription = stringResource(R.string.action_previous_year),
                            modifier = Modifier.size(Dimension.SIZE_18),
                            tint = if (isPrevYearEnabled) Bsb.Color.Primitive.Neutral700 else Bsb.Color.Primitive.Neutral300,
                        )
                    }

                    Text(
                        text = displayedYear.toString(),
                        style = Bsb.Font.BodyXL.Bold,
                        color = Bsb.Color.Text.Neutral950,
                        textAlign = TextAlign.Center,
                    )

                    Box(
                        modifier = Modifier
                            .size(Dimension.SIZE_36)
                            .clip(CircleShape)
                            .border(
                                width = Dimension.SIZE_1,
                                color = if (isNextYearEnabled) Bsb.Color.Border.Light200 else Bsb.Color.Border.Light100,
                                shape = CircleShape,
                            )
                            .safeClickable(
                                role = Role.Button,
                                enabled = isNextYearEnabled,
                                onClick = { displayedYear += 1 },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_chevron_right),
                            contentDescription = stringResource(R.string.action_next_year),
                            modifier = Modifier.size(Dimension.SIZE_18),
                            tint = if (isNextYearEnabled) Bsb.Color.Primitive.Neutral700 else Bsb.Color.Primitive.Neutral300,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_28))

                // Month Grid (4 rows x 3 columns)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
                ) {
                    for (rowIndex in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                        ) {
                            for (colIndex in 0 until 3) {
                                val monthValue = (rowIndex * 3) + colIndex + 1
                                val candidateYearMonth = YearMonth.of(displayedYear, monthValue)
                                val isSelected = candidateYearMonth == selectedYearMonth
                                val isEnabled = !candidateYearMonth.isAfter(maxYearMonth)
                                val monthName = monthNames.getOrElse(monthValue - 1) { "" }

                                MonthCell(
                                    monthName = monthName,
                                    isSelected = isSelected,
                                    isEnabled = isEnabled,
                                    onMonthClick = {
                                        onMonthYearSelected(candidateYearMonth)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthCell(
    monthName: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Box(
        modifier = modifier
            .height(Dimension.SIZE_36)
            .clip(RoundedCornerShape(Dimension.SIZE_8))
            .background(
                color = if (isSelected) Bsb.Color.BG.Brand100 else Color.Transparent,
                shape = RoundedCornerShape(Dimension.SIZE_8),
            )
            .safeClickable(
                role = Role.Button,
                enabled = isEnabled,
                onClick = onMonthClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = monthName,
            style = if (isSelected) Bsb.Font.BodyS.Bold else Bsb.Font.BodyS.Medium,
            color = when {
                isSelected -> Bsb.Color.Text.Brand500
                !isEnabled -> Bsb.Color.Text.Neutral300
                else -> Bsb.Color.Primitive.Neutral700
            },
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MonthYearPickerDialogPreview() {
    MonthYearPickerDialog(
        selectedYearMonth = YearMonth.of(2026, 10),
        onMonthYearSelected = {},
        onDismissRequest = {},
        maxDate = LocalDate.of(2026, 10, 28),
    )
}
