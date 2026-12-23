package com.bsb.newmobile.coreui.utils

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.theme.primitives.Dimension

fun Modifier.doubleBorder(
    border: BorderStroke?,
    cornerRadius: Dp,
): Modifier {
    if (border == null || border.width <= Dimension.SIZE_0) return this

    return drawBehind {
        val width = border.width.toPx()
        drawRoundRect(
            brush = border.brush,
            topLeft = Offset(-width / 2, -width / 2),
            size = Size(size.width + width, size.height + width),
            cornerRadius = CornerRadius(cornerRadius.toPx() + width / 2),
            style = Stroke(width = width),
        )
    }
}
