package com.bsb.newmobile.coreui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.bsb.newmobile.coreui.theme.tokens.BsbRadius

@Composable
fun BsbTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val bsbColors = if (darkTheme) BsbColorsDark() else BsbColorsLight()
    val bsbTypography = BsbTypography()
    val bsbIllustration = BsbIllustration()

    CompositionLocalProvider(
        LocalBsbColors provides bsbColors,
        LocalBsbTypography provides bsbTypography,
        LocalBsbIllustration provides bsbIllustration,
    ) {
        MaterialTheme {
            CompositionLocalProvider(
                content = content
            )
        }
    }
}

object Bsb {
    val Color: BaseBsbColors
        @Composable
        get() = LocalBsbColors.current

    val Font: BaseBsbTypography
        @Composable
        get() = LocalBsbTypography.current

    val Icon: BaseBsbIcon
        @Composable
        get() = LocalBsbIcon.current

    val Illustration: BaseBsbIllustration
        @Composable
        get() = LocalBsbIllustration.current

    val Background: BaseBsbBackground
        @Composable
        get() = LocalBsbBackground.current

    /** Corner radius tokens from Figma, e.g. `RoundedCornerShape(Bsb.Radius.Medium)`. */
    val Radius: BsbRadius
        get() = BsbRadius
}