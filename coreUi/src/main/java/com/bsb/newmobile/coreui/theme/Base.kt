package com.bsb.newmobile.coreui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle

abstract class BaseBsbColors {
    abstract val baseColor: BsbColor
    abstract val overlay: OverlayColor
    abstract val gradient: GradientColor
}

val LocalBsbColors = staticCompositionLocalOf<BaseBsbColors> {
    BsbColorsLight()
    BsbColorsDark()
}

abstract class BaseBsbTypography {
    abstract val displayHero: TextStyle
    abstract val heading1: TextStyle
    abstract val heading2: TextStyle
    abstract val heading3: TextStyle
    abstract val text1: TextStyle
    abstract val text2: TextStyle
    abstract val text3: TextStyle
    abstract val text4: TextStyle
    abstract val text5: TextStyle
    abstract val text6: TextStyle
    abstract val text7: TextStyle
    abstract val text8: TextStyle
    abstract val caption1: TextStyle
    abstract val caption2: TextStyle
    abstract val caption3: TextStyle
    abstract val button1: TextStyle
    abstract val button2: TextStyle
    abstract val button3: TextStyle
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

    abstract val Empty: EmptyState
}


val LocalBsbIllustration = staticCompositionLocalOf<BaseBsbIllustration> {
    BsbIllustration()
}

abstract class BaseBsbBackground {
    abstract val Onboarding: Int
    abstract val Welcome:Int
}

val LocalBsbBackground = staticCompositionLocalOf<BaseBsbBackground> {
    BsbBackground()
}

val LocalBsbTypography = staticCompositionLocalOf<BaseBsbTypography> {
    BsbTypography()
}
