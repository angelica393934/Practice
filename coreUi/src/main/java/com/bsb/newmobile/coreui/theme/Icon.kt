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
    val otpMessage: Int = R.drawable.ic_otp_message
    val doubleCheck: Int = R.drawable.ic_double_check
    val point: Int = R.drawable.ic_point
    val deleteList: Int = R.drawable.ic_delete_list
    val moveBalance: Int = R.drawable.ic_move_balance
    val copy: Int = R.drawable.ic_copy
    val visibilityOn: Int = R.drawable.ic_visibility
    val visibilityOff: Int = R.drawable.ic_visibility_off
    val chevronRight: Int = R.drawable.ic_arrow_forward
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
    val mail: Int = R.drawable.ic_mail
    val customerCare: Int = R.drawable.ic_customer_care
}

object BottomNav {
    val homeActive: Int = R.drawable.ic_home_active
    val homeInactive: Int = R.drawable.ic_home_inactive
    val activityActive: Int = R.drawable.ic_activity_active
    val activityInactive: Int = R.drawable.ic_activity_inactive
    val messageActive: Int = R.drawable.ic_message_active
    val messageInactive: Int = R.drawable.ic_message_inactive
    val accountActive: Int = R.drawable.ic_account_active
    val accountInactive: Int = R.drawable.ic_account_inactive
}
