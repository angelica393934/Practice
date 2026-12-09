package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
fun UserAccountsBottomSheet(
    accounts: List<UserAccount>,
    isLoading: Boolean,
    onSelectAccount: (String) -> Unit,
    onCopyAccountNumber: (String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    selectedAccountNumber: String = "",
    title: String? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        showDragHandle = true,
        showCloseButton = true,
        title = null,
        onCloseClick = onDismissRequest,
        contentPadding = PaddingValues(
            start = Dimension.SIZE_24,
            top = Dimension.SIZE_24,
            end = Dimension.SIZE_24,
            bottom = Dimension.SIZE_32,
        ),
        modifier = modifier,
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = Bsb.Font.heading3,
                color = Bsb.Color.baseColor.gray950,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimension.SIZE_16),
            )
        }

        if (isLoading && accounts.isEmpty()) {
            BsbLoadingDialog()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
            ) {
                items(
                    items = accounts,
                    key = { it.accountNumber },
                ) { account ->
                    val isSelected = if (selectedAccountNumber.isNotBlank()) {
                        account.accountNumber == selectedAccountNumber
                    } else {
                        account.isPrimary
                    }
                    val label = if (account.isPrimary) {
                        stringResource(R.string.label_primary_account)
                    } else {
                        stringResource(R.string.label_other_saving)
                    }

                    BsbSavingInfoCard(
                        accountNumber = account.accountNumber,
                        balance = account.formattedBalance,
                        variant = BsbSavingInfoCardVariant.SAVING,
                        accountType = account.productName.ifBlank { account.accountType },
                        accountLabel = label,
                        selected = isSelected,
                        isSelectable = account.isTransferable,
                        onCopyClick = { onCopyAccountNumber(account.accountNumber) },
                        onSelectAccountClick = { onSelectAccount(account.accountNumber) },
                    )
                }

                // Remaining accounts are still loading below the primary account
                if (isLoading) {
                    item(key = "accounts_loading") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(Dimension.SIZE_32),
                                color = Bsb.Color.baseColor.primary2,
                                trackColor = Bsb.Color.baseColor.primary8,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun UserAccountsBottomSheetPreview() {
    BsbTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        ) {
            Text(
                text = "Pilih Tujuan Rekening Transfer",
                style = Bsb.Font.heading3,
                color = Bsb.Color.baseColor.gray950,
            )
            BsbSavingInfoCard(
                accountNumber = "1988877771",
                balance = "Rp1,245,000.00",
                variant = BsbSavingInfoCardVariant.SAVING,
                accountType = "Tabungan",
                accountLabel = "Rekening Utama",
                selected = false,
            )
            BsbSavingInfoCard(
                accountNumber = "1777789",
                balance = "Rp21,221,112.00",
                variant = BsbSavingInfoCardVariant.SAVING,
                accountType = "Giro",
                accountLabel = "Tabungan Lain",
                selected = false,
            )
            BsbSavingInfoCard(
                accountNumber = "1988877165",
                balance = "Rp3,000,000.00",
                variant = BsbSavingInfoCardVariant.SAVING,
                accountType = "Tabungan",
                accountLabel = "Tabungan Lain",
                selected = true,
            )
        }
    }
}
