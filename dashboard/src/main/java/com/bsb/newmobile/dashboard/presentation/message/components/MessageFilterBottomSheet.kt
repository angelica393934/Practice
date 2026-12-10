package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.FilterChip
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheetButtonOrientation
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.presentation.message.MessageFilterState
import com.bsb.newmobile.dashboard.presentation.message.MessageQuickDateOption
import com.bsb.newmobile.dashboard.presentation.message.MessageStatusFilter
import com.bsb.newmobile.accountsummary.R as AccountSummaryR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageFilterBottomSheet(
    tempFilter: MessageFilterState,
    onFilterChange: (MessageFilterState) -> Unit,
    onApplyFilter: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismissRequest,
        primaryButtonText = stringResource(AccountSummaryR.string.action_see_results),
        onPrimaryClick = onApplyFilter,
        primaryButtonVariant = BsbButtonVariant.PRIMARY,
        secondaryButtonText = stringResource(AccountSummaryR.string.action_reset),
        onSecondaryClick = { onFilterChange(MessageFilterState.DEFAULT) },
        secondaryButtonVariant = BsbButtonVariant.SECONDARY,
        buttonOrientation = BsbBottomSheetButtonOrientation.HORIZONTAL,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                Text(
                    text = stringResource(AccountSummaryR.string.label_date),
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                val displayRange = tempFilter.formattedDisplayRange()
                val isDateSelected = displayRange != null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimension.SIZE_100))
                        .border(
                            Dimension.SIZE_1,
                            if (isDateSelected) Bsb.Color.Border.Light300 else Bsb.Color.Border.Light200,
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
                            painter = painterResource(id = Bsb.Icon.sys.date),
                            contentDescription = null,
                            modifier = Modifier.size(Dimension.SIZE_20),
                            tint = if (isDateSelected) Bsb.Color.Primitive.Neutral700 else Bsb.Color.Primitive.Neutral300,
                        )

                        Text(
                            text = displayRange ?: stringResource(AccountSummaryR.string.hint_select_date_range),
                            style = if (isDateSelected) Bsb.Font.BodyXS.Bold else Bsb.Font.BodyS.Regular,
                            color = if (isDateSelected) Bsb.Color.Text.Neutral950 else Bsb.Color.Text.Neutral300,
                        )
                    }
                }
            }

            HorizontalDivider(thickness = Dimension.SIZE_1, color = Bsb.Color.Border.Light100)

            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                Text(
                    text = stringResource(AccountSummaryR.string.label_quick_selection),
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                ) {
                    MessageQuickDateOption.entries.forEach { option ->
                        FilterChip(
                            label = stringResource(option.labelRes),
                            isSelected = tempFilter.quickDateOption == option,
                            onClick = { onFilterChange(tempFilter.withQuickDateOption(option)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            HorizontalDivider(thickness = Dimension.SIZE_1, color = Bsb.Color.Border.Light100)

            Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                Text(
                    text = stringResource(AccountSummaryR.string.label_transaction_category),
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                    verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                ) {
                    MessageStatusFilter.entries.forEach { statusFilter ->
                        FilterChip(
                            label = stringResource(statusFilter.labelRes),
                            isSelected = tempFilter.statusFilter == statusFilter,
                            onClick = { onFilterChange(tempFilter.copy(statusFilter = statusFilter)) },
                        )
                    }
                }
            }

            HorizontalDivider(thickness = Dimension.SIZE_1, color = Bsb.Color.Border.Light100)
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun MessageFilterBottomSheetPreview() {
    BsbTheme {
        MessageFilterBottomSheet(
            tempFilter = MessageFilterState.DEFAULT,
            onFilterChange = {},
            onApplyFilter = {},
            onOpenDatePicker = {},
            onDismissRequest = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun MessageFilterBottomSheetActivePreview() {
    BsbTheme {
        MessageFilterBottomSheet(
            tempFilter = MessageFilterState(
                startDate = "2025-08-01",
                endDate = "2025-08-06",
                statusFilter = MessageStatusFilter.SUCCESS,
            ),
            onFilterChange = {},
            onApplyFilter = {},
            onOpenDatePicker = {},
            onDismissRequest = {},
        )
    }
}
