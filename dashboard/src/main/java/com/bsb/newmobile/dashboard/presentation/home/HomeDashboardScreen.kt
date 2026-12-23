package com.bsb.newmobile.dashboard.presentation.home

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.TransactionHistoryAccountSource
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.TransactionHistoryRoute
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.UserAccountsBottomSheet
import com.bsb.newmobile.authorization.presentation.components.BiometricActivationErrorSnackbarHost
import com.bsb.newmobile.authorization.presentation.components.BiometricCancelActivationBottomSheet
import com.bsb.newmobile.authorization.presentation.components.BiometricNotSupportedBottomSheet
import com.bsb.newmobile.authorization.presentation.components.BiometricSetupBottomSheet
import com.bsb.newmobile.authorization.presentation.components.BiometricSuccessBottomSheet
import com.bsb.newmobile.authorization.presentation.components.LoginPinSuccessBottomSheet
import com.bsb.newmobile.authorization.presentation.components.biometricActivationFailedMessage
import com.bsb.newmobile.authorization.presentation.components.rememberBiometricActivationPrompt
import com.bsb.newmobile.authorization.presentation.components.rememberBiometricEnrollmentCheck
import com.bsb.newmobile.core.state.ComposableLifecycle
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.CommonUtils.copyTextToClipboard
import com.bsb.newmobile.core.utils.CommonUtils.showToast
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.BsbSavingInfoCard
import com.bsb.newmobile.coreui.BsbSavingInfoCardIcons
import com.bsb.newmobile.coreui.BsbSavingInfoCardVariant
import com.bsb.newmobile.coreui.atom.badge.BsbCountBadge
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.molecule.banner.BsbAlertBanner
import com.bsb.newmobile.coreui.molecule.bottomsheet.confirmation.LogoutBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.soon.ComingSoonBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.pulltorefresh.BsbPullToRefreshBox
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarPosition
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.domain.model.Promo
import com.bsb.newmobile.dashboard.presentation.bottomsheet.HelpCenterBottomSheet
import com.bsb.newmobile.dashboard.presentation.message.MessageRoute
import com.bsb.newmobile.membership.presentation.profile.ProfileMenuType
import com.bsb.newmobile.membership.presentation.profile.ProfileRoute
import com.bsb.newmobile.membership.presentation.profile.ProfileSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// TODO(unconfirmed): Home unread bubbles stay hidden while the counts are dummy data (U1)
private const val SHOW_HOME_UNREAD_BADGES = false

