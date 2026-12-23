package com.bsb.newmobile.dashboard.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import com.bsb.newmobile.authorization.presentation.components.LOGOUT_SUCCESS_RESULT_KEY
import com.bsb.newmobile.dashboard.presentation.TermsAndConditionsScreen
import com.bsb.newmobile.dashboard.presentation.home.HomeDashboardRoute
import com.bsb.newmobile.dashboard.presentation.notification.NotificationRoute
import com.bsb.newmobile.dashboard.presentation.othermenus.OtherMenusRoute
import com.bsb.newmobile.dashboard.presentation.promo.PromoRoute
import com.bsb.newmobile.dashboard.presentation.promodetail.PromoDetailRoute
import com.bsb.newmobile.navigation.back
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.BiometricActivationTncDestination
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.LoginPinDestination
import com.bsb.newmobile.navigation.destination.MpinDestination
import com.bsb.newmobile.navigation.destination.NotificationDestination
import com.bsb.newmobile.navigation.destination.OtherMenusDestination
import com.bsb.newmobile.navigation.destination.PromoDestination
import com.bsb.newmobile.navigation.destination.PromoDetailDestination
import com.bsb.newmobile.navigation.destination.TermAndConditionsDestination
import com.bsb.newmobile.navigation.destination.TransferAckDestination
import com.bsb.newmobile.navigation.destination.TransferDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountCategoryDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import com.bsb.newmobile.navigation.goTo
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose

fun EntryProviderScope<AppNavKey>.homeDashboardNavigation(
    backStack: MutableList<AppNavKey>,
    isMessagesTabRequested: () -> Boolean,
    onMessagesTabOpened: () -> Unit,
) {
    entry<HomeDashboardDestination> {
        var triggerBiometricPrompt by remember { mutableStateOf(false) }
        var showLoginPinSuccessSheet by remember { mutableStateOf(false) }
        var isProfileBiometricTncAccepted by remember { mutableStateOf(false) }
        var isBiometricTncFromProfile by rememberSaveable { mutableStateOf(false) }
        val resultBus = LocalResultEventBus.current

        var refreshSignal by remember { androidx.compose.runtime.mutableIntStateOf(0) }

        ResultEffect<Boolean>(resultKey = BiometricActivationTncDestination.RESULT_KEY) { accepted ->
            if (accepted) {
                if (isBiometricTncFromProfile) {
                    isProfileBiometricTncAccepted = true
                } else {
                    triggerBiometricPrompt = true
                }
            }
        }

        ResultEffect<Boolean>(resultKey = LoginPinDestination.RESULT_KEY) { created ->
            if (created) {
                showLoginPinSuccessSheet = true
            }
        }

        ResultEffect<Boolean>(resultKey = TransferAckDestination.RESULT_KEY) { success ->
            if (success) {
                refreshSignal++
            }
        }

        ResultEffect<Boolean>(resultKey = VirtualAccountAckDestination.RESULT_KEY) { success ->
            if (success) {
                refreshSignal++
            }
        }

        HomeDashboardRoute(
            onNavigateAfterLogout = {
                resultBus.sendResult(resultKey = LOGOUT_SUCCESS_RESULT_KEY, result = true)
                backStack.clearAndGoTo(WelcomeDestination())
            },
            onNavigateToTransfer = {
                backStack.goTo(TransferDestination())
            },
            onNavigateToVirtualAccount = {
                backStack.goTo(VirtualAccountCategoryDestination)
            },
            // TODO(transfer-otp): repeat transfer from history also needs the OTP step once the
            //  configurable limit is reached, like Transfer Detail (see IsTransferOtpRequiredUseCase)
            onNavigateToTransferMpin = { quoteId ->
                backStack.goTo(MpinDestination(purpose = MpinPurpose.TRANSFER, quoteId = quoteId))
            },
            onNavigateToTransferAck = { reference ->
                backStack.goTo(TransferAckDestination(reference = reference))
            },
            onNavigateToNotifications = {
                backStack.goTo(NotificationDestination)
            },
            onNavigateToOtherMenus = {
                backStack.goTo(OtherMenusDestination)
            },
            onNavigateToPromo = {
                backStack.goTo(PromoDestination)
            },
            onNavigateToPromoDetail = { promoId ->
                backStack.goTo(PromoDetailDestination(promoId))
            },
            onNavigateToBiometricTnc = {
                isBiometricTncFromProfile = false
                backStack.goTo(BiometricActivationTncDestination)
            },
            triggerBiometricPrompt = triggerBiometricPrompt,
            onBiometricPromptHandled = {
                triggerBiometricPrompt = false
            },
            onNavigateToTerms = {
                backStack.goTo(TermAndConditionsDestination)
            },
            onNavigateToLoginPin = {
                backStack.goTo(LoginPinDestination)
            },
            showLoginPinSuccessSheet = showLoginPinSuccessSheet,
            onLoginPinSuccessSheetDismissed = {
                showLoginPinSuccessSheet = false
            },
            refreshSignal = refreshSignal,
            onNavigateToBiometricTncFromProfile = {
                isBiometricTncFromProfile = true
                backStack.goTo(BiometricActivationTncDestination)
            },
            isProfileBiometricTncAccepted = isProfileBiometricTncAccepted,
            onProfileBiometricTncResultHandled = {
                isProfileBiometricTncAccepted = false
            },
            openMessagesTab = isMessagesTabRequested(),
            onMessagesTabOpened = onMessagesTabOpened,
        )
    }

    entry<NotificationDestination> {
        NotificationRoute(
            onBack = { backStack.back() },
            onNavigateToTransferAck = { reference ->
                backStack.goTo(TransferAckDestination(reference = reference))
            },
        )
    }

    entry<OtherMenusDestination> {
        OtherMenusRoute(
            onBack = { backStack.back() },
            onNavigateToTransfer = { backStack.add(TransferDestination()) },
            onNavigateToVirtualAccount = { backStack.add(VirtualAccountCategoryDestination) },
        )
    }

    entry<PromoDestination> {
        PromoRoute(
            onBack = { backStack.back() },
            onNavigateToPromoDetail = { promoId ->
                backStack.goTo(PromoDetailDestination(promoId))
            },
        )
    }

    entry<PromoDetailDestination> { destination ->
        PromoDetailRoute(
            promoId = destination.promoId,
            onBack = { backStack.back() },
        )
    }

    entry<TermAndConditionsDestination> {
        TermsAndConditionsScreen(
            onBackClick = { backStack.back() })
    }
}

