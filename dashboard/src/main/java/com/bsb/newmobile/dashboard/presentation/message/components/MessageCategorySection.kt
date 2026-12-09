package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.bsb.newmobile.coreui.molecule.chip.BsbChip
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.presentation.message.MessageCategory

@Composable
fun MessageCategorySection(
    selectedCategory: MessageCategory,
    onCategorySelected: (MessageCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MessageCategory.entries.forEach { category ->
                BsbChip(
                    text = stringResource(category.labelRes),
                    selected = category == selectedCategory,
                    onClick = { onCategorySelected(category) },
                )
            }
        }

        HorizontalDivider(
            thickness = Dimension.SIZE_1,
            color = colors.gray100,
        )
    }
}