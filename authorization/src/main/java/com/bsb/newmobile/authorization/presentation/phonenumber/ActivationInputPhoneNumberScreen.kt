package com.bsb.newmobile.authorization.presentation.phonenumber

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.authorization.R as AuthorizationR

@Composable
fun ActivationInputPhoneNumberScreen(
    state: ActivationInputPhoneNumberState,
    onIntent: (ActivationInputPhoneNumberIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect()
    BsbLoadingDialog(isVisible = state.isLoading)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_login_account),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(ActivationInputPhoneNumberIntent.OnBackClick) },
            )
        },
        containerColor = Color.White,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_34)
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Text(
                text = stringResource(R.string.title_enter_phone_number),
                style = Bsb.Font.BodyM.Bold.copy(
                    fontWeight = FontWeight.W800,
                    fontSize = TextSize.SIZE_16,
                ),
                color = Bsb.Color.Text.Neutral950,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_4))

            Text(
                text = stringResource(R.string.subtitle_enter_phone_number),
                style = Bsb.Font.BodyS.Medium,
                color = Bsb.Color.Text.Neutral300,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            BsbInputField(
                value = state.phoneNumber,
                onValueChange = { onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange(it)) },
                placeholder = stringResource(R.string.placeholder_phone_number),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_phone),
                        contentDescription = null,
                        modifier = Modifier.size(Dimension.SIZE_24),
                        tint = if (state.isError) Bsb.Color.Icons.Danger500 else Color.Unspecified,
                    )
                },
                isError = state.isError,
                errorMessage = state.errorMessage
                    ?.takeIf { it.isNotBlank() }
                    ?: stringResource(AuthorizationR.string.error_general),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onIntent(ActivationInputPhoneNumberIntent.OnContinueClick) },
                ),
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_20))

            BsbButton(
                text = stringResource(R.string.action_continue),
                onClick = { onIntent(ActivationInputPhoneNumberIntent.OnContinueClick) },
                variant = BsbButtonVariant.PRIMARY,
                enabled = state.isContinueEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50),
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ActivationInputPhoneNumberScreenPreview() {
    BsbTheme {
        ActivationInputPhoneNumberScreen(
            state = ActivationInputPhoneNumberState(),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ActivationInputPhoneNumberScreenFilledPreview() {
    BsbTheme {
        ActivationInputPhoneNumberScreen(
            state = ActivationInputPhoneNumberState(phoneNumber = stringResource(AuthorizationR.string.sample_phone_number)),
            onIntent = {},
        )
    }
}
