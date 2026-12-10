package com.bsb.newmobile.coreui.theme.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush

@Immutable
@Suppress("PropertyName")
data class BgColors(
    val LiquidIOS: Color = Color(0xFFF7F7F7), // BG/Liquid iOS
    val LiquidIOSSelection: Color = Color(0xFFEDEDED), // BG/Liquid iOS Selection
    val Light50: Color = BsbPrimitive.Neutral50, // BG/Light/50 -> Neutral/50
    val Light100: Color = BsbPrimitive.Neutral100, // BG/Light/100 -> Neutral/100
    val Light200: Color = BsbPrimitive.Neutral200, // BG/Light/200 -> Neutral/200
    val Light300: Color = BsbPrimitive.Neutral300, // BG/Light/300 -> Neutral/300
    val LightFff: Color = BsbPrimitive.BaseFff, // BG/Light/FFF -> Base FFF
    val Dark500: Color = BsbPrimitive.Neutral500, // BG/Dark/500 -> Neutral/500
    val Dark600: Color = BsbPrimitive.Neutral600, // BG/Dark/600 -> Neutral/600
    val Dark800: Color = BsbPrimitive.Neutral800, // BG/Dark/800 -> Neutral/800
    val Dark900: Color = BsbPrimitive.Neutral900, // BG/Dark/900 -> Neutral/900
    val Brand50: Color = BsbPrimitive.Brand50, // BG/Brand/50 -> Brand/50
    val Brand100: Color = BsbPrimitive.Brand100, // BG/Brand/100 -> Brand/100
    val Brand500: Color = BsbPrimitive.Brand500, // BG/Brand/500 -> Brand/500
    val Brand700: Color = BsbPrimitive.Brand700, // BG/Brand/700 -> Brand/700
)

@Immutable
@Suppress("PropertyName")
data class StateColors(
    val Info50: Color = BsbPrimitive.Blue50, // State/Info/50 -> Blue/50
    val Info100: Color = BsbPrimitive.Blue100, // State/Info/100 -> Blue/100
    val Info500: Color = BsbPrimitive.Blue500, // State/Info/500 -> Blue/500
    val Info800: Color = BsbPrimitive.Blue800, // State/Info/800 -> Blue/800
    val Success50: Color = BsbPrimitive.Green50, // State/Success/50 -> Green/50
    val Success100: Color = BsbPrimitive.Green100, // State/Success/100 -> Green/100
    val Success500: Color = BsbPrimitive.Green700, // State/Success/500 -> Green/700
    val Success800: Color = BsbPrimitive.Green800, // State/Success/800 -> Green/800
    val Warning50: Color = BsbPrimitive.Orange50, // State/Warning/50 -> Orange/50
    val Warning100: Color = BsbPrimitive.Orange100, // State/Warning/100 -> Orange/100
    val Warning400: Color = BsbPrimitive.Orange400, // State/Warning/400 -> Orange/400
    val Warning500: Color = BsbPrimitive.Orange500, // State/Warning/500 -> Orange/500
    val Warning700: Color = BsbPrimitive.Orange700, // State/Warning/700 -> Orange/700
    val Danger50: Color = BsbPrimitive.Red50, // State/Danger/50 -> Red/50
    val Danger100: Color = BsbPrimitive.Red100, // State/Danger/100 -> Red/100
    val Danger500: Color = BsbPrimitive.Red500, // State/Danger/500 -> Red/500
    val Danger800: Color = BsbPrimitive.Red800, // State/Danger/800 -> Red/800
    val Disable50: Color = BsbPrimitive.Neutral50, // State/Disable/50 -> Neutral/50
    val Disable200: Color = BsbPrimitive.Neutral200, // State/Disable/200 -> Neutral/200
    val Disable300: Color = BsbPrimitive.Neutral300, // State/Disable/300 -> Neutral/300
)

