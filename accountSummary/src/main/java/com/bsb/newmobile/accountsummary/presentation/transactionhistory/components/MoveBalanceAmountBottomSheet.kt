package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.accountsummary.R
import com.bsb.newmobile.coreui.BsbSavingInfoCardMask
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.input.BsbPriceInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.coreui.R as coreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveBalanceAmountBottomSheet(
    sourceAccount: UserAccount?,
    destinationAccount: UserAccount?,
    onConfirmTransfer: (String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    if (destinationAccount == null) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountInput by remember { mutableStateOf("") }
    var amountErrorMessage by remember { mutableStateOf<String?>(null) }
    var isAmountError by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    val colors = Bsb.Color.baseColor

    LaunchedEffect(isLoading) {
        if (!isLoading) {
            isSubmitting = false
        }
    }

    BsbLoadingDialog(isVisible = isLoading)

    val accountLabel = if (destinationAccount.isPrimary) {
        stringResource(R.string.label_primary_account)
    } else {
        stringResource(R.string.label_other_account_item)
    }

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismissRequest,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.title_destination_account),
                style = Bsb.Font.heading3,
                color = colors.gray950,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_12))

            BsbSavingInfoCardMask(
                accountLabel = accountLabel,
                balance = destinationAccount.formattedBalance,
                accountNumber = destinationAccount.accountNumber,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_24))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = Dimension.SIZE_1,
                color = Bsb.Color.baseColor.gray200
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_24))

            BsbPriceInputField(
                value = amountInput,
                onValueChange = { input ->
                    amountInput = input
                    if (isAmountError && input.isNotBlank() && input != "0") {
                        isAmountError = false
                    }
                    val amountLong = input.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    val sourceBalanceLong = sourceAccount?.balance?.toLong() ?: 0L
                    if (amountLong > sourceBalanceLong && amountLong <= 50_000_000L) {
                        amountErrorMessage = "Saldo pada Rekening Sumber Anda tidak mencukupi"
                    } else {
                        amountErrorMessage = null
                    }
                },
                label = stringResource(coreUiR.string.label_input_transfer),
                emphasizeLabel = true,
                isError = isAmountError || amountErrorMessage != null,
                errorMessage = amountErrorMessage ?: stringResource(R.string.error_amount_required),
            )

            // TODO Temporary hide limit transfer quota
//            Text(
//                text = stringResource(R.string.label_remaining_transfer_quota),
//                style = Bsb.Font.caption1,
//                color = colors.gray400,
//            )
//
//            Spacer(modifier = Modifier.height(Dimension.SIZE_4))

            // TODO Temporary hide limit transfer
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = stringResource(com.bsb.newmobile.transfer.R.string.label_remaining_limit_transfer),
//                    style = Bsb.Font.caption2,
//                    color = Bsb.Color.baseColor.gray300
//                )
//
//                val annotatedLimitText = buildAnnotatedString {
//                    withStyle(
//                        SpanStyle(
//                            color = Bsb.Color.baseColor.gray300,
//                        )
//                    ) {
//                        append("Rp100,000,000")
//                    }
//                    withStyle(
//                        SpanStyle(
//                            color = Bsb.Color.baseColor.gray200,
//                            fontSize = TextSize.SIZE_8,
//                            baselineShift = BaselineShift(0.35f),
//                        )
//                    ) {
//                        append("00")
//                    }
//                }
//
//                Text(
//                    text = annotatedLimitText,
//                    style = Bsb.Font.caption2,
//                )
//            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_24))

            BsbButton(
                text = stringResource(R.string.action_continue),
                onClick = {
                    if (isSubmitting || isLoading) return@BsbButton
                    val amountLong = amountInput.toLongOrNull() ?: 0L
                    val sourceBalanceLong = sourceAccount?.balance?.toLong() ?: 0L
                    if (amountInput.isBlank() || amountInput == "0") {
                        isAmountError = true
                    } else if (amountLong > sourceBalanceLong && amountLong <= 50_000_000L) {
                        amountErrorMessage = "Saldo pada Rekening Sumber Anda tidak mencukupi"
                    } else if (amountLong in 10_000L..50_000_000L) {
                        isSubmitting = true
                        onConfirmTransfer(amountInput)
                    }
                },
                variant = BsbButtonVariant.PRIMARY,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && !isSubmitting,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun MoveBalanceAmountBottomSheetPreview() {
    BsbTheme {
        MoveBalanceAmountBottomSheet(
            sourceAccount = UserAccount(
                accountNumber = "19872******",
                accountType = "TABUNGAN",
                productName = "Tabungan",
                balance = 10000000.0,
                formattedBalance = "Rp 10,000,000.00",
                isPrimary = true,
                ownerName = "User Test",
            ),
            destinationAccount = UserAccount(
                accountNumber = "19872******",
                accountType = "TABUNGAN",
                productName = "Tabungan",
                formattedBalance = "Rp 1,245,000.00",
                isPrimary = false,
                ownerName = "User Test",
            ),
            onConfirmTransfer = {},
            onDismissRequest = {},
        )
    }
}
