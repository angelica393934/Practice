package com.bsb.newmobile.membership.presentation.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.Dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.authorization.presentation.components.BiometricActivationErrorSnackbarHost
import com.bsb.newmobile.authorization.presentation.components.BiometricCancelActivationBottomSheet
import com.bsb.newmobile.authorization.presentation.components.BiometricNotSupportedBottomSheet
import com.bsb.newmobile.authorization.presentation.components.BiometricSuccessBottomSheet
import com.bsb.newmobile.authorization.presentation.components.biometricActivationFailedMessage
import com.bsb.newmobile.authorization.presentation.components.rememberBiometricActivationPrompt
import com.bsb.newmobile.authorization.presentation.components.rememberBiometricEnrollmentCheck
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.core.utils.CommonUtils.showToast
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.switchs.BsbSwitch
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.membership.R
import com.bsb.newmobile.membership.presentation.profile.components.ProfileHeaderCard
import kotlinx.coroutines.launch
import com.bsb.newmobile.coreui.R as CoreUiR

@Composable
fun ProfileRoute(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
    onNavigateToLogout: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToMenu: ((ProfileMenuType) -> Unit)? = null,
    onNavigateToBiometricTnc: () -> Unit = {},
    isBiometricTncAccepted: Boolean = false,
    onBiometricTncResultHandled: () -> Unit = {},
    bottomContentPadding: Dp = Dimension.SIZE_0,
    profileSource: ProfileSource? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(profileSource) {
        when {
            profileSource != null -> viewModel.onIntent(ProfileIntent.SyncProfile(profileSource))
            // Re-entering the tab must not fetch again, only the first time without a host
            state.profileState is ScreenState.Default -> viewModel.onIntent(ProfileIntent.LoadData)
        }
    }
    val context = LocalContext.current
    val appVersion = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }

    var showBiometricCancelSheet by remember { mutableStateOf(false) }
    var showBiometricNotSupportedSheet by remember { mutableStateOf(false) }
    val biometricErrorSnackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val biometricFailedMessage = biometricActivationFailedMessage()

    val showBiometricActivationPrompt = rememberBiometricActivationPrompt(
        onSuccess = {
            viewModel.onIntent(ProfileIntent.ActivateBiometric)
            onBiometricTncResultHandled()
        },
        onCancel = { showBiometricCancelSheet = true },
        onFailure = { message ->
            coroutineScope.launch {
                biometricErrorSnackbarHostState.showSnackbar(message)
            }
        },
        onDismiss = onBiometricTncResultHandled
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

    LaunchedEffect(isBiometricTncAccepted) {
        if (isBiometricTncAccepted) {
            showBiometricActivationPrompt()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileEffect.NavigateToEditProfile -> {
                    onNavigateToEditProfile()
                }

                is ProfileEffect.NavigateToMenu -> {
                    // TODO Replace toast fallback once each menu destination is available
                    onNavigateToMenu?.invoke(effect.item)
                        ?: showToast(context, context.applicationContext.getString(effect.item.title))
                }

                ProfileEffect.NavigateToBiometricTnc -> {
                    checkBiometricEnrollment()
                }

                ProfileEffect.NavigateToLogout -> {
                    onNavigateToLogout()
                }

                ProfileEffect.ShowBiometricActivationFailed -> {
                    coroutineScope.launch { biometricErrorSnackbarHostState.showSnackbar(biometricFailedMessage) }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ProfileScreen(
            state = state,
            appVersion = appVersion,
            onIntent = viewModel::onIntent,
            bottomContentPadding = bottomContentPadding
        )

        BiometricActivationErrorSnackbarHost(
            hostState = biometricErrorSnackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16),
        )
    }

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(ProfileIntent.DismissGeneralError) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileState,
    appVersion: String,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = Dimension.SIZE_0
) {

    BsbLoadingDialog(isVisible = state.isUpdatingBiometric)

    if (state.isBiometricSuccessSheetVisible) {
        BiometricSuccessBottomSheet(
            onDismissRequest = { onIntent(ProfileIntent.DismissBiometricSuccessSheet) },
            onExploreClick = { onIntent(ProfileIntent.DismissBiometricSuccessSheet) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Bsb.Color.BG.Light50)
            .verticalScroll(rememberScrollState())
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = CoreUiR.drawable.bg_top_home),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_130)
                    .clip(
                        RoundedCornerShape(
                            bottomStart = Dimension.SIZE_40,
                            bottomEnd = Dimension.SIZE_40
                        )
                    ),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = Dimension.SIZE_14),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.NeutralFff,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                ProfileHeaderCard(
                    name = state.name,
                    phoneNumber = state.phoneNumber,
                    photoUrl = state.photoUrl,
                    onEditClick = { onIntent(ProfileIntent.EditProfile) },
                    modifier = Modifier.padding(horizontal = Dimension.SIZE_24)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_24)
        ) {
            listOf(
                R.string.profile_section_account_preference to state.accountMenus,
                R.string.profile_section_security to state.securityMenus,
                R.string.profile_section_info_and_help to state.infoAndHelpMenus
            ).forEach { (sectionTitle, menus) ->
                Spacer(modifier = Modifier.height(Dimension.SIZE_20))

                ProfileMenuSection(
                    title = stringResource(sectionTitle),
                    menus = menus,
                    isBiometricEnabled = state.isBiometricEnabled,
                    onIntent = onIntent
                )
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_20))

            ProfileMenuItemCard(
                title = stringResource(R.string.profile_menu_logout),
                iconRes = Bsb.Icon.sys.logoutNew,
                iconBgColor = Bsb.Color.State.Danger50,
                iconTint = Bsb.Color.Icons.Danger500,
                titleColor = Bsb.Color.Text.Danger500,
                showTrailingChevron = false,
                onClick = { onIntent(ProfileIntent.Logout) }
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_24))

            Text(
                text = stringResource(R.string.profile_app_version, appVersion),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Brand500,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_24 + bottomContentPadding))
        }
    }
}

