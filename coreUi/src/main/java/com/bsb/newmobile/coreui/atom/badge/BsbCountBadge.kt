package com.bsb.newmobile.coreui.atom.badge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

/** Returns null when there is nothing to show. */
fun formatBadgeCount(count: Int, maxCount: Int = 9): String? = when {
    count <= 0 -> null
    count > maxCount -> "$maxCount+"
    else -> count.toString()
}

@Composable
fun BsbCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    maxCount: Int = 9,
    borderColor: Color? = null,
) {
    val label = formatBadgeCount(count, maxCount) ?: return
    val shape = RoundedCornerShape(Dimension.SIZE_100)

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = Dimension.SIZE_20, minHeight = Dimension.SIZE_20)
            .background(Bsb.Color.Primitive.Secondary500, shape)
            .then(if (borderColor != null) Modifier.border(Dimension.SIZE_1, borderColor, shape) else Modifier)
            .padding(horizontal = Dimension.SIZE_6),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = Bsb.Font.BodyXXS.Bold,
            color = Bsb.Color.Text.NeutralFff,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbCountBadgePreview() {
    Row(
        modifier = Modifier.padding(Dimension.SIZE_16),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        listOf(1, 4, 9, 12).forEach { BsbCountBadge(count = it) }
    }
}
