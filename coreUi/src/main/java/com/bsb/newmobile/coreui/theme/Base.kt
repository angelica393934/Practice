package com.bsb.newmobile.coreui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.bsb.newmobile.coreui.theme.tokens.BgColors
import com.bsb.newmobile.coreui.theme.tokens.BorderColors
import com.bsb.newmobile.coreui.theme.tokens.BsbPrimitive
import com.bsb.newmobile.coreui.theme.tokens.EtcColors
import com.bsb.newmobile.coreui.theme.tokens.GradientButtonColors
import com.bsb.newmobile.coreui.theme.tokens.IconsColors
import com.bsb.newmobile.coreui.theme.tokens.InteractionColors
import com.bsb.newmobile.coreui.theme.tokens.StateColors
import com.bsb.newmobile.coreui.theme.tokens.TextColors

/**
 * Semantic color tokens from Figma (Light mode). Usage: `Bsb.Color.Text.Neutral950`, `Bsb.Color.Border.Brand500`.
 * Prefer the semantic groups; fall back to [Primitive] only when no semantic token exists.
 */
@Suppress("PropertyName")
abstract class BaseBsbColors {
    abstract val BG: BgColors
    abstract val Text: TextColors
    abstract val Icons: IconsColors
    abstract val Border: BorderColors
    abstract val State: StateColors
    abstract val Interaction: InteractionColors
    abstract val GradientButton: GradientButtonColors
    abstract val Etc: EtcColors
    abstract val Overlay: OverlayColor
    abstract val Gradient: GradientColor
    val Primitive: BsbPrimitive get() = BsbPrimitive
}

val LocalBsbColors = staticCompositionLocalOf<BaseBsbColors> {
    BsbColorsLight()
}

@Suppress("PropertyName")
abstract class BaseBsbTypography {
    abstract val Heading1: BsbTextWeights
    abstract val Heading2: BsbTextWeights
    abstract val Heading3: BsbTextWeights
    abstract val Heading4: BsbTextWeights
    abstract val Heading5: BsbTextWeights
    abstract val Heading6: BsbTextWeights
    abstract val BodyXL: BsbTextWeights
    abstract val BodyL: BsbTextWeights
    abstract val BodyM: BsbTextWeights
    abstract val BodyS: BsbTextWeights
    abstract val BodyXS: BsbTextWeights
    abstract val BodyXXS: BsbTextWeights
    abstract val BodyXXXS: BsbTextWeights
}

abstract class BaseBsbIcon {
    abstract val sys: SysIcon
    abstract val bottomNav: BottomNav
}

val LocalBsbIcon = staticCompositionLocalOf<BaseBsbIcon>{
    BsbIcon()
}

abstract class BaseBsbIllustration {
    abstract val Onboarding1: Int
    abstract val Onboarding2: Int
    abstract val Onboarding3: Int
    abstract val Onboarding4: Int
    abstract val Welcome: Int
    abstract val EmptySaved: Int
    abstract val TransferSuccess: Int
    abstract val TransferFailed: Int
    abstract val Failed: Int
    abstract val TransferPending: Int
    abstract val BackgroundTopHalf: Int
    abstract val ConnectionError: Int
    abstract val ComingSoon: Int
    abstract val Update: Int
    abstract val ServerError: Int
    abstract val Maintenance: Int
    abstract val Alert: Int
    abstract val RecipientNotAllowed: Int
    abstract val Logout: Int
    abstract val ExitApp: Int
    abstract val BiometricNotSupported: Int
    abstract val FailedLoad: Int
    abstract val SearchNotFound: Int
    abstract val TransferError: Int
    abstract val Watermark: Int
    abstract val AccessDenied: Int
    abstract val OtpMailbox: Int
    abstract val ScheduledTransferHeader: Int
    abstract val ScheduledTransferEasyPlanning: Int
    abstract val ScheduledTransferFullControl: Int
    abstract val ScheduledTransferNotifications: Int
    abstract val CategoryFailedLoad: Int
    abstract val EmptyFolder: Int
    abstract val EmptySearch: Int
    abstract val DeleteConfirmation: Int

    abstract val Empty: EmptyState
}


val LocalBsbIllustration = staticCompositionLocalOf<BaseBsbIllustration> {
    BsbIllustration()
}

abstract class BaseBsbBackground {
    abstract val Onboarding: Int
    abstract val Welcome: Int
    abstract val ScheduledTransfer: Int
}

val LocalBsbBackground = staticCompositionLocalOf<BaseBsbBackground> {
    BsbBackground()
}

val LocalBsbTypography = staticCompositionLocalOf<BaseBsbTypography> {
    BsbTypography()
}