@Composable
private fun ProfileMenuSection(
    title: String,
    menus: List<ProfileMenuType>,
    isBiometricEnabled: Boolean,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_10)
    ) {
        Text(
            text = title,
            style = Bsb.Font.BodyS.Medium,
            color = Bsb.Color.Primitive.LegacyGray666
        )

        menus.forEach { item ->
            val isBiometric = item is ProfileMenuType.Biometric
            val isBiometricActive = isBiometric && isBiometricEnabled

            val (iconBgColor, iconTint) = when (item) {
                is ProfileMenuType.Email,
                is ProfileMenuType.SourceAccount,
                is ProfileMenuType.Language -> Bsb.Color.BG.Brand50 to Bsb.Color.Icons.Brand500

                is ProfileMenuType.ChangePassword,
                is ProfileMenuType.Biometric,
                is ProfileMenuType.ChangeAccessLogin,
                is ProfileMenuType.ChangeMpin -> Bsb.Color.Primitive.Secondary50 to Bsb.Color.Primitive.Secondary500

                is ProfileMenuType.Faq,
                is ProfileMenuType.TermAndCondition,
                is ProfileMenuType.AboutUs,
                is ProfileMenuType.AtmLocation,
                is ProfileMenuType.HelpCenter -> Bsb.Color.State.Success50 to Bsb.Color.Icons.Success600
            }

            ProfileMenuItemCard(
                title = stringResource(
                    if (isBiometricActive) R.string.profile_menu_biometric_active else item.title
                ),
                description = if (isBiometricActive) {
                    stringResource(R.string.profile_menu_biometric_description)
                } else {
                    null
                },
                iconRes = item.iconRes,
                iconBgColor = iconBgColor,
                iconTint = iconTint,
                showTrailingChevron = !isBiometric,
                onClick = if (isBiometric) {
                    { onIntent(ProfileIntent.ToggleBiometric(!isBiometricEnabled)) }
                } else {
                    { onIntent(ProfileIntent.ClickMenuItem(item)) }
                },
                trailingContent = if (isBiometric) {
                    {
                        BsbSwitch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { onIntent(ProfileIntent.ToggleBiometric(it)) },
                            width = Dimension.SIZE_40,
                            height = Dimension.SIZE_24,
                            thumbSize = Dimension.SIZE_18,
                            thumbPadding = Dimension.SIZE_3
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
private fun ProfileMenuItemCard(
    title: String,
    @DrawableRes iconRes: Int,
    iconBgColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    description: String? = null,
    titleColor: Color = Bsb.Color.Text.Neutral950,
    showTrailingChevron: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(Dimension.SIZE_16)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Bsb.Color.BG.LightFff)
            .border(width = Dimension.SIZE_1, color = Bsb.Color.Border.Light100, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.safeClickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_14),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_40)
                .clip(CircleShape)
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(Dimension.SIZE_20)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_2)
        ) {
            Text(
                text = title,
                style = Bsb.Font.BodyS.Medium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            description?.let {
                Text(
                    text = it,
                    style = Bsb.Font.BodyXXS.Medium,
                    color = Bsb.Color.Text.Neutral400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        when {
            trailingContent != null -> trailingContent()
            showTrailingChevron -> {
                Icon(
                    painter = painterResource(id = Bsb.Icon.sys.chevronRightNew),
                    contentDescription = null,
                    tint = Bsb.Color.Primitive.LegacyGray666,
                    modifier = Modifier.size(Dimension.SIZE_20)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 1200)
@Composable
private fun ProfileScreenPreview() {
    BsbTheme {
        ProfileScreen(
            state = ProfileState(
                name = stringResource(R.string.preview_profile_name),
                phoneNumber = stringResource(R.string.preview_profile_phone_number)
            ),
            appVersion = "3.16.0",
            onIntent = {}
        )
    }
}