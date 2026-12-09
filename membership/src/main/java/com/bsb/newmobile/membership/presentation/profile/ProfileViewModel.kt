package com.bsb.newmobile.membership.presentation.profile

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.shared.domain.usecase.ActivateBiometricUseCase
import com.bsb.newmobile.shared.domain.usecase.DeactivateBiometricUseCase
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val biometricStorage: BiometricStorage,
    private val activateBiometricUseCase: ActivateBiometricUseCase,
    private val deactivateBiometricUseCase: DeactivateBiometricUseCase
) :
    BaseMviViewModel<ProfileIntent, ProfileEvent, ProfileState, ProfileEffect>(ProfileState()) {

    init {
        observeBiometricStatus()
    }

    override fun onIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.LoadData -> loadProfileData()
            is ProfileIntent.SyncProfile -> sendEvent(ProfileEvent.ProfileSynced(intent.source))
            ProfileIntent.EditProfile -> {
                sendEffect(ProfileEffect.NavigateToEditProfile)
            }
            is ProfileIntent.ClickMenuItem -> {
                sendEffect(ProfileEffect.NavigateToMenu(intent.item))
            }
            is ProfileIntent.ToggleBiometric -> {
                if (intent.enabled) {
                    sendEffect(ProfileEffect.NavigateToBiometricTnc)
                } else {
                    updateBiometric { deactivateBiometricUseCase() }
                }
            }

            ProfileIntent.ActivateBiometric -> updateBiometric(
                onSuccess = { sendEvent(ProfileEvent.BiometricActivated) },
                onFailed = { sendEffect(ProfileEffect.ShowBiometricActivationFailed) }
            ) { activateBiometricUseCase() }

            ProfileIntent.DismissBiometricSuccessSheet -> sendEvent(ProfileEvent.BiometricSuccessSheetDismissed)
            ProfileIntent.Logout -> {
                sendEffect(ProfileEffect.NavigateToLogout)
            }
            ProfileIntent.DismissGeneralError -> sendEvent(ProfileEvent.GeneralErrorChanged(null))
        }
    }

    override fun reduce(currentState: ProfileState, event: ProfileEvent): ProfileState =
        when (event) {
            ProfileEvent.Loading -> currentState.copy(profileState = ScreenState.loading())
            is ProfileEvent.DataLoaded -> currentState.copy(
                profileState = ScreenState.success(Unit),
                name = event.name,
                phoneNumber = event.phoneNumber,
                photoUrl = event.photoUrl
            )

            is ProfileEvent.LoadFailed -> currentState.copy(
                profileState = ScreenState.error(event.throwable, event.throwable.message.orEmpty())
            )

            // The host loads it and shows its failures, so a missing profile changes nothing
            is ProfileEvent.ProfileSynced -> event.source.profile?.let { profile ->
                currentState.copy(
                    profileState = ScreenState.success(Unit),
                    name = profile.name,
                    phoneNumber = profile.maskedPhone,
                    photoUrl = profile.photoUrl,
                )
            } ?: currentState
            is ProfileEvent.BiometricToggled -> currentState.copy(isBiometricEnabled = event.enabled)
            ProfileEvent.BiometricUpdating -> currentState.copy(
                biometricUpdateState = ScreenState.loading()
            )

            ProfileEvent.BiometricUpdated -> currentState.copy(
                biometricUpdateState = ScreenState.success(Unit)
            )

            ProfileEvent.BiometricActivated -> currentState.copy(
                biometricUpdateState = ScreenState.success(Unit),
                isBiometricSuccessSheetVisible = true
            )

            ProfileEvent.BiometricSuccessSheetDismissed -> currentState.copy(
                isBiometricSuccessSheetVisible = false
            )

            is ProfileEvent.BiometricUpdateFailed -> currentState.copy(
                biometricUpdateState = ScreenState.error(
                    event.throwable,
                    event.throwable.message.orEmpty()
                )
            )

            is ProfileEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
        }

    // The switch mirrors the device's biometric flag, shared with the login screen
    private fun observeBiometricStatus() {
        viewModelScope.launch {
            biometricStorage.isBiometricActive.collect { active ->
                sendEvent(ProfileEvent.BiometricToggled(active))
            }
        }
    }

    private fun updateBiometric(
        onSuccess: () -> Unit = { sendEvent(ProfileEvent.BiometricUpdated) },
        // The switch stays on, so the user turns it off again instead of retrying from the sheet
        onFailed: (Throwable) -> Unit = { showGeneralError(it, retry = null) },
        update: suspend () -> Unit
    ) {
        if (state.value.isUpdatingBiometric) return

        viewModelScope.launch {
            startMviSuspend<Unit>(
                onLoading = { sendEvent(ProfileEvent.BiometricUpdating) },
                onError = { throwable ->
                    sendEvent(ProfileEvent.BiometricUpdateFailed(throwable))
                    onFailed(throwable)
                },
                onSuccess = { onSuccess() },
                block = update
            )
        }
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(ProfileEvent.Loading) },
                onError = { throwable ->
                    sendEvent(ProfileEvent.LoadFailed(throwable))
                    showGeneralError(throwable, retry = ProfileIntent.LoadData)
                },
                onSuccess = { profile ->
                    sendEvent(
                        ProfileEvent.DataLoaded(
                            name = profile.name,
                            phoneNumber = profile.maskedPhone,
                            photoUrl = profile.photoUrl
                        )
                    )
                }
            ) {
                getProfileUseCase()
            }
        }
    }

    private fun showGeneralError(throwable: Throwable, retry: ProfileIntent?) {
        throwable.toGeneralError(retry)?.let { sendEvent(ProfileEvent.GeneralErrorChanged(it)) }
    }
}
