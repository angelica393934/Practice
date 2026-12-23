package com.bsb.newmobile.coreui.theme

import androidx.compose.runtime.Immutable
import com.bsb.newmobile.coreui.R

@Immutable
data class BsbIcon(
    override val sys: SysIcon = SysIcon,
    override val bottomNav: BottomNav = BottomNav,
) : BaseBsbIcon()

object SysIcon {
    val bsbLogo: Int = R.drawable.ic_bsb_logo
    val bsbLogoLong: Int = R.drawable.ic_bsb_logo_long
    val biometric: Int = R.drawable.ic_biometric
    val checkCircle: Int = R.drawable.ic_check_circle
    val checkCircleSnackbar: Int = R.drawable.ic_check_circle_snackbar
    val otpMessage: Int = R.drawable.ic_otp_message
    val errorFilled: Int = R.drawable.ic_error_filled
    val doubleCheck: Int = R.drawable.ic_double_check
    val point: Int = R.drawable.ic_point
    val deleteList: Int = R.drawable.ic_delete_list
    val moveBalance: Int = R.drawable.ic_move_balance
    val copy: Int = R.drawable.ic_copy
    val visibilityOn: Int = R.drawable.ic_visibility
    val visibilityOff: Int = R.drawable.ic_visibility_off
    val arrowRight: Int = R.drawable.ic_arrow_forward
    val arrowDropdown: Int = R.drawable.ic_arrow_drop_down
    val ellipseBlue: Int = R.drawable.ic_ellips_blue
    val clear: Int = R.drawable.ic_clear_text
    val closeBlack: Int = R.drawable.ic_close_black
    val document: Int = R.drawable.ic_document
    val date: Int = R.drawable.ic_date_range
    val saveBlue: Int = R.drawable.ic_save_blue
    val refreshWhite: Int = R.drawable.ic_refresh_white
    val copySmall: Int = R.drawable.ic_copy_small
    val logoutHome: Int = R.drawable.ic_logout_home
    val profileBottomColor: Int = R.drawable.ic_profile_card_bottom_color
    val editNew: Int = R.drawable.ic_edit_new
    val aboutNew: Int = R.drawable.ic_about_new
    val atmLocationNew: Int = R.drawable.ic_atm_location_new
    val biometricNew: Int = R.drawable.ic_biometric_new
    val changePasswordNew: Int = R.drawable.ic_change_password_new
    val changePinNew: Int = R.drawable.ic_change_pin_new
    val chevronRightNew: Int = R.drawable.ic_chevron_right_new
    val emailNew: Int = R.drawable.ic_email_new
    val faqNew: Int = R.drawable.ic_faq_new
    val helpCenterNew: Int = R.drawable.ic_help_center_new
    val languageNew: Int = R.drawable.ic_language_new
    val logoutNew: Int = R.drawable.ic_logout_new
    val sourceAccountNew: Int = R.drawable.ic_manage_source_account_new
    val termAndConditionNew: Int = R.drawable.ic_tnc_new
    val infoOrange: Int = R.drawable.ic_info_orange
    val warningTriangle: Int = R.drawable.ic_warning_triangle
    val warningCircle: Int = R.drawable.ic_warning_circle
    val info: Int = R.drawable.ic_info
    val infoCircle: Int = R.drawable.ic_info_circle
    val alertCircle: Int = R.drawable.ic_alert_circle
    val calendarEvent: Int = R.drawable.ic_calendar_event
    val calendarDate: Int = R.drawable.ic_calendar_date
    val clock: Int = R.drawable.ic_clock
    val chevronRightOutline: Int = R.drawable.ic_chevron_right
    val mail: Int = R.drawable.ic_mail
    val customerCare: Int = R.drawable.ic_customer_care
    val shareTransfer: Int = R.drawable.ic_share
    val chevronLeft: Int = R.drawable.ic_chevron_left
    val chevronRight: Int = R.drawable.ic_chevron_right
    val chevronRightSmall: Int = R.drawable.ic_chevron_right_small
    val scheduleTransfer: Int = R.drawable.ic_scheduled_transfer
    val recentTransaction: Int = R.drawable.img_recent_transaction
    val savedList: Int = R.drawable.img_saved_list
    val search: Int = R.drawable.ic_search
    val noteTransfer: Int = R.drawable.ic_note_transfer
    val pencil: Int = R.drawable.ic_pencil
    val trash: Int = R.drawable.ic_trash_filled
    val circleArrowUpRight: Int = R.drawable.ic_circle_arrow_up_right
    val circleArrowDownLeft: Int = R.drawable.ic_circle_arrow_down_left
    val wallet: Int = R.drawable.ic_wallet
    val discount: Int = R.drawable.ic_discount
    val defaultBankLogo: Int = R.drawable.default_bank_logo
}

object BottomNav {
    val homeActive: Int = R.drawable.ic_home_active
    val homeInactive: Int = R.drawable.ic_home_inactive
    val homeTransparent: Int = R.drawable.ic_home_transfer
    val activityActive: Int = R.drawable.ic_activity_active
    val activityInactive: Int = R.drawable.ic_activity_inactive
    val messageActive: Int = R.drawable.ic_message_active
    val messageInactive: Int = R.drawable.ic_message_inactive
    val accountActive: Int = R.drawable.ic_account_active
    val accountInactive: Int = R.drawable.ic_account_inactive
}
