package com.bsb.newmobile.transaction.presentation.virtualaccount.saved.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem

private val DELETE_ILLUSTRATION_SIZE = Dimension.SIZE_132

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VirtualAccountDeleteSavedBottomSheet(
    item: VirtualAccountSavedItem,
    isLoading: Boolean,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbLoadingDialog(isVisible = isLoading)

    BsbBottomSheet(
        onDismissRequest = { if (!isLoading) onDismiss() },
        showDragHandle = true,
        showCloseButton = false,
        primaryButtonText = stringResource(R.string.action_va_delete),
        onPrimaryClick = onConfirmDelete,
        primaryButtonEnabled = !isLoading,
        primaryButtonVariant = BsbButtonVariant.DANGER,
        modifier = modifier,
    ) {
        VirtualAccountDeleteSavedContent(item = item)
    }
}

@Composable
internal fun VirtualAccountDeleteSavedContent(
    item: VirtualAccountSavedItem,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(Bsb.Illustration.DeleteConfirmation),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(DELETE_ILLUSTRATION_SIZE),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_20))

        Text(
            text = stringResource(R.string.title_va_delete_saved_list),
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_8))

        Text(
            text = stringResource(R.string.desc_va_delete_saved_list, item.alias),
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
    }
}

@Preview(name = "Delete Confirmation", showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountDeleteSavedBottomSheetPreview() {
    Box(
        modifier = Modifier
            .background(Color.White)
            .padding(Dimension.SIZE_24),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)) {
            VirtualAccountDeleteSavedContent(
                item = VirtualAccountSavedItem(
                    savedRecipientId = "SAV-883921",
                    alias = "Bayar Pajak Daerah 2",
                    serviceCode = "VA_PAJAK_BELITUNG",
                    serviceName = "Pajak Daerah Belitung",
                    categoryId = "CAT_PAJAK_DAERAH",
                    categoryName = "Pajak Daerah",
                    vaNumber = "90532800001234569",
                    prefixCode = "90532",
                    subscriberNumber = "800001234569",
                    customerName = "Abdullah",
                    billerReference = "BILL-BLT-202612-8821",
                    format = VirtualAccountFormat(
                        prefixCode = "90532",
                        fullNumberLengths = listOf(15),
                        subscriberNumberMinLength = 10,
                        subscriberNumberMaxLength = 10,
                        stripPrefixOnceOnly = true,
                        inputHint = "Masukkan 10 digit nomor pelanggan",
                    ),
                ),
            )
            BsbButton(
                text = stringResource(R.string.action_va_delete),
                onClick = {},
                variant = BsbButtonVariant.DANGER,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
