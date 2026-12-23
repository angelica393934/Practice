package com.bsb.newmobile.coreui.molecule.chip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun <T> BsbCategoryChipRow(
    items: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    badgeCount: (T) -> Int,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        ) {
            items(items) { item ->
                BsbChip(
                    text = label(item),
                    selected = item == selected,
                    onClick = { onSelect(item) },
                    badgeCount = badgeCount(item),
                )
            }
        }

        HorizontalDivider(thickness = Dimension.SIZE_1, color = Bsb.Color.Border.Light100)
    }
}
