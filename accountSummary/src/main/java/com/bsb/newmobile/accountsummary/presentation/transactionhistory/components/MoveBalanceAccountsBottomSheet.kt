package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.accountsummary.R
import com.bsb.newmobile.coreui.BsbSavingInfoCard
import com.bsb.newmobile.coreui.BsbSavingInfoCardVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.shared.domain.model.UserAccount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveBalanceAccountsBottomSheet(
    accounts: List<UserAccount>,
    selectedAccountNumber: String,
    isLoading: Boolean,
    onSelectAccount: (String) -> Unit,
    onCopyAccountNumber: (String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val destinationAccounts = remember(accounts, selectedAccountNumber) {
        if (selectedAccountNumber.isNotBlank()) {
            accounts.filter { it.accountNumber != selectedAccountNumber }
        } else {
            accounts.filter { !it.isPrimary }
        }
    }

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        showDragHandle = true,
        showCloseButton = true,
        title = null,
        onCloseClick = onDismissRequest,
        contentPadding = PaddingValues(
            start = Dimension.SIZE_24,
            end = Dimension.SIZE_24,
            bottom = Dimension.SIZE_32,
        ),
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.title_select_transfer_destination_account),
            style = Bsb.Font.BodyM.Bold,
            color = Bsb.Color.Text.Neutral950,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dimension.SIZE_16),
        )

        if (isLoading && destinationAccounts.isEmpty()) {
            BsbLoadingDialog()
        } else if (destinationAccounts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimension.SIZE_48),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.desc_empty_destination_account),
                    style = Bsb.Font.BodyS.Regular,
                    color = Bsb.Color.Text.Neutral400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
            ) {
                items(
                    items = destinationAccounts,
                    key = { it.accountNumber },
                ) { account ->
                    BsbSavingInfoCard(
                        accountNumber = account.accountNumber,
                        balance = account.formattedBalance,
                        variant = BsbSavingInfoCardVariant.SAVING,
                        accountType = account.productName.ifBlank { account.accountType },
                        accountLabel = stringResource(R.string.label_other_account_item),
                        selected = false,
                        isSelectable = account.isTransferable,
                        onCopyClick = { onCopyAccountNumber(account.accountNumber) },
                        onSelectAccountClick = { onSelectAccount(account.accountNumber) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun MoveBalanceAccountsBottomSheetPreview() {
    BsbTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        ) {
            Text(
                text = "Pilih Tujuan Rekening Transfer",
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950,
            )
            BsbSavingInfoCard(
                accountNumber = "1988877165",
                balance = "Rp 21.221.112,00",
                variant = BsbSavingInfoCardVariant.SAVING,
                accountType = "Tabungan",
                accountLabel = "Rekening Lain",
                selected = false,
            )
            BsbSavingInfoCard(
                accountNumber = "1988877154",
                balance = "Rp 3.000.000,00",
                variant = BsbSavingInfoCardVariant.SAVING,
                accountType = "Tabungan",
                accountLabel = "Rekening Lain",
                selected = false,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun MoveBalanceAccountsBottomSheetEmptyPreview() {
    BsbTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimension.SIZE_16),
        ) {
            Text(
                text = "Pilih Tujuan Rekening Transfer",
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950,
                modifier = Modifier.padding(bottom = Dimension.SIZE_16),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimension.SIZE_48),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Tidak ada rekening lain untuk tujuan transfer.",
                    style = Bsb.Font.BodyS.Regular,
                    color = Bsb.Color.Text.Neutral400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
