package com.bsb.newmobile.transaction.presentation.virtualaccount.saved.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
 import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.extensions.toAlphaNumericDotSpaceOnly
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem

private const val MAX_ALIAS_LENGTH = 30
private val DestinationCardShape = RoundedCornerShape(Bsb.Radius.Large)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VirtualAccountEditSavedBottomSheet(
    item: VirtualAccountSavedItem,
    aliasInput: String,
    isSaveEnabled: Boolean,
    isLoading: Boolean,
    aliasErrorMessage: String?,
    onAliasChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbLoadingDialog(isVisible = isLoading)

    BsbBottomSheet(
        onDismissRequest = { if (!isLoading) onDismiss() },
        showDragHandle = true,
        showCloseButton = false,
        primaryButtonText = stringResource(R.string.action_va_save_changes),
        onPrimaryClick = onSave,
        primaryButtonEnabled = isSaveEnabled && !isLoading,
        modifier = modifier,
    ) {
        VirtualAccountEditSavedContent(
            item = item,
            aliasInput = aliasInput,
            isLoading = isLoading,
            aliasErrorMessage = aliasErrorMessage,
            onAliasChanged = onAliasChanged,
            onDone = { if (isSaveEnabled && !isLoading) onSave() },
        )
    }
}

@Composable
internal fun VirtualAccountEditSavedContent(
    item: VirtualAccountSavedItem,
    aliasInput: String,
    isLoading: Boolean,
    aliasErrorMessage: String?,
    onAliasChanged: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val destinationName = item.serviceName.ifBlank { item.alias }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
    ) {
        Text(
            text = stringResource(R.string.title_va_edit_saved_list),
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DestinationCardShape)
                .border(Dimension.SIZE_1, Bsb.Color.Border.Light100, DestinationCardShape)
                .background(Color.White)
                .padding(Dimension.SIZE_16),
        ) {
            Text(
                text = stringResource(R.string.label_va_edit_payment_destination),
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VirtualAccountSavedLogo(
                    logoUrl = item.logoUrl,
                    destinationName = destinationName,
                )
                Spacer(modifier = Modifier.width(Dimension.SIZE_12))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = destinationName,
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.customerName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                        Text(
                            text = item.customerName,
                            style = Bsb.Font.BodyXS.Regular,
                            color = Bsb.Color.Text.Neutral400,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                    Text(
                        text = item.vaNumber,
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Neutral600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.label_va_edit_alias))
                    withStyle(SpanStyle(color = Bsb.Color.Text.Danger500)) {
                        append(" *")
                    }
                },
                style = Bsb.Font.BodyXS.Medium,
                color = Bsb.Color.Text.Neutral950,
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbInputField(
                value = aliasInput,
                onValueChange = { newAlias ->
                    val sanitized = newAlias
                        .replace("\r\n", " ")
                        .replace("\n", " ")
                        .toAlphaNumericDotSpaceOnly()
                        .take(MAX_ALIAS_LENGTH)
                    onAliasChanged(sanitized)
                },
                placeholder = stringResource(R.string.hint_va_edit_alias),
                isError = !aliasErrorMessage.isNullOrBlank(),
                errorMessage = aliasErrorMessage,
                enabled = !isLoading,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val previewEditItem = VirtualAccountSavedItem(
    savedRecipientId = "SAV-883920",
    alias = "Bayar Pajak Daerah",
    serviceCode = "VA_PAJAK_BELITUNG",
    serviceName = "Pajak Daerah Belitung",
    categoryId = "CAT_PAJAK_DAERAH",
    categoryName = "Pajak Daerah",
    vaNumber = "9053280000123456",
    prefixCode = "90532",
    subscriberNumber = "80000123456",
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
)

@Preview(name = "Default (Unchanged)", showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountEditSavedBottomSheetDefaultPreview() {
    Box(
        modifier = Modifier
            .background(Color.White)
            .padding(Dimension.SIZE_24),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)) {
            VirtualAccountEditSavedContent(
                item = previewEditItem,
                aliasInput = previewEditItem.alias,
                isLoading = false,
                aliasErrorMessage = null,
                onAliasChanged = {},
                onDone = {},
            )
            BsbButton(
                text = stringResource(R.string.action_va_save_changes),
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(name = "Edited (Enabled)", showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountEditSavedBottomSheetEditedPreview() {
    Box(
        modifier = Modifier
            .background(Color.White)
            .padding(Dimension.SIZE_24),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)) {
            VirtualAccountEditSavedContent(
                item = previewEditItem,
                aliasInput = "Pajak Rumah Belitung",
                isLoading = false,
                aliasErrorMessage = null,
                onAliasChanged = {},
                onDone = {},
            )
            BsbButton(
                text = stringResource(R.string.action_va_save_changes),
                onClick = {},
                enabled = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(name = "Error", showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountEditSavedBottomSheetErrorPreview() {
    Box(
        modifier = Modifier
            .background(Color.White)
            .padding(Dimension.SIZE_24),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)) {
            VirtualAccountEditSavedContent(
                item = previewEditItem,
                aliasInput = "",
                isLoading = false,
                aliasErrorMessage = "Nama alias wajib diisi",
                onAliasChanged = {},
                onDone = {},
            )
            BsbButton(
                text = stringResource(R.string.action_va_save_changes),
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
