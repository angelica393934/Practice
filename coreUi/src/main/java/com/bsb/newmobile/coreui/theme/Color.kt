package com.bsb.newmobile.coreui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.bsb.newmobile.coreui.theme.tokens.BgColors
import com.bsb.newmobile.coreui.theme.tokens.BorderColors
import com.bsb.newmobile.coreui.theme.tokens.EtcColors
import com.bsb.newmobile.coreui.theme.tokens.GradientButtonColors
import com.bsb.newmobile.coreui.theme.tokens.IconsColors
import com.bsb.newmobile.coreui.theme.tokens.InteractionColors
import com.bsb.newmobile.coreui.theme.tokens.StateColors
import com.bsb.newmobile.coreui.theme.tokens.TextColors

@Immutable
data class BsbColorsLight(
    override val BG: BgColors = BgColors(),
    override val Text: TextColors = TextColors(),
    override val Icons: IconsColors = IconsColors(),
    override val Border: BorderColors = BorderColors(),
    override val State: StateColors = StateColors(),
    override val Interaction: InteractionColors = InteractionColors(),
    override val GradientButton: GradientButtonColors = GradientButtonColors(),
    override val Etc: EtcColors = EtcColors(),
    override val Overlay: OverlayColor = OverlayColor(),
    override val Gradient: GradientColor = GradientColor(),
) : BaseBsbColors()

// TODO(tokens): Figma only exports the Light mode so far. Override groups here once a Dark mode is published.
@Immutable
data class BsbColorsDark(
    override val BG: BgColors = BgColors(),
    override val Text: TextColors = TextColors(),
    override val Icons: IconsColors = IconsColors(),
    override val Border: BorderColors = BorderColors(),
    override val State: StateColors = StateColors(),
    override val Interaction: InteractionColors = InteractionColors(),
    override val GradientButton: GradientButtonColors = GradientButtonColors(),
    override val Etc: EtcColors = EtcColors(),
    override val Overlay: OverlayColor = OverlayColor(),
    override val Gradient: GradientColor = GradientColor(),
) : BaseBsbColors()

@Immutable
@Suppress("PropertyName")
data class OverlayColor(
    val Primary1Alpha70: Color = Color(0xFF181C21).copy(alpha = 0.7f),
)

@Immutable
@Suppress("PropertyName")
data class GradientColor(
    val Regular: Brush = Brush.horizontalGradient(
        colors = listOf(Color(0xFF0386CD), Color(0xFFFFFFFF))
    ),
)
