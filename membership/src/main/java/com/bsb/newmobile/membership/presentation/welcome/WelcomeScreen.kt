package com.bsb.newmobile.membership.presentation.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.image.BsbImage
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.membership.R
import com.bsb.newmobile.membership.presentation.common.onLongClick

@Composable
fun WelcomeScreen(
    state: WelcomeState,
    onIntent: (WelcomeIntent) -> Unit,
    modifier: Modifier = Modifier,
    onBiometricClick: () -> Unit = {},
    onLogoLongClick: (() -> Unit)? = null,
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    val annotatedTitle = buildAnnotatedString {
        withStyle(SpanStyle(color = Bsb.Color.Primitive.LegacyPrimary1)) {
            append(stringResource(id = R.string.welcome_title_part1))
            append(" ")
        }
        withStyle(SpanStyle(color = Bsb.Color.Primitive.Secondary500)) {
            append(stringResource(id = R.string.welcome_title_highlight))
        }
        withStyle(SpanStyle(color = Bsb.Color.Primitive.LegacyPrimary1)) {
            append(stringResource(id = R.string.welcome_title_part2))
        }
    }

    BsbLoadingDialog(isVisible = state.isBiometricLoginLoading)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Bsb.Color.BG.Brand50),
    ) {
        BsbImage(
            imageResId = Bsb.Background.Welcome,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(Dimension.SIZE_24),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Content scrolls when it doesn't fit (small screens / large font scale) so the buttons below stay visible
            BoxWithConstraints(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = maxHeight),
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
                                .height(Dimension.SIZE_40)
                                .onLongClick(onLogoLongClick),
                    )

                    Spacer(modifier = Modifier.weight(2f))

                    // Illustration Placeholder
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        BsbImage(
                            imageResId = Bsb.Illustration.Welcome,
                            contentDescription = "Welcome Illustration",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                    // Title text with styled AnnotatedString
                    Text(
                        text = annotatedTitle,
                        style = Bsb.Font.Heading6.Bold,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_24))

            // Mulai / Masuk Button + Biometric Fingerprint Button
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
            ) {
                BsbButton(
                    text =
                        stringResource(
                            id = if (state.isActivated) R.string.login_button_masuk else R.string.welcome_button_start,
                        ),
                    onClick = { onIntent(WelcomeIntent.OnStartClick) },
                    variant = BsbButtonVariant.PRIMARY,
                    modifier = Modifier.weight(1f),
                )

                if (state.isBiometricActive) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxHeight()
                                .aspectRatio(4f / 3f, matchHeightConstraintsFirst = true)
                                .clip(RoundedCornerShape(Dimension.SIZE_100))
                                .background(Bsb.Color.Primitive.Secondary500)
                                .safeClickable(role = Role.Button, onClick = onBiometricClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        BsbImage(
                            imageResId = Bsb.Icon.sys.biometric,
                            contentDescription = "Biometric Login",
                            modifier = Modifier.size(Dimension.SIZE_24),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))
        }
    }
}

@Preview
@Composable
private fun WelcomeScreenPreview() {
    BsbTheme {
        WelcomeScreen(
            state = WelcomeState(isActivated = true, isBiometricActive = true),
            onIntent = {},
        )
    }
}

@Preview(name = "Small device, large font", widthDp = 320, heightDp = 568, fontScale = 2f)
@Composable
private fun WelcomeScreenSmallLargeFontPreview() {
    BsbTheme {
        WelcomeScreen(
            state = WelcomeState(isActivated = true, isBiometricActive = true),
            onIntent = {},
        )
    }
}
