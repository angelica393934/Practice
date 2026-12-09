package com.bsb.newmobile.coreui.atom.pin

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbPinDotsIndicator(
    pinLength: Int,
    currentLength: Int,
    modifier: Modifier = Modifier,
    dotSize: Dp = Dimension.SIZE_14,
    spacing: Dp = Dimension.SIZE_18,
    activeColor: Color = Bsb.Color.baseColor.primary2,
    inactiveColor: Color = Bsb.Color.baseColor.gray300,
    isError: Boolean = false,
    errorColor: Color = Bsb.Color.baseColor.red600
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pinLength) { index ->
            val isFilled = index < currentLength
            val targetColor = when {
                isError -> errorColor
                isFilled -> activeColor
                else -> inactiveColor
            }
            val animatedColor by animateColorAsState(
                targetValue = targetColor,
                animationSpec = tween(durationMillis = 150),
                label = "pin_dot_color_$index"
            )

            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(animatedColor)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbPinDotsIndicatorPreview() {
    BsbPinDotsIndicator(
        pinLength = 6,
        currentLength = 3
    )
}

