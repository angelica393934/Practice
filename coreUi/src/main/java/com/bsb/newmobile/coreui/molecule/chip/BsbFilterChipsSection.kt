package com.bsb.newmobile.coreui.molecule.chip

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

/**
 * Row of active filter chips: Reset | date range | selected filter.
 * Renders nothing when both [dateRangeLabel] and [selectedFilterLabel] are null.
 */
@Composable
fun BsbFilterChipsSection(
    dateRangeLabel: String?,
    selectedFilterLabel: String?,
    onResetClick: () -> Unit,
    onDateChipClick: () -> Unit,
    onFilterChipClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_8),
) {
    if (dateRangeLabel == null && selectedFilterLabel == null) return


    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Reset Chip
        FilterChipContainer(
            backgroundColor = Bsb.Color.BG.Brand100,
            onClick = onResetClick,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_refresh),
                contentDescription = stringResource(R.string.chip_reset),
                modifier = Modifier.size(Dimension.SIZE_16),
                tint = Bsb.Color.Icons.Brand500,
            )
            Text(
                text = stringResource(R.string.chip_reset),
                style = Bsb.Font.BodyXS.Bold,
                color = Bsb.Color.Text.Brand500,
            )
        }

        // Vertical divider
        Box(
            modifier = Modifier
                .width(Dimension.SIZE_1)
                .height(Dimension.SIZE_24)
                .background(Bsb.Color.BG.Light200),
        )

        // Selected Date Chip
        if (dateRangeLabel != null) {
            FilterChipContainer(
                backgroundColor = Bsb.Color.BG.Brand500,
                onClick = onDateChipClick,
            ) {
                Text(
                    text = dateRangeLabel,
                    style = Bsb.Font.BodyXS.Bold,
                    color = Color.White,
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_calendar),
                    contentDescription = null,
                    modifier = Modifier.size(Dimension.SIZE_16),
                    tint = Color.White,
                )
            }
        }

        // Selected Category / Status Chip
        if (selectedFilterLabel != null) {
            FilterChipContainer(
                backgroundColor = Bsb.Color.BG.Brand500,
                onClick = onFilterChipClick,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(Dimension.SIZE_16),
                    tint = Color.White,
                )
                Text(
                    text = selectedFilterLabel,
                    style = Bsb.Font.BodyXS.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun FilterChipContainer(
    backgroundColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(Dimension.SIZE_100))
            .background(backgroundColor)
            .safeClickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_8),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_6),
        ) {
            content()
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun BsbFilterChipsSectionPreview() {
    BsbTheme {
        BsbFilterChipsSection(
            dateRangeLabel = "1/8/2025 – 6/8/2025",
            selectedFilterLabel = "Berhasil",
            onResetClick = {},
            onDateChipClick = {},
            onFilterChipClick = {},
        )
    }
}
