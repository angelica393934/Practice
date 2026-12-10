package com.bsb.newmobile

import android.widget.Toast
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.bsb.newmobile.authorization.navigation.authorizationNavigation
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.ConnectionErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbSessionExpiredDialog
import com.bsb.newmobile.dashboard.navigation.homeDashboardNavigation
import com.bsb.newmobile.main.MainDialog
import com.bsb.newmobile.main.MainEffect
import com.bsb.newmobile.membership.navigation.membershipNavigation
import com.bsb.newmobile.navigation.back
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.deeplink.DeepLinkEffect
import com.bsb.newmobile.navigation.deeplink.DeepLinkNavigator
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.HomeMessagesTabDestination
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.SplashDestination
import com.bsb.newmobile.navigation.goTo
import com.bsb.newmobile.navigation.utils.CustomNavEntryDecorator
import com.bsb.newmobile.navigation.utils.rememberAppNavBackStack
import com.bsb.newmobile.navigation.utils.slideInFromLeft
import com.bsb.newmobile.navigation.utils.slideOutToRight
import com.bsb.newmobile.onboarding.navigation.onboardingNavigation
import com.bsb.newmobile.security.screen.SecureScreenConfig
import com.bsb.newmobile.security.screen.SecureScreenPolicy
import com.bsb.newmobile.splash.navigation.splashNavigation
import com.bsb.newmobile.transaction.navigation.transactionNavigation
import com.bsb.newmobile.transfer.navigation.transferNavigation
import com.bsb.newmobile.utils.deeplink.appDeepLinkPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.serialization.serializer

@Composable
fun App(
    deeplinkDestination: List<AppNavKey>?,
    onDeepLinkConsumed: () -> Unit,
    dialog: MainDialog? = null,
    onSessionExpiredConfirmed: () -> Unit = {},
    onSessionEntryOpened: () -> Unit = {},
    effects: Flow<MainEffect> = emptyFlow(),
    onConnectionLostDismissed: () -> Unit = {},
    onConnectionRetry: () -> Unit = {},
    onLoggedInChanged: (Boolean) -> Unit = {},
    onScreenChanged: (String) -> Unit = {},
    secureScreenPolicy: SecureScreenPolicy = SecureScreenConfig.policy,
    onSecureScreenChanged: (Boolean) -> Unit = {},
) {
    val backStack = rememberAppNavBackStack(SplashDestination)
    val context = LocalContext.current
    var openMessagesTab by rememberSaveable { mutableStateOf(false) }
    val deepLinkNavigator = remember(backStack) {
        DeepLinkNavigator(
            backStack = backStack,
            policy = appDeepLinkPolicy,
            push = { key ->
                if (key == HomeMessagesTabDestination) openMessagesTab = true else backStack.goTo(
                    key
                )
            },
            restartFromSplash = { backStack.clearAndGoTo(SplashDestination) },
        )
    }

    DeepLinkEffect(
        deeplinkDestination = deeplinkDestination,
        navigator = deepLinkNavigator,
        onDeepLinkConsumed = onDeepLinkConsumed
    )

    // Every post-login screen sits on top of the home dashboard
    LaunchedEffect(backStack) {
        snapshotFlow { HomeDashboardDestination in backStack }.collect(onLoggedInChanged)
    }

    // Breadcrumb for every top-of-stack change
    LaunchedEffect(backStack) {
        snapshotFlow { backStack.lastOrNull() }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { onScreenChanged(it.screenName()) }
    }

    // FLAG_SECURE follows the screen on top of the back stack
    LaunchedEffect(backStack, secureScreenPolicy) {
        snapshotFlow { backStack.lastOrNull() }
            .filterNotNull()
            .map(secureScreenPolicy::isSecure)
            .distinctUntilChanged()
            .collect(onSecureScreenChanged)
    }

    LaunchedEffect(backStack) {
        effects.collect { effect ->
            when (effect) {
                is MainEffect.NavigateToSessionEntry -> {
                    backStack.clearAndGoTo(effect.destination)
                    onSessionEntryOpened()
                }

                MainEffect.ShowBiometricDisabled -> {
                    // todo add something if needed, biometric is disabled when the settings changed
                }
            }
        }
    }

    when (dialog) {
        MainDialog.SESSION_EXPIRED -> BsbSessionExpiredDialog(
            onReLoginClick = onSessionExpiredConfirmed,
        )

        MainDialog.CONNECTION_LOST -> ConnectionErrorBottomSheet(
            onDismissRequest = onConnectionLostDismissed,
            onRetryClick = onConnectionRetry,
            // Splash cannot continue without the anonymous token
            dismissable = backStack.lastOrNull() != SplashDestination,
        )

        null -> Unit
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.back() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            rememberResultEventBusNavEntryDecorator(),
            remember { CustomNavEntryDecorator() }
        ),
        entryProvider = entryProvider(fallback = { key ->
            NavEntry(
                key = key,
                metadata = NavDisplay.transitionSpec { EnterTransition.None togetherWith ExitTransition.None } +
                        NavDisplay.popTransitionSpec { EnterTransition.None togetherWith ExitTransition.None }
            ) {
                LaunchedEffect(Unit) {
                    backStack.back()
                    if (BuildConfig.DEBUG) {
                        Toast.makeText(context, "$key doesn't exist", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }) {
            splashNavigation(backStack)
            onboardingNavigation(backStack)
            membershipNavigation(backStack)
            authorizationNavigation(
                backStack = backStack,
                onMpinSuccess = {
                    backStack.clearAndGoTo(LoginDestination)
                }
            )
            homeDashboardNavigation(
                backStack = backStack,
                isMessagesTabRequested = { openMessagesTab },
                onMessagesTabOpened = { openMessagesTab = false },
            )
            transferNavigation(backStack)
            transactionNavigation(backStack)
        },

        transitionSpec = {
            slideInFromLeft() togetherWith slideOutToRight()
        },
        popTransitionSpec = {
            slideInFromLeft() togetherWith slideOutToRight()
        },
        predictivePopTransitionSpec = {
            slideInFromLeft() togetherWith slideOutToRight()
        },
    )
}

// serialName survives R8 obfuscation (unlike simpleName) and never includes destination args
private fun AppNavKey.screenName(): String =
    runCatching { serializer(this::class.java).descriptor.serialName.substringAfterLast('.') }
        .getOrDefault(this::class.java.simpleName)
