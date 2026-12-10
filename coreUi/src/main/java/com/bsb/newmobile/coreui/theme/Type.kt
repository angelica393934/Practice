package com.bsb.newmobile.coreui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.toFontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.bsb.newmobile.coreui.theme.primitives.Fonts
import com.bsb.newmobile.coreui.theme.tokens.BsbTextSize

/**
 * One text size from the Figma type scale in every weight the design system defines.
 * Usage: `Bsb.Font.BodyS.Medium`, `Bsb.Font.Heading1.Bold`.
 */
@Immutable
@Suppress("PropertyName")
data class BsbTextWeights(
    val Bold: TextStyle,
    val SemiBold: TextStyle,
    val Medium: TextStyle,
    val Regular: TextStyle,
)

private fun style(font: Font, size: TextUnit, lineHeight: TextUnit) = TextStyle(
    fontFamily = font.toFontFamily(),
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = 0.sp,
)

private fun weights(size: TextUnit, lineHeight: TextUnit) = BsbTextWeights(
    Bold = style(Fonts.plusJakartaSansBold, size, lineHeight),
    SemiBold = style(Fonts.plusJakartaSansSemiBold, size, lineHeight),
    Medium = style(Fonts.plusJakartaSansMedium, size, lineHeight),
    Regular = style(Fonts.plusJakartaSansRegular, size, lineHeight),
)

// Figma exports only size + weight. Line heights: body sizes keep the values the app already used
// (~1.4-1.5x); headings use ~1.25x. Update here if design publishes line-height tokens.
@Immutable
@Suppress("PropertyName", "MagicNumber")
data class BsbTypography(
    override val Heading1: BsbTextWeights = weights(BsbTextSize.Heading1, 76.sp),
    override val Heading2: BsbTextWeights = weights(BsbTextSize.Heading2, 60.sp),
    override val Heading3: BsbTextWeights = weights(BsbTextSize.Heading3, 50.sp),
    override val Heading4: BsbTextWeights = weights(BsbTextSize.Heading4, 40.sp),
    override val Heading5: BsbTextWeights = weights(BsbTextSize.Heading5, 36.sp),
    override val Heading6: BsbTextWeights = weights(BsbTextSize.Heading6, 34.sp),
    override val BodyXL: BsbTextWeights = weights(BsbTextSize.BodyXL, 30.sp),
    override val BodyL: BsbTextWeights = weights(BsbTextSize.BodyL, 28.sp),
    override val BodyM: BsbTextWeights = weights(BsbTextSize.BodyM, 24.sp),
    override val BodyS: BsbTextWeights = weights(BsbTextSize.BodyS, 20.sp),
    override val BodyXS: BsbTextWeights = weights(BsbTextSize.BodyXS, 16.sp),
    override val BodyXXS: BsbTextWeights = weights(BsbTextSize.BodyXXS, 14.sp),
    override val BodyXXXS: BsbTextWeights = weights(BsbTextSize.BodyXXXS, 12.sp),
) : BaseBsbTypography()
