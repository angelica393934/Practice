package com.bsb.newmobile.transfer.presentation.recipient

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.BsbErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.coreui.R as CoreUiR

@Composable
fun InputRecipientScreenRoute(
    onNavigateBack: () -> Unit,
    onNavigateToTransferDetail: (String?) -> Unit,
    onNavigateToChooseBank: () -> Unit = {},
    viewModel: InputRecipientViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is InputRecipientEffect.NavigateBack -> onNavigateBack()
                is InputRecipientEffect.NavigateToTransferDetail -> onNavigateToTransferDetail(
                    effect.alias
                )
                is InputRecipientEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    InputRecipientScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onNavigateToChooseBank = onNavigateToChooseBank,
    )

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(InputRecipientIntent.DismissGeneralError) },
        )
    }
}

@Composable
fun InputRecipientScreen(
    state: InputRecipientState,
    onIntent: (InputRecipientIntent) -> Unit,
    onNavigateToChooseBank: () -> Unit = {},
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    CommonUtils.TransparentStatusBarEffect()

    BsbLoadingDialog(isVisible = state.isLoading)

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_transfer_new_recipient),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(InputRecipientIntent.ClickBack) },
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimension.SIZE_12)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.08f)
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .navigationBarsPadding()
                        .padding(
                            top = Dimension.SIZE_16,
                            start = Dimension.SIZE_24,
                            bottom = Dimension.SIZE_16,
                            end = Dimension.SIZE_24
                        )
                ) {
                    val isEnable = state.isFormValid && !state.isLoading
                    BsbButton(
                        text = stringResource(R.string.action_check_account),
                        variant = BsbButtonVariant.PRIMARY,
                        enabled = isEnable,
                        trailingIconRes = CoreUiR.drawable.ic_arrow_forward,
                        onClick = { onIntent(InputRecipientIntent.CheckAccount) },
                        iconTint = if (isEnable) Bsb.Color.Icons.NeutralFff else Bsb.Color.Icons.Neutral400,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimension.SIZE_50),
                    )
                }
            }
        },
        containerColor = Color.White,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_20)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimension.SIZE_20),
                color = Color.White,
                border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimension.SIZE_16)
                ) {
                    // Bank Section
                    Text(
                        text = stringResource(R.string.label_destination_bank),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(Dimension.SIZE_50)
                                .background(Bsb.Color.BG.Light50, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_bank_icon_bsb),
                                contentDescription = state.selectedBank?.bankName,
                                modifier = Modifier.size(Dimension.SIZE_50),
                            )
                        }

                        Spacer(modifier = Modifier.width(Dimension.SIZE_12))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.selectedBank?.bankName.orEmpty(),
                                style = Bsb.Font.BodyS.Medium,
                                color = Bsb.Color.Text.Neutral950,
                            )
                            Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                            Text(
                                text = stringResource(R.string.label_free_transfer_fee),
                                style = Bsb.Font.BodyXXS.Medium,
                                color = Bsb.Color.Text.Success600,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Dimension.SIZE_100))
                                .background(Bsb.Color.BG.Brand100)
                                .safeClickable { onNavigateToChooseBank() }
                                .padding(
                                    horizontal = Dimension.SIZE_20,
                                    vertical = Dimension.SIZE_12
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.action_change),
                                style = Bsb.Font.BodyXS.Bold,
                                color = Bsb.Color.Primitive.LegacyPrimary3,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                    HorizontalDivider(
                        color = Bsb.Color.Border.Light100,
                        thickness = Dimension.SIZE_1,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                    // Account Number Section
                    Text(
                        text = stringResource(R.string.label_account_number),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    BsbInputField(
                        value = state.accountNumber,
                        onValueChange = { newAccount ->
                            onIntent(InputRecipientIntent.UpdateAccountNumber(newAccount))
                        },
                        placeholder = stringResource(R.string.hint_enter_account_number),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(Dimension.SIZE_100),
                        contentPadding = PaddingValues(
                            horizontal = Dimension.SIZE_20,
                            vertical = Dimension.SIZE_14
                        ),
                        textStyle = Bsb.Font.BodyM.Bold.copy(color = Bsb.Color.Text.Neutral950),
                        focusRequester = focusRequester,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    // Recipient Detail Bottom Sheet
    if (state.isBottomSheetVisible) {
        RecipientDetailBottomSheet(
            inquiry = state.inquiryResult,
            isSaveRecipientChecked = state.isSaveRecipientChecked,
            aliasName = state.aliasName,
            aliasErrorMessage = state.aliasErrorMessage,
            onToggleSaveRecipient = { isChecked ->
                onIntent(InputRecipientIntent.ToggleSaveRecipient(isChecked))
            },
            onAliasNameChange = { alias ->
                onIntent(InputRecipientIntent.UpdateAliasName(alias))
            },
            onConfirm = { onIntent(InputRecipientIntent.ConfirmRecipient) },
            onDismiss = { onIntent(InputRecipientIntent.DismissBottomSheet) },
        )
    }

    state.transferErrorBottomSheetMessage?.let { errorMessage ->
        BsbErrorBottomSheet(
            title = stringResource(R.string.title_transfer_cannot_be_processed),
            description = errorMessage,
            illustrationRes = Bsb.Illustration.TransferError,
            primaryButtonText = stringResource(R.string.action_ok),
            onDismissRequest = { onIntent(InputRecipientIntent.DismissTransferErrorBottomSheet) },
        )
    }
}

@Preview(name = "Input Recipient Screen", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun InputRecipientScreenPreview() {
    InputRecipientScreen(
        state = InputRecipientState(),
        onIntent = {},
        onNavigateToChooseBank = {},
    )
}