@Immutable
@Suppress("PropertyName")
data class TextColors(
    val LiquidIOS: Color = Color(0xFF1A1A1A), // Text/Liquid iOS
    val LiquidIOSActive: Color = Color(0xFF0088FF), // Text/Liquid iOS Active
    val Neutral300: Color = BsbPrimitive.Neutral300, // Text/Neutral/300 -> Neutral/300
    val Neutral400: Color = BsbPrimitive.Neutral400, // Text/Neutral/400 -> Neutral/400
    val Neutral600: Color = BsbPrimitive.Neutral600, // Text/Neutral/600 -> Neutral/600
    val Neutral800: Color = BsbPrimitive.Neutral800, // Text/Neutral/800 -> Neutral/800
    val Neutral900: Color = BsbPrimitive.Neutral900, // Text/Neutral/900 -> Neutral/900
    val Neutral950: Color = BsbPrimitive.Neutral950, // Text/Neutral/950 -> Neutral/950
    val NeutralFff: Color = BsbPrimitive.BaseFff, // Text/Neutral/FFF -> Base FFF
    val Brand50: Color = BsbPrimitive.Brand50, // Text/Brand/50 -> Brand/50
    val Brand100: Color = BsbPrimitive.Brand100, // Text/Brand/100 -> Brand/100
    val Brand500: Color = BsbPrimitive.Brand500, // Text/Brand/500 -> Brand/500
    val Brand700: Color = BsbPrimitive.Brand700, // Text/Brand/700 -> Brand/700
    val Info500: Color = BsbPrimitive.Blue500, // Text/Info/500 -> Blue/500
    val Success600: Color = BsbPrimitive.Green600, // Text/Success/600 -> Green/600
    val Warning500: Color = BsbPrimitive.Orange500, // Text/Warning/500 -> Orange/500
    val Danger500: Color = BsbPrimitive.Red500, // Text/Danger/500 -> Red/500
    val Disable50: Color = BsbPrimitive.Neutral50, // Text/Disable/50 -> Neutral/50
    val Disable300: Color = Color(0xFFB5B5B5), // Text/Disable/300
    val Others200: Color = BsbPrimitive.Neutral200, // Text/Others/200 -> Neutral/200
    val Others400: Color = BsbPrimitive.Neutral400, // Text/Others/400 -> Neutral/400
    val Others500: Color = BsbPrimitive.Neutral500, // Text/Others/500 -> Neutral/500
)

@Immutable
@Suppress("PropertyName")
data class IconsColors(
    val Neutral400: Color = BsbPrimitive.Neutral400, // Icons/Neutral/400 -> Neutral/400
    val Neutral600: Color = BsbPrimitive.Neutral600, // Icons/Neutral/600 -> Neutral/600
    val Neutral800: Color = BsbPrimitive.Neutral800, // Icons/Neutral/800 -> Neutral/800
    val NeutralFff: Color = BsbPrimitive.BaseFff, // Icons/Neutral/FFF -> Base FFF
    val Brand50: Color = BsbPrimitive.Brand50, // Icons/Brand/50 -> Brand/50
    val Brand100: Color = BsbPrimitive.Brand100, // Icons/Brand/100 -> Brand/100
    val Brand500: Color = BsbPrimitive.Brand500, // Icons/Brand/500 -> Brand/500
    val Brand700: Color = BsbPrimitive.Brand700, // Icons/Brand/700 -> Brand/700
    val Info50: Color = BsbPrimitive.Blue50, // Icons/Info/50 -> Blue/50
    val Info500: Color = BsbPrimitive.Blue500, // Icons/Info/500 -> Blue/500
    val Success50: Color = BsbPrimitive.Green50, // Icons/Success/50 -> Green/50
    val Success600: Color = BsbPrimitive.Green600, // Icons/Success/600 -> Green/600
    val Warning50: Color = BsbPrimitive.Orange50, // Icons/Warning/50 -> Orange/50
    val Warning500: Color = BsbPrimitive.Orange500, // Icons/Warning/500 -> Orange/500
    val Danger50: Color = BsbPrimitive.Red50, // Icons/Danger/50 -> Red/50
    val Danger500: Color = BsbPrimitive.Red500, // Icons/Danger/500 -> Red/500
    val Disable50: Color = BsbPrimitive.Neutral50, // Icons/Disable/50 -> Neutral/50
    val Disable300: Color = Color(0xFFB5B5B5), // Icons/Disable/300
)

