package com.bsb.newmobile.authorization.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.result.LocalResultEventBus
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.authorization.presentation.biometric.BiometricActivationTncScreen
import com.bsb.newmobile.authorization.presentation.components.rememberBiometricLoginPrompt
import com.bsb.newmobile.authorization.presentation.loginpin.LoginPinEffect
import com.bsb.newmobile.authorization.presentation.loginpin.LoginPinScreen
import com.bsb.newmobile.authorization.presentation.loginpin.LoginPinVerificationEffect
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.bsb.newmobile.authorization.presentation.loginpin.LoginPinVerificationIntent
import com.bsb.newmobile.authorization.presentation.loginpin.LoginPinVerificationScreen
import com.bsb.newmobile.authorization.presentation.loginpin.LoginPinVerificationViewModel
import com.bsb.newmobile.authorization.presentation.loginpin.LoginPinViewModel
import com.bsb.newmobile.authorization.presentation.mpin.MpinIntent
import com.bsb.newmobile.authorization.presentation.mpin.MpinScreen
import com.bsb.newmobile.authorization.presentation.mpin.MpinViewModel
import com.bsb.newmobile.authorization.presentation.otp.OtpIntent
import com.bsb.newmobile.authorization.presentation.otp.OtpScreen
import com.bsb.newmobile.authorization.presentation.otp.OtpViewModel
import com.bsb.newmobile.authorization.presentation.phonenumber.ActivationInputPhoneNumberEffect
import com.bsb.newmobile.authorization.presentation.phonenumber.ActivationInputPhoneNumberScreen
import com.bsb.newmobile.authorization.presentation.phonenumber.ActivationInputPhoneNumberViewModel
import com.bsb.newmobile.navigation.back
import com.bsb.newmobile.navigation.backTo
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.ActivationInputPhoneNumberDestination
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.BiometricActivationTncDestination
import com.bsb.newmobile.navigation.destination.CreatePasswordDestination
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.LoginPinDestination
import com.bsb.newmobile.navigation.destination.LoginPinVerificationDestination
import com.bsb.newmobile.navigation.destination.MpinDestination
import com.bsb.newmobile.navigation.destination.OtpDestination
import com.bsb.newmobile.navigation.replaceLast
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import com.bsb.newmobile.shared.domain.strategy.OtpNavEffect
import com.bsb.newmobile.navigation.destination.TransferAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountAckDestination
import com.bsb.newmobile.navigation.goTo
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import kotlinx.coroutines.launch

