package com.bsb.newmobile.membership.presentation.profile

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.bsb.newmobile.coreui.theme.SysIcon
import com.bsb.newmobile.membership.R

sealed class ProfileMenuType(
    @StringRes val title: Int,
    @DrawableRes val iconRes: Int
) {
    data object Email : ProfileMenuType(
        title = R.string.profile_menu_email,
        iconRes = SysIcon.emailNew,
    )

    data object SourceAccount : ProfileMenuType(
        title = R.string.profile_menu_source_account,
        iconRes = SysIcon.sourceAccountNew,
    )

    data object Language : ProfileMenuType(
        title = R.string.profile_menu_language,
        iconRes = SysIcon.languageNew,
    )

    data object ChangePassword : ProfileMenuType(
        title = R.string.profile_menu_change_password,
        iconRes = SysIcon.changePasswordNew,
    )

    data object Biometric : ProfileMenuType(
        title = R.string.profile_menu_biometric,
        iconRes = SysIcon.biometricNew,
    )

    data object ChangeAccessLogin : ProfileMenuType(
        title = R.string.profile_menu_change_access_login,
        iconRes = SysIcon.changePinNew,
    )

    data object ChangeMpin : ProfileMenuType(
        title = R.string.profile_menu_change_mpin,
        iconRes = SysIcon.changePinNew,
    )

    data object Faq : ProfileMenuType(
        title = R.string.profile_menu_faq,
        iconRes = SysIcon.faqNew,
    )

    data object TermAndCondition : ProfileMenuType(
        title = R.string.profile_menu_terms,
        iconRes = SysIcon.termAndConditionNew,
    )

    data object AboutUs : ProfileMenuType(
        title = R.string.profile_menu_about,
        iconRes = SysIcon.aboutNew,
    )

    data object AtmLocation : ProfileMenuType(
        title = R.string.profile_menu_atm_location,
        iconRes = SysIcon.atmLocationNew,
    )

    data object HelpCenter : ProfileMenuType(
        title = R.string.profile_menu_help_center,
        iconRes = SysIcon.helpCenterNew,
    )

    companion object {
        fun getAccountList(): List<ProfileMenuType> =
            listOf(
                Email,
                SourceAccount,
                Language,
            )

        fun getSecurityList(): List<ProfileMenuType> =
            listOf(
                ChangePassword,
                Biometric,
                ChangeAccessLogin,
                ChangeMpin,
            )

        fun getInfoAndHelpList(): List<ProfileMenuType> =
            listOf(
                Faq,
                TermAndCondition,
                AboutUs,
                AtmLocation,
                HelpCenter,
            )
    }
}