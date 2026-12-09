package com.bsb.newmobile.membership.presentation.profile

import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.shared.domain.model.Profile

// Profile owned by the host screen, so the Profile tab does not hit the profile API itself
data class ProfileSource(val profile: Profile?)

sealed interface ProfileIntent {
    data object LoadData : ProfileIntent
    data class SyncProfile(val source: ProfileSource) : ProfileIntent
    data object EditProfile : ProfileIntent
    data class ClickMenuItem(val item: ProfileMenuType) : ProfileIntent
    data class ToggleBiometric(val enabled: Boolean) : ProfileIntent
    data object ActivateBiometric : ProfileIntent
    data object DismissBiometricSuccessSheet : ProfileIntent
    data object Logout : ProfileIntent
    data object DismissGeneralError : ProfileIntent
}

sealed interface ProfileEvent {
    data object Loading : ProfileEvent
    data class DataLoaded(
        val name: String,
        val phoneNumber: String,
        val photoUrl: String
    ) : ProfileEvent

    data class LoadFailed(val throwable: Throwable) : ProfileEvent
    data class ProfileSynced(val source: ProfileSource) : ProfileEvent
    data class BiometricToggled(val enabled: Boolean) : ProfileEvent
    data object BiometricUpdating : ProfileEvent
    data object BiometricUpdated : ProfileEvent
    data object BiometricActivated : ProfileEvent
    data class BiometricUpdateFailed(val throwable: Throwable) : ProfileEvent
    data object BiometricSuccessSheetDismissed : ProfileEvent
    data class GeneralErrorChanged(val error: GeneralError<ProfileIntent>?) : ProfileEvent
}

data class ProfileState(
    val profileState: ScreenState<Unit> = ScreenState.default(),
    val name: String = "",
    val phoneNumber: String = "",
    val photoUrl: String = "",
    val isBiometricEnabled: Boolean = false,
    val biometricUpdateState: ScreenState<Unit> = ScreenState.default(),
    val isBiometricSuccessSheetVisible: Boolean = false,
    val accountMenus: List<ProfileMenuType> = ProfileMenuType.getAccountList(),
    val securityMenus: List<ProfileMenuType> = ProfileMenuType.getSecurityList(),
    val infoAndHelpMenus: List<ProfileMenuType> = ProfileMenuType.getInfoAndHelpList(),
    val generalError: GeneralError<ProfileIntent>? = null,
) {
    val isUpdatingBiometric: Boolean get() = biometricUpdateState is ScreenState.Loading
}

sealed interface ProfileEffect {
    data object NavigateToEditProfile : ProfileEffect
    data class NavigateToMenu(val item: ProfileMenuType) : ProfileEffect
    data object NavigateToBiometricTnc : ProfileEffect
    data object NavigateToLogout : ProfileEffect
    data object ShowBiometricActivationFailed : ProfileEffect
}