package com.bsb.newmobile.coreui.theme

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.bsb.newmobile.coreui.R

@Immutable
data class BsbBackground(
    @DrawableRes override val Onboarding: Int = R.drawable.bg_onboarding,
    @DrawableRes override val Welcome: Int = R.drawable.bg_welcome_screen,
    @DrawableRes override val ScheduledTransfer: Int = R.drawable.bg_scheduled_transfer,
) : BaseBsbBackground()