@Immutable
@Suppress("PropertyName")
data class BorderColors(
    val Brand100: Color = BsbPrimitive.Brand100, // Border/Brand/100 -> Brand/100
    val Brand500: Color = BsbPrimitive.Brand500, // Border/Brand/500 -> Brand/500
    val Brand700: Color = BsbPrimitive.Brand700, // Border/Brand/700 -> Brand/700
    val Secondary100: Color = BsbPrimitive.Secondary100, // Border/Secondary/100 -> Secondary/100
    val Secondary500: Color = BsbPrimitive.Secondary500, // Border/Secondary/500 -> Secondary/500
    val Secondary700: Color = BsbPrimitive.Secondary700, // Border/Secondary/700 -> Secondary/700
    val Light100: Color = BsbPrimitive.Neutral100, // Border/Light/100 -> Neutral/100
    val Light200: Color = BsbPrimitive.Neutral200, // Border/Light/200 -> Neutral/200
    val Light300: Color = BsbPrimitive.Neutral300, // Border/Light/300 -> Neutral/300
    val Light400: Color = BsbPrimitive.Neutral400, // Border/Light/400 -> Neutral/400
    val LightFff: Color = BsbPrimitive.BaseFff, // Border/Light/FFF -> Base FFF
    val Dark600: Color = BsbPrimitive.Neutral600, // Border/Dark/600 -> Neutral/600
    val Dark700: Color = BsbPrimitive.Neutral700, // Border/Dark/700 -> Neutral/700
    val Dark800: Color = BsbPrimitive.Neutral800, // Border/Dark/800 -> Neutral/800
    val Dark900: Color = BsbPrimitive.Neutral900, // Border/Dark/900 -> Neutral/900
    val Dark000: Color = BsbPrimitive.Base000, // Border/Dark/000 -> Base 000
    val Info50: Color = BsbPrimitive.Blue50, // Border/Info/50 -> Blue/50
    val Info100: Color = BsbPrimitive.Blue100, // Border/Info/100 -> Blue/100
    val Info500: Color = BsbPrimitive.Blue500, // Border/Info/500 -> Blue/500
    val Info800: Color = BsbPrimitive.Blue800, // Border/Info/800 -> Blue/800
    val Success50: Color = BsbPrimitive.Green50, // Border/Success/50 -> Green/50
    val Success100: Color = BsbPrimitive.Green100, // Border/Success/100 -> Green/100
    val Success500: Color = BsbPrimitive.Green500, // Border/Success/500 -> Green/500
    val Success800: Color = BsbPrimitive.Green800, // Border/Success/800 -> Green/800
    val Warning50: Color = BsbPrimitive.Orange50, // Border/Warning/50 -> Orange/50
    val Warning100: Color = BsbPrimitive.Orange100, // Border/Warning/100 -> Orange/100
    val Warning500: Color = BsbPrimitive.Orange500, // Border/Warning/500 -> Orange/500
    val Warning700: Color = BsbPrimitive.Orange700, // Border/Warning/700 -> Orange/700
    val Danger50: Color = BsbPrimitive.Red50, // Border/Danger/50 -> Red/50
    val Danger100: Color = BsbPrimitive.Red100, // Border/Danger/100 -> Red/100
    val Danger500: Color = BsbPrimitive.Red500, // Border/Danger/500 -> Red/500
    val Danger800: Color = BsbPrimitive.Red800, // Border/Danger/800 -> Red/800
)