@Composable
fun HomeDashboardRoute(
    modifier: Modifier = Modifier,
    viewModel: HomeDashboardViewModel = hiltViewModel(),
    onNavigateAfterLogout: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToQris: () -> Unit = {},
    onNavigateToOtherMenus: () -> Unit = {},
    onNavigateToPromo: () -> Unit = {},
    onNavigateToPromoDetail: (String) -> Unit = {},
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToVirtualAccount: () -> Unit = {},
    onNavigateToTransferMpin: (String) -> Unit = {},
    onNavigateToTransferAck: (String) -> Unit = {},
    onNavigateToBiometricTnc: () -> Unit = {},
    onNavigateToTerms: () -> Unit = {},
    triggerBiometricPrompt: Boolean = false,
    onBiometricPromptHandled: () -> Unit = {},
    onNavigateToLoginPin: () -> Unit = {},
    showLoginPinSuccessSheet: Boolean = false,
    onLoginPinSuccessSheetDismissed: () -> Unit = {},
    onNavigateToBiometricTncFromProfile: () -> Unit = {},
    isProfileBiometricTncAccepted: Boolean = false,
    onProfileBiometricTncResultHandled: () -> Unit = {},
    refreshSignal: Int = 0,
    openMessagesTab: Boolean = false,
    onMessagesTabOpened: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var messagesReloadSignal by rememberSaveable { mutableIntStateOf(0) }
    var transactionsReloadSignal by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val biometricErrorSnackbarHostState = remember { SnackbarHostState() }
    val biometricFailedMessage = biometricActivationFailedMessage()
    val context = LocalContext.current
    var showComingSoonSheet by remember { mutableStateOf(false) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.onIntent(HomeDashboardIntent.SelectTab(HomeDashboardTab.BERANDA))
            viewModel.onIntent(HomeDashboardIntent.ReloadAccount)
            transactionsReloadSignal++
            messagesReloadSignal++
        }
    }

    LaunchedEffect(openMessagesTab) {
        if (openMessagesTab) {
            viewModel.onIntent(HomeDashboardIntent.SelectTab(HomeDashboardTab.PESAN))
            messagesReloadSignal++
            onMessagesTabOpened()
        }
    }

    ComposableLifecycle { _, event ->
        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
            viewModel.onIntent(HomeDashboardIntent.LoadData)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeDashboardEffect.ShowBiometricActivationFailed -> {
                    launch { biometricErrorSnackbarHostState.showSnackbar(biometricFailedMessage) }
                }

                is HomeDashboardEffect.ShowSnackBar -> {
                    launch {
                        // Replace the current snackbar instead of queueing behind it.
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }

                HomeDashboardEffect.NavigateToLogout -> {
                    onNavigateAfterLogout()
                }

                HomeDashboardEffect.NavigateToNotifications -> {
//                    TODO remove this in sprint 2
                    showComingSoonSheet = true
//                    onNavigateToNotifications()
                }

                HomeDashboardEffect.NavigateToQris -> {
                    onNavigateToQris()
                }

                HomeDashboardEffect.NavigateToOtherMenus -> {
                    onNavigateToOtherMenus()
                }

                HomeDashboardEffect.NavigateToPromo -> {
                    onNavigateToPromo()
                }

                is HomeDashboardEffect.NavigateToPromoDetail -> {
                    onNavigateToPromoDetail(effect.promoId)
                }

                HomeDashboardEffect.NavigateToTransfer -> {
                    onNavigateToTransfer()
                }

                HomeDashboardEffect.NavigateToVirtualAccount -> {
                    onNavigateToVirtualAccount()
                }

                HomeDashboardEffect.ShowComingSoon -> {
                    showComingSoonSheet = true
                }

                is HomeDashboardEffect.NavigateToFeature -> {
                    showToast(context, effect.featureName)
                }
            }

        }
    }
    if (showComingSoonSheet) {
        ComingSoonBottomSheet(
            onDismissRequest = { showComingSoonSheet = false }
        )
    }

    HomeDashboardScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        biometricErrorSnackbarHostState = biometricErrorSnackbarHostState,
        onIntent = { intent ->
            if (intent is HomeDashboardIntent.CopyAccountNumber) {
                val targetNumber = intent.accountNumber.ifBlank { state.accountNumber }
                val account = state.accounts.firstOrNull { it.accountNumber == targetNumber }
                    ?: state.selectedAccount?.takeIf { it.accountNumber == targetNumber }
                    ?: state.selectedAccount
                val textToCopy = if (account != null && account.ownerName.isNotBlank()) {
                    "${account.accountNumber}\n${account.ownerName}"
                } else {
                    targetNumber
                }
                context.copyTextToClipboard(textToCopy)
            }
            viewModel.onIntent(intent)
        },
        onNavigateToBiometricTnc = onNavigateToBiometricTnc,
        onNavigateToTerms = onNavigateToTerms,
        onNavigateToTransfer = onNavigateToTransfer,
        onNavigateToTransferMpin = onNavigateToTransferMpin,
        onNavigateToTransferAck = onNavigateToTransferAck,
        triggerBiometricPrompt = triggerBiometricPrompt,
        onBiometricPromptHandled = onBiometricPromptHandled,
        onNavigateToLoginPin = onNavigateToLoginPin,
        showLoginPinSuccessSheet = showLoginPinSuccessSheet,
        onLoginPinSuccessSheetDismissed = onLoginPinSuccessSheetDismissed,
        onNavigateToBiometricTncFromProfile = onNavigateToBiometricTncFromProfile,
        isProfileBiometricTncAccepted = isProfileBiometricTncAccepted,
        onProfileBiometricTncResultHandled = onProfileBiometricTncResultHandled,
        refreshSignal = refreshSignal,
        messagesReloadSignal = messagesReloadSignal,
        transactionsReloadSignal = transactionsReloadSignal,
        modifier = modifier
    )

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(HomeDashboardIntent.DismissGeneralError) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    state: HomeDashboardState,
    onIntent: (HomeDashboardIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    biometricErrorSnackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onNavigateToBiometricTnc: () -> Unit = {},
    onNavigateToTerms: () -> Unit = {},
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToTransferMpin: (String) -> Unit = {},
    onNavigateToTransferAck: (String) -> Unit = {},
    triggerBiometricPrompt: Boolean = false,
    onBiometricPromptHandled: () -> Unit = {},
    onNavigateToLoginPin: () -> Unit = {},
    showLoginPinSuccessSheet: Boolean = false,
    onLoginPinSuccessSheetDismissed: () -> Unit = {},
    onNavigateToBiometricTncFromProfile: () -> Unit = {},
    isProfileBiometricTncAccepted: Boolean = false,
    onProfileBiometricTncResultHandled: () -> Unit = {},
    refreshSignal: Int = 0,
    messagesReloadSignal: Int = 0,
    transactionsReloadSignal: Int = 0,
) {
    CommonUtils.TransparentStatusBarEffect()

    val context = LocalContext.current
    val contactNumber = stringResource(R.string.number_contact_center)
    val emailAddress = stringResource(R.string.email_contact_center)
    var showHelpCenterSheet by remember { mutableStateOf(false) }
    var showLogoutSheet by remember { mutableStateOf(false) }
    var showExitSheet by remember { mutableStateOf(false) }
    var showComingSoonSheet by remember { mutableStateOf(false) }
    var showBiometricCancelSheet by remember { mutableStateOf(false) }
    var showBiometricNotSupportedSheet by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val onLogoutClick = remember { { showLogoutSheet = true } }
    val onMenuItemClick: (HomeDashboardMenuItem) -> Unit = remember(onIntent) {
        { item -> onIntent(HomeDashboardIntent.ClickMenuItem(item)) }
    }
    val onPromoClick: (Promo) -> Unit = remember(onIntent) {
        { promo -> onIntent(HomeDashboardIntent.ClickPromo(promo)) }
    }
    val onContactCenterClick = remember(context, contactNumber) {
        {
            try {
                val intent = Intent(
                    Intent.ACTION_DIAL,
                    "tel:$contactNumber".toUri()
                )
                context.startActivity(intent)
            } catch (_: Exception) {
            }
        }
    }
    val onEmailClick = remember(context, emailAddress) {
        {
            try {
                val intent = Intent(
                    Intent.ACTION_SENDTO,
                    "mailto:$emailAddress".toUri()
                )
                context.startActivity(intent)
            } catch (_: Exception) {
            }
        }
    }

    BackHandler {
        if (state.selectedTab != HomeDashboardTab.BERANDA) {
            onIntent(HomeDashboardIntent.SelectTab(HomeDashboardTab.BERANDA))
        } else {
            showExitSheet = true
        }
    }
    val showBiometricActivationPrompt = rememberBiometricActivationPrompt(
        onSuccess = {
            onIntent(HomeDashboardIntent.ActivateBiometric)
            onBiometricPromptHandled()
        },
        onCancel = { showBiometricCancelSheet = true },
        onFailure = { message ->
            coroutineScope.launch {
                biometricErrorSnackbarHostState.showSnackbar(message)
            }
        },
        onDismiss = onBiometricPromptHandled
    )

    val checkBiometricEnrollment = rememberBiometricEnrollmentCheck(
        onEnrolled = onNavigateToBiometricTnc,
        onNotSupported = { showBiometricNotSupportedSheet = true }
    )

    if (showBiometricCancelSheet) {
        BiometricCancelActivationBottomSheet(
            onContinueClick = {
                showBiometricCancelSheet = false
                showBiometricActivationPrompt()
            },
            onExitClick = { showBiometricCancelSheet = false },
        )
    }

    if (showBiometricNotSupportedSheet) {
        BiometricNotSupportedBottomSheet(
            onDismissRequest = { showBiometricNotSupportedSheet = false },
        )
    }

    LaunchedEffect(triggerBiometricPrompt) {
        if (triggerBiometricPrompt) {
            showBiometricActivationPrompt()
        }
    }

    if (state.isBiometricSheetVisible) {
        BiometricSetupBottomSheet(
            onDismissRequest = { onIntent(HomeDashboardIntent.DismissBiometricSheet) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            onActivateBiometricClick = {
                onIntent(HomeDashboardIntent.DismissBiometricSheet)
                checkBiometricEnrollment()
            },
            onActivatePinClick = {
                onIntent(HomeDashboardIntent.DismissBiometricSheet)
                onNavigateToLoginPin()
            },
            onLaterClick = { onIntent(HomeDashboardIntent.DismissBiometricSheet) }
        )
    }

    BsbLoadingDialog(isVisible = state.isLoggingOut || state.isActivatingBiometric)

    if (state.isBiometricSuccessSheetVisible) {
        BiometricSuccessBottomSheet(
            onDismissRequest = { onIntent(HomeDashboardIntent.DismissBiometricSuccessSheet) },
            onExploreClick = { onIntent(HomeDashboardIntent.DismissBiometricSuccessSheet) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        )
    }

    if (showLoginPinSuccessSheet) {
        LoginPinSuccessBottomSheet(
            onDismissRequest = onLoginPinSuccessSheetDismissed,
            onExploreClick = onLoginPinSuccessSheetDismissed,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        )
    }

    if (showHelpCenterSheet) {
        HelpCenterBottomSheet(
            onDismissRequest = { showHelpCenterSheet = false }
        )
    }

    if (showLogoutSheet) {
        LogoutBottomSheet(
            onDismissRequest = { showLogoutSheet = false },
            onConfirmClick = {
                showLogoutSheet = false
                onIntent(HomeDashboardIntent.Logout)
            }
        )
    }

    if (showExitSheet) {
        LogoutBottomSheet(
            onDismissRequest = { showExitSheet = false },
            onConfirmClick = {
                showExitSheet = false
                (context as? Activity)?.finish()
            }
        )
    }

    if (state.isAccountsBottomSheetVisible) {
        UserAccountsBottomSheet(
            accounts = state.displayedAccounts,
            selectedAccountNumber = state.accountNumber,
            isLoading = state.isAccountsLoading,
            title = stringResource(R.string.choose_source_account),
            onSelectAccount = { accountNumber ->
                onIntent(HomeDashboardIntent.SelectPrimaryAccount(accountNumber))
            },
            onCopyAccountNumber = { accountNumber ->
                onIntent(HomeDashboardIntent.CopyAccountNumber(accountNumber))
            },
            onDismissRequest = {
                onIntent(HomeDashboardIntent.DismissAccountsBottomSheet)
            },
        )
    }

    if (showComingSoonSheet) {
        ComingSoonBottomSheet(
            onDismissRequest = { showComingSoonSheet = false }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentWindowInsets = WindowInsets(0),
            containerColor = Bsb.Color.BG.Brand50,
            bottomBar = {
                HomeDashboardBottomNavigationBar(
                    selectedTab = state.selectedTab,
                    onTabSelected = { tab -> onIntent(HomeDashboardIntent.SelectTab(tab)) },
                    onQrisClick = { onIntent(HomeDashboardIntent.OpenQris) },
                    messageUnreadCount = if (SHOW_HOME_UNREAD_BADGES) state.messageUnreadCount else 0
                )
            }
        ) { paddingValues ->
            when (state.selectedTab) {
                HomeDashboardTab.BERANDA -> {
                    BsbPullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { onIntent(HomeDashboardIntent.Refresh) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        indicatorModifier = Modifier.statusBarsPadding()
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.bg_top_home),
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth(),
                                contentScale = ContentScale.FillWidth
                            )

                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                                HomeTopHeaderSection(
                                    state = state,
                                    onIntent = onIntent,
                                    onLogoutClick = onLogoutClick
                                )

                                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
                                    contentPadding = PaddingValues(bottom = Dimension.SIZE_24)
                                ) {
                                    item {
                                        HomeHeaderCardSection(
                                            state = state,
                                            onIntent = onIntent,
                                            modifier = Modifier.padding(horizontal = Dimension.SIZE_16)
                                        )
                                    }

                                    item {
                                        HomeMainMenuSection(
                                            menuItems = state.menuItems,
                                            onMenuItemClick = onMenuItemClick,
                                            modifier = Modifier.padding(horizontal = Dimension.SIZE_16)
                                        )
                                    }

                                    item {
                                        HomePromoSection(
                                            promos = state.promos,
                                            onPromoClick = onPromoClick,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    item {
                                        HomeHelpCenterSection(
                                            onContactCenterClick = onContactCenterClick,
                                            onEmailClick = onEmailClick,
                                            modifier = Modifier.padding(horizontal = Dimension.SIZE_16)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HomeDashboardTab.AKTIFITAS -> {
                    TransactionHistoryRoute(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        onNavigateToTransfer = onNavigateToTransfer,
                        onNavigateToTransferMpin = onNavigateToTransferMpin,
                        refreshSignal = refreshSignal,
                        reloadSignal = transactionsReloadSignal,
                        accountSource = TransactionHistoryAccountSource(
                            account = state.selectedAccount,
                            isLoading = state.isBalanceLoading,
                            isError = state.accountState is ScreenState.Error,
                        ),
                        onRefreshAccount = { onIntent(HomeDashboardIntent.Refresh) },
                        onPrimaryAccountChanged = { account ->
                            onIntent(HomeDashboardIntent.PrimaryAccountUpdated(account))
                        },
                    )
                }

                HomeDashboardTab.PENGATURAN -> {
                    ProfileRoute(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        onNavigateToLogout = { showLogoutSheet = true },
                        onNavigateToEditProfile = { showComingSoonSheet = true },
                        onNavigateToMenu = { menu ->
                            when (menu) {
                                ProfileMenuType.HelpCenter -> showHelpCenterSheet = true
                                ProfileMenuType.TermAndCondition -> onNavigateToTerms()
                                ProfileMenuType.ChangeAccessLogin -> onNavigateToLoginPin()
                                ProfileMenuType.Email,
                                ProfileMenuType.SourceAccount,
                                ProfileMenuType.Language,
                                ProfileMenuType.ChangePassword,
                                ProfileMenuType.ChangeMpin,
                                ProfileMenuType.Faq,
                                ProfileMenuType.AboutUs,
                                ProfileMenuType.AtmLocation -> showComingSoonSheet = true

                                ProfileMenuType.Biometric -> Unit
                            }
                        },
                        onNavigateToBiometricTnc = onNavigateToBiometricTncFromProfile,
                        isBiometricTncAccepted = isProfileBiometricTncAccepted,
                        onBiometricTncResultHandled = onProfileBiometricTncResultHandled,
                        bottomContentPadding = Dimension.SIZE_36,
                        profileSource = ProfileSource(state.profile),
                    )
                }

                HomeDashboardTab.PESAN -> {
                    MessageRoute(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        onNavigateToTransferAck = onNavigateToTransferAck,
                        reloadSignal = messagesReloadSignal,
                    )
                }
            }

            // Rendered in its own Dialog window, so it stays above bottom sheets.
            BsbSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(horizontal = Dimension.SIZE_8),
                variant = BsbSnackbarVariant.SUCCESS,
                position = BsbSnackbarPosition.TOP,
            )

            BiometricActivationErrorSnackbarHost(
                hostState = biometricErrorSnackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16),
            )
        }
    }
}

@Composable
private fun HomeTopHeaderSection(
    state: HomeDashboardState,
    onIntent: (HomeDashboardIntent) -> Unit,
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit = { onIntent(HomeDashboardIntent.Logout) }
) {
    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = Dimension.SIZE_16),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)
            ) {
                BsbInitialAvatar(name = state.userName)

                Column {
                    Text(
                        text = state.greeting,
                        style = Bsb.Font.BodyS.Regular,
                        color = Color.White
                    )
                    Text(
                        text = state.userName.ifEmpty { "-" },
                        style = Bsb.Font.BodyM.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .size(Dimension.SIZE_36)
                            .clip(CircleShape)
                            .safeClickable(
                                role = Role.Button,
                                onClick = { onIntent(HomeDashboardIntent.OpenNotifications) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_notifications),
                            contentDescription = stringResource(
                                R.string.label_notification_count,
                                state.unreadNotificationCount
                            ),
                            modifier = Modifier.size(Dimension.SIZE_28),
                            tint = Color.White
                        )
                    }
                    BsbCountBadge(
                        count = if (SHOW_HOME_UNREAD_BADGES) state.unreadNotificationCount else 0,
                        borderColor = Color.White,
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(Dimension.SIZE_36)
                        .clip(CircleShape)
                        .safeClickable(
                            enabled = !state.isLoggingOut,
                            role = Role.Button,
                            onClick = onLogoutClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = Bsb.Icon.sys.logoutHome),
                        contentDescription = stringResource(R.string.action_logout),
                        modifier = Modifier.size(Dimension.SIZE_28),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderCardSection(
    state: HomeDashboardState,
    onIntent: (HomeDashboardIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)
    ) {
        // Info Card Alert
        AnimatedVisibility(
            visible = state.isSecurityBannerVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val banners = remember {
                listOf(
                    Pair(R.string.label_home_info_1, R.string.label_home_info_message_1),
                    Pair(R.string.label_home_info_2, R.string.label_home_info_message_2),
                    Pair(R.string.label_home_info_3, R.string.label_home_info_message_3)
                )
            }
            val pagerState = rememberPagerState(
                initialPage = if (banners.isNotEmpty()) {
                    (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % banners.size)
                } else 0,
                pageCount = { if (banners.isNotEmpty()) Int.MAX_VALUE else 0 }
            )

            LaunchedEffect(pagerState, banners.size) {
                if (banners.isNotEmpty()) {
                    while (true) {
                        delay(5000L)
                        if (!pagerState.isScrollInProgress) {
                            pagerState.animateScrollToPage(
                                page = pagerState.currentPage + 1,
                                animationSpec = tween(
                                    durationMillis = 800,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_56),
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (banners.size > 1) {
                    val activeIndex by remember(banners.size) {
                        derivedStateOf { pagerState.currentPage % banners.size }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        repeat(banners.size) { index ->
                            val isActive = index == activeIndex
                            val indicatorHeight by animateDpAsState(
                                targetValue = if (isActive) Dimension.SIZE_18 else Dimension.SIZE_6,
                                animationSpec = tween(durationMillis = 300),
                                label = "banner_indicator_height"
                            )
                            val indicatorColor by animateColorAsState(
                                targetValue = if (isActive) Color.White else Color.White.copy(alpha = 0.6f),
                                animationSpec = tween(durationMillis = 300),
                                label = "banner_indicator_color"
                            )
                            Box(
                                modifier = Modifier
                                    .width(Dimension.SIZE_6)
                                    .height(indicatorHeight)
                                    .clip(CircleShape)
                                    .background(indicatorColor)
                            )
                        }
                    }
                }

                VerticalPager(
                    state = pagerState,
                    userScrollEnabled = false,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) { page ->
                    val banner = banners[page % banners.size]
                    BsbAlertBanner(
                        title = stringResource(banner.first),
                        message = stringResource(banner.second),
                        onDismiss = { onIntent(HomeDashboardIntent.DismissSecurityBanner) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = Dimension.SIZE_2),
                        backgroundColor = Bsb.Color.Primitive.Secondary500,
                        closeIconSize = Dimension.SIZE_16
                    )
                }
            }
        }

        BsbSavingInfoCard(
            accountNumber = state.accountNumber,
            balance = state.balance,
            accountType = state.productName,
            variant = BsbSavingInfoCardVariant.BALANCE,
            balanceVisible = state.isBalanceVisible,
            isBalanceError = state.accountState is ScreenState.Error,
            isLoading = state.isBalanceLoading && state.accountNumber.isBlank(),
            onRetryBalanceClick = if (state.accountState is ScreenState.Error) {
                { onIntent(HomeDashboardIntent.ReloadAccount) }
            } else null,
            onCopyClick = { onIntent(HomeDashboardIntent.CopyAccountNumber(state.accountNumber)) },
            onBalanceVisibilityChange = { onIntent(HomeDashboardIntent.ToggleBalanceVisibility) },
            onOtherAccountsClick = { onIntent(HomeDashboardIntent.ViewOtherAccounts) },
            icons = BsbSavingInfoCardIcons(
                copy = com.bsb.newmobile.coreui.R.drawable.ic_copy,
                visible = com.bsb.newmobile.coreui.R.drawable.ic_visibility,
                hidden = com.bsb.newmobile.coreui.R.drawable.ic_visibility_off,
                arrowRight = com.bsb.newmobile.coreui.R.drawable.ic_arrow_forward
            ),
        )
    }
}

@Composable
private fun HomeMainMenuSection(
    menuItems: List<HomeDashboardMenuItem>,
    onMenuItemClick: (HomeDashboardMenuItem) -> Unit,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimension.SIZE_20),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)
        ) {
            Text(
                text = stringResource(R.string.title_main_menu),
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950
            )

            val rows = menuItems.chunked(4)
            for (row in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    for (item in row) {
                        HomeMenuItemCell(
                            item = item,
                            onClick = { onMenuItemClick(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeMenuItemCell(
    item: HomeDashboardMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimension.SIZE_12))
            .safeClickable(
                onClick = onClick
            )
            .padding(vertical = Dimension.SIZE_4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)
    ) {
        Image(
            painter = painterResource(id = item.iconRes),
            contentDescription = stringResource(id = item.titleRes),
            modifier = Modifier.size(Dimension.SIZE_56)
        )

        Text(
            text = stringResource(id = item.titleRes),
            style = Bsb.Font.BodyXS.Medium,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomePromoSection(
    promos: List<Promo>,
    onPromoClick: (Promo) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayPromos = promos.ifEmpty {
        listOf(
            Promo(
                id = "sample_promo",
                title = "",
                date = "",
                imageRes = R.drawable.sample_news_banner,
                description = ""
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { displayPromos.size })
    // Rasio gambar promo/berita
    val newsWidth = 1447f
    val newsHeight = 650f

    LaunchedEffect(pagerState, displayPromos.size) {
        if (displayPromos.size > 1) {
            while (true) {
                delay(5000)
                if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage((pagerState.currentPage + 1) % displayPromos.size)
                }
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = Dimension.SIZE_24),
        pageSpacing = Dimension.SIZE_12,
        modifier = modifier.fillMaxWidth()
    ) { page ->
        val promo = displayPromos[page]
        val imageRes = promo.imageRes ?: R.drawable.sample_news_banner

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(newsWidth / newsHeight)
                .clip(RoundedCornerShape(Dimension.SIZE_16))
                .safeClickable(
                    role = Role.Button,
                    onClick = { onPromoClick(promo) }
                )
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = promo.title,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun HomeHelpCenterSection(
    onContactCenterClick: () -> Unit,
    onEmailClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimension.SIZE_16),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_16),
        ) {
            Text(
                text = stringResource(R.string.title_help_center),
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_6))

            Text(
                text = stringResource(R.string.desc_help_center),
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral400
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_12))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BsbButton(
                    text = stringResource(R.string.action_contact_center),
                    onClick = onContactCenterClick,
                    variant = BsbButtonVariant.SECONDARY,
                    leadingIconRes = Bsb.Icon.sys.customerCare,
                    iconSize = Dimension.SIZE_20,
                    iconSpacing = Dimension.SIZE_8,
                    iconTint = Bsb.Color.Primitive.LegacyPrimary1,
                    shape = RoundedCornerShape(Dimension.SIZE_12),
                    minHeight = Dimension.SIZE_44,
                    contentPadding = PaddingValues(
                        horizontal = Dimension.SIZE_8,
                        vertical = Dimension.SIZE_10
                    ),
                    textStyle = Bsb.Font.BodyXS.Bold.copy(color = Bsb.Color.Text.Brand500),
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.weight(1f)
                )

                BsbButton(
                    text = stringResource(R.string.action_email_bsb),
                    onClick = onEmailClick,
                    variant = BsbButtonVariant.SECONDARY,
                    leadingIconRes = Bsb.Icon.sys.mail,
                    iconSize = Dimension.SIZE_20,
                    iconSpacing = Dimension.SIZE_8,
                    iconTint = Bsb.Color.Primitive.LegacyPrimary1,
                    shape = RoundedCornerShape(Dimension.SIZE_12),
                    minHeight = Dimension.SIZE_44,
                    contentPadding = PaddingValues(
                        horizontal = Dimension.SIZE_8,
                        vertical = Dimension.SIZE_10
                    ),
                    textStyle = Bsb.Font.BodyXS.Bold.copy(color = Bsb.Color.Text.Brand500),
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HomeDashboardBottomNavigationBar(
    selectedTab: HomeDashboardTab,
    onTabSelected: (HomeDashboardTab) -> Unit,
    onQrisClick: () -> Unit,
    modifier: Modifier = Modifier,
    messageUnreadCount: Int = 0
) {

    Box(
        modifier = modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = Dimension.SIZE_24,
                topEnd = Dimension.SIZE_24
            ),
            color = Color.White,
            shadowElevation = Dimension.SIZE_8
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_8),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val icons = Bsb.Icon.bottomNav
                BottomNavItem(
                    label = stringResource(R.string.menu_nav_beranda),
                    iconRes = if (selectedTab == HomeDashboardTab.BERANDA) icons.homeActive else icons.homeInactive,
                    isSelected = selectedTab == HomeDashboardTab.BERANDA,
                    onClick = { onTabSelected(HomeDashboardTab.BERANDA) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    label = stringResource(R.string.menu_nav_activity),
                    iconRes = if (selectedTab == HomeDashboardTab.AKTIFITAS) icons.activityActive else icons.activityInactive,
                    isSelected = selectedTab == HomeDashboardTab.AKTIFITAS,
                    onClick = { onTabSelected(HomeDashboardTab.AKTIFITAS) },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.weight(1f))

                BottomNavItem(
                    label = stringResource(R.string.menu_nav_messages),
                    iconRes = if (selectedTab == HomeDashboardTab.PESAN) icons.messageActive else icons.messageInactive,
                    isSelected = selectedTab == HomeDashboardTab.PESAN,
                    onClick = { onTabSelected(HomeDashboardTab.PESAN) },
                    modifier = Modifier.weight(1f),
                    badgeCount = messageUnreadCount
                )

                BottomNavItem(
                    label = stringResource(R.string.menu_nav_settings),
                    iconRes = if (selectedTab == HomeDashboardTab.PENGATURAN) icons.accountActive else icons.accountInactive,
                    isSelected = selectedTab == HomeDashboardTab.PENGATURAN,
                    onClick = { onTabSelected(HomeDashboardTab.PENGATURAN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Box(
            modifier = Modifier
                .offset(y = Dimension.SIZE_MINUS_36)
                .size(Dimension.SIZE_64)
                .background(Bsb.Color.Primitive.LegacyPrimary5, RoundedCornerShape(Dimension.SIZE_20))
                .padding(Dimension.SIZE_4)
                .clip(RoundedCornerShape(Dimension.SIZE_16))
                .background(Bsb.Color.BG.Brand500)
                .safeClickable(
                    role = Role.Button,
                    onClick = onQrisClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_qris),
                    contentDescription = stringResource(R.string.menu_nav_qris),
                    tint = Color.White,
                    modifier = Modifier.size(Dimension.SIZE_26)
                )
                Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                Icon(
                    painter = painterResource(id = R.drawable.ic_qris_label),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.height(Dimension.SIZE_10)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0
) {
    val tintColor = if (isSelected) Bsb.Color.Icons.Brand500 else Bsb.Color.Primitive.Neutral300

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimension.SIZE_12))
            .safeClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = Dimension.SIZE_4, vertical = Dimension.SIZE_6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
    ) {
        Box {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(Dimension.SIZE_24)
            )
            BsbCountBadge(
                count = badgeCount,
                borderColor = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = Dimension.SIZE_10, y = Dimension.SIZE_MINUS_6)
            )
        }
        Text(
            text = label,
            style = if (isSelected) Bsb.Font.BodyXS.Bold else Bsb.Font.BodyXS.Medium,
            color = tintColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852, showSystemUi = true)
@Composable
private fun HomeDashboardScreenPreview() {
    HomeDashboardScreen(
        state = HomeDashboardState(
            userName = "Robet Davis Chaniago jojojoj oakakaka owdkwod",
            accountNumber = "198887777",
            balance = "Rp1.245.000,00",
            accountType = HomeAccountType.SAVINGS,
            isBiometricSheetVisible = false,
        ),
        onIntent = {}
    )
}