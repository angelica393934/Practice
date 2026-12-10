package com.bsb.newmobile.membership.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.authorization.storage.RememberedUser
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.checkbox.BsbCheckbox
import com.bsb.newmobile.coreui.atom.image.BsbImage
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.atom.input.BsbPasswordInputField
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarPosition
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.membership.R
import com.bsb.newmobile.membership.presentation.common.onLongClick
import com.bsb.newmobile.membership.presentation.login.components.RememberedUserCard
import com.bsb.newmobile.coreui.R as CoreUiR

@Composable
fun LoginScreen(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onBiometricClick: () -> Unit = {},
    onPinAccessClick: () -> Unit = {},
    onLogoLongClick: (() -> Unit)? = null,
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    BsbLoadingDialog(isVisible = state.isLoading)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Bsb.Color.BG.Brand50),
    ) {
        // Background Image
        BsbImage(
            imageResId = Bsb.Background.Welcome,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
        ) {
            // Space below the logo that stays visible above the keyboard
            val keyboardInsets = WindowInsets.ime.exclude(WindowInsets.navigationBars)
            val keyboardHeight =
                with(LocalDensity.current) { keyboardInsets.getBottom(this).toDp() }
            val logoSectionHeight = Dimension.SIZE_16 + Dimension.SIZE_32 + Dimension.SIZE_16
            val cardMaxHeight = (maxHeight - logoSectionHeight - keyboardHeight).coerceAtLeast(0.dp)

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                // Bank Sumselbabel Logo
                Icon(
                    painter = painterResource(id = Bsb.Icon.sys.bsbLogoLong),
                    contentDescription = "Bank Sumselbabel Logo",
                    tint = Bsb.Color.Primitive.LegacyPrimary1,
                    modifier =
                        Modifier
                            .height(Dimension.SIZE_32)
                            .onLongClick(onLogoLongClick),
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                // Illustration Placeholder
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    BsbImage(
                        imageResId = Bsb.Illustration.Welcome,
                        contentDescription = "Welcome Illustration",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Bottom Sheet / Form Card Container
                // Lift only the card above the keyboard so the logo and illustration stay in place like a background,
                // capped so it never goes past the logo (content scrolls instead)
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = cardMaxHeight)
                            .offset { IntOffset(0, -keyboardInsets.getBottom(this)) },
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = Bsb.Color.BG.LightFff,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(
                                    horizontal = Dimension.SIZE_24,
                                    vertical = Dimension.SIZE_24
                                )
                                .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Form Title
                        Text(
                            text = stringResource(id = R.string.login_title),
                            style = Bsb.Font.BodyXL.Bold,
                            color = Bsb.Color.Text.Neutral950,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_20))

                        // Remembered user card, or ID Pengguna Input when there is none
                        val rememberedUser = state.rememberedUser
                        if (rememberedUser != null) {
                            RememberedUserCard(
                                name = rememberedUser.name,
                                userId = rememberedUser.userId,
                                onClearClick = { onIntent(LoginIntent.OnClearRememberedUser) },
                                enabled = !state.isLoading,
                            )
                        } else {
                            BsbInputField(
                                value = state.userId,
                                onValueChange = { onIntent(LoginIntent.OnUserIdChange(it)) },
                                label = stringResource(id = R.string.login_user_id_label),
                                placeholder = stringResource(id = R.string.login_user_id_placeholder),
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = CoreUiR.drawable.ic_person),
                                        contentDescription = null,
                                        modifier = Modifier.size(Dimension.SIZE_24),
                                        tint = if (state.isUserIdEmptyError) Bsb.Color.Icons.Danger500 else Color.Unspecified,
                                    )
                                },
                                isError = state.isUserIdEmptyError,
                                errorMessage = stringResource(id = R.string.login_error_user_id_empty),
                                enabled = !state.isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                        // Kata Sandi Input
                        BsbPasswordInputField(
                            value = state.password,
                            onValueChange = { onIntent(LoginIntent.OnPasswordChange(it)) },
                            label = stringResource(id = R.string.login_password_label),
                            placeholder = stringResource(id = R.string.login_password_placeholder),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onIntent(LoginIntent.OnLoginClick) },
                            ),
                            isError = state.isPasswordEmptyError,
                            errorMessage = stringResource(id = R.string.login_error_password_empty),
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (state.isCredentialError) {
                            val errorMessage = (state.loginState as? ScreenState.Error)?.message
                                ?.takeIf { it.isNotBlank() }
                                ?: stringResource(id = R.string.login_error_invalid_credentials)
                            Spacer(modifier = Modifier.height(Dimension.SIZE_4))
                            Text(
                                text = errorMessage,
                                style = Bsb.Font.BodyXXS.Medium,
                                color = Bsb.Color.Text.Danger500,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                        // Remember ID Pengguna Checkbox
                        BsbCheckbox(
                            checked = state.rememberUserId,
                            onCheckedChange = { onIntent(LoginIntent.OnRememberUserIdChange(it)) },
                            text = stringResource(id = R.string.login_remember_user_id),
                            textStyle = Bsb.Font.BodyXS.Bold.copy(color = Bsb.Color.Text.Neutral900),
                            enabled = !state.isLoading,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_20))

                        // Buttons Row: Masuk Button + Biometric Fingerprint Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BsbButton(
                                text = stringResource(id = R.string.login_button_masuk),
                                onClick = { onIntent(LoginIntent.OnLoginClick) },
                                variant = BsbButtonVariant.PRIMARY,
                                enabled = state.isLoginEnabled,
                                modifier = Modifier.weight(1f),
                            )

                            if (state.isBiometricActive) {
                                IconButton(
                                    onClick = onBiometricClick,
                                    modifier = Modifier.size(Dimension.SIZE_48),
                                    colors =
                                        IconButtonDefaults.iconButtonColors(
                                            containerColor = Bsb.Color.Primitive.Secondary500,
                                            contentColor = Color.White,
                                        ),
                                ) {
                                    BsbImage(
                                        imageResId = Bsb.Icon.sys.biometric,
                                        contentDescription = "Biometric Login",
                                        modifier = Modifier.size(Dimension.SIZE_24),
                                    )
                                }
                            }
                        }

                        if (state.isLoginPinActive) {
                            Spacer(modifier = Modifier.height(Dimension.SIZE_20))

                            // Masuk dengan PIN Akses Link
                            Text(
                                text = stringResource(id = R.string.login_pin_access_link),
                                style = Bsb.Font.BodyS.Bold,
                                color = Bsb.Color.Text.Brand500,
                                textAlign = TextAlign.Center,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .safeClickable { onPinAccessClick() },
                            )
                        }
                    }
                }
            }
        }

        BsbSnackbarHost(
            hostState = snackbarHostState,
            variant = BsbSnackbarVariant.SUCCESS,
            position = BsbSnackbarPosition.TOP,
        )
    }
}

@Preview
@Composable
private fun LoginScreenPreview() {
    BsbTheme {
        LoginScreen(
            state = LoginState(isBiometricActive = true, isLoginPinActive = true),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun LoginScreenRememberedUserPreview() {
    BsbTheme {
        LoginScreen(
            state = LoginState(
                userId = "Robet123",
                rememberUserId = true,
                rememberedUser = RememberedUser("Robet123", "Robet Davis Chaniago"),
                isBiometricActive = true,
                isLoginPinActive = true,
            ),
            onIntent = {},
        )
    }
}
