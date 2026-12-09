package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.accountsummary.R
import com.bsb.newmobile.accountsummary.domain.model.TransactionCategoryFilter
import com.bsb.newmobile.accountsummary.domain.model.TransactionFilterState
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheetButtonOrientation
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFilterBottomSheet(
    currentFilter: TransactionFilterState,
    onApplyFilter: (TransactionFilterState) -> Unit,
    onOpenDatePicker: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    var tempFilter by remember(currentFilter) { mutableStateOf(currentFilter) }

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismissRequest,
        primaryButtonText = stringResource(R.string.action_see_results),
        onPrimaryClick = {
            onApplyFilter(tempFilter)
            onDismissRequest()
        },
        primaryButtonVariant = BsbButtonVariant.PRIMARY,
        secondaryButtonText = stringResource(R.string.action_reset),
        onSecondaryClick = {
            tempFilter = TransactionFilterState.DEFAULT
        },
        secondaryButtonVariant = BsbButtonVariant.SECONDARY,
        buttonOrientation = BsbBottomSheetButtonOrientation.HORIZONTAL,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        ) {
            // Section 1: Tanggal
            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                Text(
                    text = stringResource(R.string.label_date),
                    style = Bsb.Font.heading3,
                    color = colors.gray950,
                )

                val displayRange = tempFilter.formattedDisplayRange()
                val isDateSelected = displayRange != null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimension.SIZE_100))
                        .border(
                            Dimension.SIZE_1,
                            if (isDateSelected) colors.gray300 else colors.gray200,
                            RoundedCornerShape(Dimension.SIZE_100),
                        )
                        .background(Color.White)
                        .safeClickable(
                            role = Role.Button,
                            onClick = onOpenDatePicker,
                        )
                        .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                    ) {
                        Icon(
                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_calendar),
                            contentDescription = null,
                            modifier = Modifier.size(Dimension.SIZE_20),
                            tint = if (isDateSelected) colors.gray700 else colors.gray300,
                        )

                        Text(
                            text = displayRange ?: stringResource(R.string.hint_select_date_range),
                            style = if (isDateSelected) Bsb.Font.button1 else Bsb.Font.text4,
                            color = if (isDateSelected) colors.gray950 else colors.gray300,
                        )
                    }
                }
            }

            // Section 2: Pilihan Cepat
            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                Text(
                    text = stringResource(R.string.label_quick_selection),
                    style = Bsb.Font.heading3,
                    color = colors.gray950,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                ) {
                    listOf(1, 3, 7).forEach { days ->
                        FilterChip(
                            label = if (days == 1) {
                                stringResource(com.bsb.newmobile.coreui.R.string.label_today)
                            } else {
                                stringResource(com.bsb.newmobile.coreui.R.string.format_days, days)
                            },
                            isSelected = tempFilter.days == days,
                            onClick = {
                                val anchorDate = LocalDate.now()
                                val startDate = anchorDate.minusDays(days.toLong() - 1)
                                val formatter = DateTimeFormatter.ISO_LOCAL_DATE
                                tempFilter = if (tempFilter.days == days) {
                                    tempFilter.copy(
                                        startDate = null,
                                        endDate = null,
                                        days = null,
                                    )
                                } else {
                                    tempFilter.copy(
                                        startDate = startDate.format(formatter),
                                        endDate = anchorDate.format(formatter),
                                        days = days,
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }



            Spacer(modifier = Modifier.height(Dimension.SIZE_4))

            // Section 4: Kategori Transaksi
            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                Text(
                    text = stringResource(R.string.label_transaction_category),
                    style = Bsb.Font.heading3,
                    color = colors.gray950,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                    verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                ) {
                    TransactionCategoryFilter.entries.forEach { category ->
                        FilterChip(
                            label = category.label,
                            isSelected = tempFilter.categoryFilter == category,
                            onClick = {
                                tempFilter = tempFilter.copy(categoryFilter = category)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    val backgroundColor = if (isSelected) colors.primary2 else colors.gray50
    val textColor = if (isSelected) Color.White else colors.gray700

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Dimension.SIZE_100))
            .background(backgroundColor)
            .safeClickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = Dimension.SIZE_14, vertical = Dimension.SIZE_10),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = Bsb.Font.button1,
            color = textColor,
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun TransactionFilterBottomSheetPreview() {
    BsbTheme {
        TransactionFilterBottomSheet(
            currentFilter = TransactionFilterState.DEFAULT,
            onApplyFilter = {},
            onOpenDatePicker = {},
            onDismissRequest = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun TransactionFilterBottomSheetActivePreview() {
    BsbTheme {
        TransactionFilterBottomSheet(
            currentFilter = TransactionFilterState(
                startDate = "2025-08-01",
                endDate = "2025-08-15",
                categoryFilter = TransactionCategoryFilter.INCOME,
            ),
            onApplyFilter = {},
            onOpenDatePicker = {},
            onDismissRequest = {},
        )
    }
}

