package com.bsb.newmobile.coreui.theme

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.bsb.newmobile.coreui.R

@Immutable
data class BsbIllustration(
    @DrawableRes override val Onboarding1: Int = R.drawable.ic_illustration_onboarding_1,
    @DrawableRes override val Onboarding2: Int = R.drawable.ic_illustration_onboarding_2,
    @DrawableRes override val Onboarding3: Int = R.drawable.ic_illustration_onboarding_3,
    @DrawableRes override val Onboarding4: Int = R.drawable.ic_illustration_onboarding_4,
    @DrawableRes override val Welcome: Int = R.drawable.ic_illustration_welcome_screen,
    @DrawableRes override val EmptySaved: Int = R.drawable.ic_illustration_empty_saved_account,
    @DrawableRes override val TransferSuccess: Int = R.drawable.ic_ack_success,
    @DrawableRes override val TransferFailed: Int = R.drawable.ic_ack_failed,
    @DrawableRes override val Failed: Int = R.drawable.ic_illustration_fail,
    @DrawableRes override val TransferPending: Int = R.drawable.ic_ack_pending,
    @DrawableRes override val BackgroundTopHalf: Int = R.drawable.bg_top_half,
    @DrawableRes override val ConnectionError: Int = R.drawable.ic_illustration_connection_error,
    @DrawableRes override val ComingSoon: Int = R.drawable.ic_illustration_coming_soon,
    @DrawableRes override val Update: Int = R.drawable.ic_illustration_update_version,
    @DrawableRes override val ServerError: Int = R.drawable.ic_illustration_server_error,
    @DrawableRes override val Maintenance: Int = R.drawable.ic_illustration_maintenance,
    @DrawableRes override val Alert: Int = R.drawable.ic_illustration_alert,
    @DrawableRes override val RecipientNotAllowed: Int = R.drawable.ic_illustration_recipient_not_allowed,
    @DrawableRes override val Logout: Int = R.drawable.ic_illustration_logout,
    @DrawableRes override val ExitApp: Int = R.drawable.ic_illustration_exit_app,
    @DrawableRes override val BiometricNotSupported: Int = R.drawable.ic_illustration_biometric_not_supported,
    @DrawableRes override val FailedLoad: Int = R.drawable.ic_illustration_failed_load_data,
    @DrawableRes override val SearchNotFound: Int = R.drawable.ic_illustration_search_not_found,
    @DrawableRes override val TransferError: Int = R.drawable.ic_illustration_account_not_found,
    @DrawableRes override val Watermark: Int = R.drawable.img_watermark,
    @DrawableRes override val AccessDenied: Int = R.drawable.ic_illustration_access_denied,
    @DrawableRes override val OtpMailbox: Int = R.drawable.ic_illustration_otp_mailbox,
    @DrawableRes override val ScheduledTransferHeader: Int = R.drawable.img_scheduled_transfer,
    @DrawableRes override val ScheduledTransferEasyPlanning: Int = R.drawable.img_calendar_scheduled,
    @DrawableRes override val ScheduledTransferFullControl: Int = R.drawable.img_control_in_your_hand,
    @DrawableRes override val ScheduledTransferNotifications: Int = R.drawable.img_notif_schedule,
    @DrawableRes override val CategoryFailedLoad: Int = R.drawable.ic_illustration_category_failed_load,
    @DrawableRes override val EmptyFolder: Int = R.drawable.ic_illustration_empty_folder,
    @DrawableRes override val EmptySearch: Int = R.drawable.ic_illustration_empty_search,
    @DrawableRes override val DeleteConfirmation: Int = R.drawable.ic_illustration_delete_confirmation,

    override val Empty: EmptyState = EmptyState,
) : BaseBsbIllustration()

object EmptyState {
    val filter: Int = R.drawable.ic_no_data
    val data: Int = R.drawable.ic_no_data
}