@Immutable
@Suppress("PropertyName")
data class EtcColors(
    val LiquidIOSShadow: Color = Color(0x1F000000), // Etc/Liquid iOS Shadow
    val AlternativeLightAlt1: Color = BsbPrimitive.Neutral200, // Etc/Alternative ?/Light Alt 1 -> Neutral/200
    val AssetsIconIcons: Color = Color(0xFFC5BEAC), // Etc/Assets Icon/Icons
)

@Immutable
@Suppress("PropertyName")
data class InteractionColors(
    val HoverWarningSolid: Color = BsbPrimitive.Orange600, // Interaction/Hover/Warning/Solid -> Orange/600
    val HoverWarningOutline: Color = BsbPrimitive.Orange50, // Interaction/Hover/Warning/Outline -> Orange/50
    val HoverWarningLight: Color = BsbPrimitive.Orange100, // Interaction/Hover/Warning/Light -> Orange/100
    val HoverWarningGhost: Color = BsbPrimitive.Orange50, // Interaction/Hover/Warning/Ghost -> Orange/50
    val HoverSuccessSolid: Color = BsbPrimitive.Green600, // Interaction/Hover/Success/Solid -> Green/600
    val HoverSuccessOutline: Color = BsbPrimitive.Green50, // Interaction/Hover/Success/Outline -> Green/50
    val HoverSuccessLight: Color = BsbPrimitive.Green100, // Interaction/Hover/Success/Light -> Green/100
    val HoverSuccessGhost: Color = BsbPrimitive.Green50, // Interaction/Hover/Success/Ghost -> Green/50
    val HoverInfoSolid: Color = BsbPrimitive.Blue600, // Interaction/Hover/Info/Solid -> Blue/600
    val HoverInfoOutline: Color = BsbPrimitive.Blue50, // Interaction/Hover/Info/Outline -> Blue/50
    val HoverInfoLight: Color = BsbPrimitive.Blue100, // Interaction/Hover/Info/Light -> Blue/100
    val HoverInfoGhost: Color = BsbPrimitive.Blue50, // Interaction/Hover/Info/Ghost -> Blue/50
    val FocusWarningRing: Color = BsbPrimitive.Orange600, // Interaction/Focus/Warning/Ring -> Orange/600
    val FocusWarningGlow: Color = BsbPrimitive.Orange100, // Interaction/Focus/Warning/Glow -> Orange/100
    val FocusSuccessRing: Color = BsbPrimitive.Green600, // Interaction/Focus/Success/Ring -> Green/600
    val FocusSuccessGlow: Color = BsbPrimitive.Green100, // Interaction/Focus/Success/Glow -> Green/100
    val FocusInfoRing: Color = BsbPrimitive.Blue600, // Interaction/Focus/Info/Ring -> Blue/600
    val FocusInfoGlow: Color = BsbPrimitive.Blue100, // Interaction/Focus/Info/Glow -> Blue/100
)

@Immutable
@Suppress("PropertyName")
data class GradientButtonColors(
    val Primary300: Color = BsbPrimitive.Brand400, // Gradient Button/Gr-btn-primary-300 -> Brand/400
    val Primary500: Color = BsbPrimitive.Brand500, // Gradient Button/Gr-btn-primary-500 -> Brand/500
    val Secondary300: Color = BsbPrimitive.Secondary400, // Gradient Button/Gr-btn-secondary-300 -> Secondary/400
    val Secondary500: Color = BsbPrimitive.Secondary500, // Gradient Button/Gr-btn-secondary-500 -> Secondary/500
) {
    val Primary: Brush = object : ShaderBrush() {
        override fun createShader(size: Size): Shader {
            val center = Offset(size.width / 2f, size.height / 2f)
            val extent = (center.x + center.y) / 2f
            val offset = Offset(extent, extent)

            return LinearGradientShader(
                from = center - offset,
                to = center + offset,
                colors = listOf(Primary300, Primary500)
            )
        }
    }
}
