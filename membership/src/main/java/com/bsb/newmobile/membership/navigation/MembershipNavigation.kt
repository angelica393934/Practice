package com.bsb.newmobile.membership.navigation

import android.widget.Toast
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.result.ResultEffect
import com.bsb.newmobile.authorization.presentation.components.LogoutSuccessContainer
import com.bsb.newmobile.authorization.presentation.components.rememberBiometricLoginPrompt
import com.bsb.newmobile.core.utils.CommonUtils.showToast
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.membership.BuildConfig
import com.bsb.newmobile.membership.R
import com.bsb.newmobile.membership.presentation.createpassword.CreatePasswordEffect
import com.bsb.newmobile.membership.presentation.createpassword.CreatePasswordIntent
import com.bsb.newmobile.membership.presentation.createpassword.CreatePasswordScreen
import com.bsb.newmobile.membership.presentation.createpassword.CreatePasswordViewModel
import com.bsb.newmobile.membership.presentation.login.LoginEffect
import com.bsb.newmobile.membership.presentation.login.LoginIntent
import com.bsb.newmobile.membership.presentation.login.LoginScreen
import com.bsb.newmobile.membership.presentation.login.LoginViewModel
import com.bsb.newmobile.membership.presentation.welcome.WelcomeEffect
import com.bsb.newmobile.membership.presentation.welcome.WelcomeIntent
import com.bsb.newmobile.membership.presentation.welcome.WelcomeScreen
import com.bsb.newmobile.membership.presentation.welcome.WelcomeViewModel
import com.bsb.newmobile.navigation.backTo
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.ActivationInputPhoneNumberDestination
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.CreatePasswordDestination
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.LoginPinVerificationDestination
import com.bsb.newmobile.navigation.destination.MpinDestination
import com.bsb.newmobile.navigation.destination.SplashDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import com.bsb.newmobile.navigation.goTo
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import kotlinx.coroutines.launch

// Long-pressing the bank logo resets login PIN/biometric storage and restarts from splash (dev flavor only)
private val isDevResetEnabled = BuildConfig.FLAVOR == "dev"
private const val DEV_RESET_MESSAGE = "[DEV] PIN, biometrik, dan status bottom sheet direset"

fun EntryProviderScope<AppNavKey>.membershipNavigation(backStack: MutableList<AppNavKey>) {
    entry<WelcomeDestination> { destination ->
        val viewModel: WelcomeViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val showBiometricPrompt = rememberBiometricLoginPrompt(
            onSuccess = { proof -> viewModel.onIntent(WelcomeIntent.OnBiometricAuthSuccess(proof)) }
        )
        // Saved so returning from Login or recreating the Activity does not prompt again
        var hasAutoTriggeredBiometric by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            if (destination.autoTriggerBiometric && !hasAutoTriggeredBiometric) {
                hasAutoTriggeredBiometric = true
                showBiometricPrompt()
            }
        }

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    WelcomeEffect.NavigateToActivation -> backStack.goTo(
                        ActivationInputPhoneNumberDestination
                    )

                    WelcomeEffect.NavigateToLogin -> backStack.goTo(LoginDestination)
                    WelcomeEffect.NavigateToHome -> backStack.clearAndGoTo(HomeDashboardDestination)
                    WelcomeEffect.NavigateToSplash -> {
                        Toast.makeText(context, DEV_RESET_MESSAGE, Toast.LENGTH_SHORT).show()
                        backStack.clearAndGoTo(SplashDestination)
                    }

                    is WelcomeEffect.ShowToast -> showToast(context, effect.message)
                }
            }
        }

        LogoutSuccessContainer {
            WelcomeScreen(
                state = state,
                onIntent = viewModel::onIntent,
                onBiometricClick = showBiometricPrompt,
                onLogoLongClick = if (isDevResetEnabled) {
                    { viewModel.onIntent(WelcomeIntent.OnDevResetClick) }
                } else {
                    null
                },
            )
        }

        state.generalError?.let { error ->
            GeneralErrorBottomSheet(
                error = error,
                onRetry = { showBiometricPrompt() },
                onDismissRequest = { viewModel.onIntent(WelcomeIntent.DismissGeneralError) },
            )
        }
    }
    entry<LoginDestination> {
        val viewModel: LoginViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val snackbarHostState = remember { SnackbarHostState() }
        val activationSuccessMessage = stringResource(R.string.login_activation_success)

        ResultEffect<Boolean>(resultKey = LoginDestination.ACTIVATION_SUCCESS_RESULT_KEY) { success ->
            if (success) {
                snackbarHostState.showSnackbar(activationSuccessMessage)
            }
        }

        val showBiometricPrompt = rememberBiometricLoginPrompt(
            onSuccess = { proof -> viewModel.onIntent(LoginIntent.OnBiometricAuthSuccess(proof)) }
        )

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    LoginEffect.NavigateToHome -> backStack.clearAndGoTo(HomeDashboardDestination)
                    LoginEffect.NavigateToSplash -> {
                        Toast.makeText(context, DEV_RESET_MESSAGE, Toast.LENGTH_SHORT).show()
                        backStack.clearAndGoTo(SplashDestination)
                    }

                }
            }
        }

        LoginScreen(
            state = state,
            onIntent = viewModel::onIntent,
            snackbarHostState = snackbarHostState,
            onBiometricClick = showBiometricPrompt,
            onPinAccessClick = { backStack.goTo(LoginPinVerificationDestination) },
            onLogoLongClick = if (isDevResetEnabled) {
                { viewModel.onIntent(LoginIntent.OnDevResetClick) }
            } else {
                null
            },
        )

        state.generalError?.let { error ->
            GeneralErrorBottomSheet(
                error = error,
                onRetry = { showBiometricPrompt() },
                onDismissRequest = { viewModel.onIntent(LoginIntent.DismissGeneralError) },
            )
        }
    }
    entry<CreatePasswordDestination> { destination ->
        val viewModel: CreatePasswordViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val generalErrorMessage = stringResource(R.string.error_general)

        LaunchedEffect(destination) {
            viewModel.onIntent(CreatePasswordIntent.Init(destination.userId))
        }

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    CreatePasswordEffect.NavigateToCreateMpin -> backStack.goTo(MpinDestination(purpose = MpinPurpose.CREATE_MPIN))
                    is CreatePasswordEffect.ShowSnackbar -> {
                        this@LaunchedEffect.launch { snackbarHostState.showSnackbar(effect.message.ifBlank { generalErrorMessage }) }
                    }

                    CreatePasswordEffect.NavigateToInputPhoneNumber -> {
                        backStack.backTo(ActivationInputPhoneNumberDestination)
                    }
                }
            }
        }

        CreatePasswordScreen(
            state = state,
            onIntent = viewModel::onIntent,
            snackbarHostState = snackbarHostState,
        )
    }
}
