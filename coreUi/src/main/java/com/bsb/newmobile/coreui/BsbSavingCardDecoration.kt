package com.bsb.newmobile.coreui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.bsb.newmobile.coreui.theme.primitives.Dimension

private const val DECORATION_ALPHA = 0.3f

/**
 * BSB logo watermark for saving cards. Fixed size and centred (shifted right) like the design,
 * so it stays in place whatever the card's width or height; the card's shape clips the overflow.
 */
@Composable
internal fun BoxScope.BsbSavingCardDecoration(
    @DrawableRes decorationRes: Int = R.drawable.bg_saving_card_logo,
) {
    Box(
        modifier = Modifier.matchParentSize(),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = decorationRes),
            contentDescription = null,
            modifier = Modifier
                .offset(x = Dimension.SIZE_20)
                .requiredSize(width = Dimension.SIZE_89, height = Dimension.SIZE_156),
            alpha = DECORATION_ALPHA,
        )
    }
}