fun EntryProviderScope<AppNavKey>.authorizationNavigation(
    backStack: MutableList<AppNavKey>,
    onMpinSuccess: (() -> Unit)? = null
) {
    entry<ActivationInputPhoneNumberDestination> {
        val viewModel: ActivationInputPhoneNumberViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is ActivationInputPhoneNumberEffect.NavigateToOtp -> {
                        backStack.goTo(
                            OtpDestination(
                                purpose = OtpPurpose.ACTIVATION,
                                phoneNumber = effect.phoneNumber,
                                otpRef = effect.otpData.otpRef,
                                maskedPhone = effect.otpData.maskedPhone,
                                expiresIn = effect.otpData.expiresIn,
                                resendIn = effect.otpData.resendIn
                            )
                        )
                    }

                    ActivationInputPhoneNumberEffect.NavigateBack -> backStack.back()
                }
            }
        }

        ActivationInputPhoneNumberScreen(
            state = state,
            onIntent = viewModel::onIntent,
        )
    }

    entry<OtpDestination> { destination ->
        val viewModel: OtpViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val focusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(destination) {
            viewModel.onIntent(
                OtpIntent.Init(
                    purpose = destination.purpose,
                    otpRef = destination.otpRef,
                    maskedPhone = destination.maskedPhone,
                    expiresIn = destination.expiresIn,
                    resendIn = destination.resendIn,
                    phoneNumber = destination.phoneNumber,
                    quoteId = destination.quoteId,
                    alias = destination.alias
                )
            )
        }

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is OtpNavEffect.NavigateToCreatePassword -> {
                        // OTP is consumed: going back from create password lands on phone number input
                        backStack.backTo(ActivationInputPhoneNumberDestination)
                        backStack.goTo(CreatePasswordDestination(userId = effect.userId))
                    }

                    is OtpNavEffect.NavigateToMpin -> {
                        // OTP is consumed: going back from MPIN lands on the screen before the OTP
                        backStack.replaceLast(
                            MpinDestination(
                                purpose = effect.purpose,
                                quoteId = effect.quoteId,
                                alias = effect.alias
                            )
                        )
                    }

                    OtpNavEffect.NavigateToHome -> backStack.clearAndGoTo(HomeDashboardDestination)

                    OtpNavEffect.RequestOtpFocus -> {
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    }

                    OtpNavEffect.NavigateBack -> backStack.back()
                }
            }
        }

        OtpScreen(
            state = state,
            onIntent = viewModel::onIntent,
            focusRequester = focusRequester
        )
    }

    entry<MpinDestination> { key ->
        val viewModel: MpinViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val context = LocalContext.current
        val generalErrorMessage = stringResource(R.string.error_general)
        val resultBus = LocalResultEventBus.current

        LaunchedEffect(key) {
            viewModel.onIntent(MpinIntent.Init(key.purpose, key.quoteId, key.alias, key.inquiryId))
        }

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is MpinNavEffect.ShowSnackbar -> {
                        this@LaunchedEffect.launch { snackbarHostState.showSnackbar(effect.message.ifBlank { generalErrorMessage }) }
                    }
                    is MpinNavEffect.ShowToast -> {
                        Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                    }
                    MpinNavEffect.OnCreateMpinSuccess -> {
                        resultBus.sendResult(
                            resultKey = LoginDestination.ACTIVATION_SUCCESS_RESULT_KEY,
                            result = true
                        )
                        onMpinSuccess?.invoke()
                    }
                    is MpinNavEffect.NavigateToAck -> {
                        backStack.goTo(TransferAckDestination(effect.reference, isFromMpin = true))
                    }
                    is MpinNavEffect.NavigateToVirtualAccountAck -> {
                        backStack.goTo(VirtualAccountAckDestination(effect.transactionId, isFromMpin = true))
                    }
                    MpinNavEffect.NavigateToInputPhoneNumber -> {
                        backStack.backTo(ActivationInputPhoneNumberDestination)
                    }
                    MpinNavEffect.NavigateBack -> {
                        backStack.back()
                    }
                }
            }
        }

        MpinScreen(
            state = state,
            onIntent = viewModel::onIntent,
            snackbarHostState = snackbarHostState
        )
    }

    entry<BiometricActivationTncDestination> {
        val resultBus = LocalResultEventBus.current
        BiometricActivationTncScreen(
            onBackClick = { backStack.back() },
            onAcceptTnc = {
                resultBus.sendResult(
                    resultKey = BiometricActivationTncDestination.RESULT_KEY,
                    result = true
                )
                backStack.back()
            }
        )
    }

    entry<LoginPinDestination> {
        val viewModel: LoginPinViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val resultBus = LocalResultEventBus.current

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is LoginPinEffect.ShowSnackbar -> {
                        launch { snackbarHostState.showSnackbar(effect.message) }
                    }

                    LoginPinEffect.OnLoginPinCreated -> {
                        resultBus.sendResult(
                            resultKey = LoginPinDestination.RESULT_KEY,
                            result = true
                        )
                        backStack.back()
                    }

                    LoginPinEffect.NavigateBack -> {
                        backStack.back()
                    }
                }
            }
        }

        LoginPinScreen(
            state = state,
            onIntent = viewModel::onIntent,
            snackbarHostState = snackbarHostState
        )
    }

    entry<LoginPinVerificationDestination> {
        val viewModel: LoginPinVerificationViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val showBiometricPrompt = rememberBiometricLoginPrompt(
            onSuccess = { proof ->
                viewModel.onIntent(LoginPinVerificationIntent.OnBiometricAuthSuccess(proof))
            }
        )

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    LoginPinVerificationEffect.NavigateToHome -> {
                        backStack.clearAndGoTo(HomeDashboardDestination)
                    }

                    LoginPinVerificationEffect.NavigateToLoginWithPassword -> {
                        // Opened from the login screen: go back instead of stacking another login
                        if (LoginDestination in backStack) {
                            backStack.backTo(LoginDestination)
                        } else {
                            backStack.goTo(LoginDestination)
                        }
                    }

                    // The server no longer has this login method, so nothing should lead back here
                    LoginPinVerificationEffect.NavigateToLogin -> {
                        backStack.clearAndGoTo(LoginDestination)
                    }

                    LoginPinVerificationEffect.ShowBiometricPrompt -> showBiometricPrompt()
                }
            }
        }

        LoginPinVerificationScreen(
            state = state,
            onIntent = viewModel::onIntent
        )
    }
}
