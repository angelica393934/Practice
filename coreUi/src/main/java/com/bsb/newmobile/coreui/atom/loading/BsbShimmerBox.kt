package com.bsb.newmobile.coreui.atom.loading

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

private const val SHIMMER_DURATION_MILLIS = 1200

/**
 * Skeleton placeholder with a highlight sweeping from left to right.
 * The caller sets the size through [modifier].
 *
 * @param modifier Modifier that defines the placeholder size.
 * @param shape Shape the shimmer is clipped to.
 * @param baseColor Resting color of the placeholder.
 * @param highlightColor Color of the sweeping highlight.
 */
@Composable
fun BsbShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Dimension.SIZE_4),
    baseColor: Color = Bsb.Color.baseColor.gray100,
    highlightColor: Color = Bsb.Color.baseColor.gray50,
) {
    val transition = rememberInfiniteTransition(label = "bsbShimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(SHIMMER_DURATION_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bsbShimmerProgress",
    )

    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                // Reads progress during draw so the animation only invalidates this layer
                val bandWidth = size.width
                val startX = -bandWidth + progress * (size.width + bandWidth)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(baseColor, highlightColor, baseColor),
                        start = Offset(startX, 0f),
                        end = Offset(startX + bandWidth, 0f),
                    )
                )
            }
    )
}

@Preview(showBackground = true)
@Composable
private fun BsbShimmerBoxPreview() {
    BsbTheme {
        BsbShimmerBox(
            modifier = Modifier
                .padding(Dimension.SIZE_16)
                .width(Dimension.SIZE_140)
                .height(Dimension.SIZE_24)
        )
    }
}
