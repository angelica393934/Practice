package com.bsb.newmobile.membership.presentation.createpassword

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.BsbValidationRule
import com.bsb.newmobile.coreui.BsbValidationRules
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.atom.input.BsbPasswordInputField
import com.bsb.newmobile.coreui.atom.spacer.Spacer
import com.bsb.newmobile.coreui.molecule.bottomsheet.confirmation.CancelActivationBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.membership.R

private const val MAX_PASSWORD_LENGTH = 15

@Composable
fun CreatePasswordScreen(
    state: CreatePasswordState,
    onIntent: (CreatePasswordIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    CommonUtils.TransparentStatusBarEffect()
    BsbLoadingDialog(isVisible = state.isLoading)

    BackHandler { onIntent(CreatePasswordIntent.OnBackClick) }

    if (state.isCancelActivationSheetVisible) {
        CancelActivationBottomSheet(
            onDismissRequest = { onIntent(CreatePasswordIntent.OnCancelActivationDismiss) },
            onConfirmClick = { onIntent(CreatePasswordIntent.OnCancelActivationConfirm) },
        )
    }

    val ruleLength = stringResource(R.string.label_rule_length)
    val ruleSymbol = stringResource(R.string.label_rule_symbol)
    val ruleUpperLowerCase = stringResource(R.string.label_rule_upper_lower_case)
    val ruleNoSpace = stringResource(R.string.label_rule_no_space)
    val ruleIncludeNumber = stringResource(R.string.label_rule_include_number)

    // Order matches the 2-column design: left column first, then right column per row
    val passwordRules =
        remember(ruleLength, ruleSymbol, ruleUpperLowerCase, ruleNoSpace, ruleIncludeNumber) {
        listOf(
            BsbValidationRule(
                text = ruleLength,
                condition = { it.length in 8..MAX_PASSWORD_LENGTH }
            ),
            BsbValidationRule(
                text = ruleSymbol,
                condition = { it.any { char -> !char.isLetterOrDigit() && !char.isWhitespace() } }
            ),
            BsbValidationRule(
                text = ruleUpperLowerCase,
                condition = { it.any { char -> char.isUpperCase() } && it.any { char -> char.isLowerCase() } }
            ),
            BsbValidationRule(
                text = ruleNoSpace,
                condition = { it.none { char -> char.isWhitespace() } }
            ),
            BsbValidationRule(
                text = ruleIncludeNumber,
                condition = { it.any { char -> char.isDigit() } }
            )
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_create_password),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(CreatePasswordIntent.OnBackClick) },
            )
        },
        containerColor = Color.White,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_24),
        ) {
            Text(
                text = stringResource(R.string.title_create_new_password),
                style = Bsb.Font.BodyM.Bold.copy(
                    fontWeight = FontWeight.W800,
                    fontSize = TextSize.SIZE_16,
                ),
                color = Bsb.Color.Text.Neutral950,
            )

            Spacer(height = Dimension.SIZE_8)

            Text(
                text = stringResource(R.string.message_create_password_subtitle),
                style = Bsb.Font.BodyS.Medium,
                color = Bsb.Color.Text.Others500,
            )

            Spacer(height = Dimension.SIZE_24)

            BsbInputField(
                value = state.userId,
                onValueChange = {},
                label = stringResource(R.string.label_user_id),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_account_id),
                        contentDescription = null,
                        modifier = Modifier.size(Dimension.SIZE_24),
                        tint = Color.Unspecified,
                    )
                },
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(height = Dimension.SIZE_16)

            BsbPasswordInputField(
                value = state.password,
                onValueChange = {
                    onIntent(
                        CreatePasswordIntent.OnPasswordChange(
                            it.take(
                                MAX_PASSWORD_LENGTH
                            )
                        )
                    )
                },
                label = stringResource(R.string.label_new_password),
                placeholder = stringResource(R.string.hint_new_password),
                isError = state.isPasswordError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                ),
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(height = Dimension.SIZE_16)

            BsbValidationRules(
                value = state.password,
                title = stringResource(R.string.title_password_rules),
                rules = passwordRules,
                onAllValid = { onIntent(CreatePasswordIntent.OnRulesValidityChange(it)) },
                gridCount = 2,
                showErrors = state.isSubmitAttempted,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(height = Dimension.SIZE_8)

            BsbPasswordInputField(
                value = state.confirmPassword,
                onValueChange = {
                    onIntent(
                        CreatePasswordIntent.OnConfirmPasswordChange(
                            it.take(
                                MAX_PASSWORD_LENGTH
                            )
                        )
                    )
                },
                label = stringResource(R.string.label_confirm_new_password),
                placeholder = stringResource(R.string.hint_confirm_new_password),
                isError = state.isConfirmPasswordError,
                errorMessage = if (state.isConfirmPasswordMismatch) {
                    stringResource(R.string.error_password_not_match)
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onIntent(CreatePasswordIntent.OnContinueClick) }
                ),
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(height = Dimension.SIZE_32)

            BsbButton(
                text = stringResource(R.string.action_continue),
                onClick = { onIntent(CreatePasswordIntent.OnContinueClick) },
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
private fun CreatePasswordScreenDefaultPreview() {
    BsbTheme {
        CreatePasswordScreen(
            state = CreatePasswordState(userId = stringResource(R.string.sample_user_id)),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreatePasswordScreenFilledPreview() {
    val samplePassword = stringResource(R.string.sample_password)
    BsbTheme {
        CreatePasswordScreen(
            state = CreatePasswordState(
                userId = stringResource(R.string.sample_user_id),
                password = samplePassword,
                confirmPassword = samplePassword,
                isRulesValid = true,
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreatePasswordScreenSubmittedEmptyPreview() {
    BsbTheme {
        CreatePasswordScreen(
            state = CreatePasswordState(
                userId = stringResource(R.string.sample_user_id),
                isSubmitAttempted = true,
            ),
            onIntent = {},
        )
    }
}
