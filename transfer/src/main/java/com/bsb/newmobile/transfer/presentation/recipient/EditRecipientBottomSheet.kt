package com.bsb.newmobile.transfer.presentation.recipient

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.extensions.toAlphaNumericDotSpaceOnly
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferRecipient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRecipientBottomSheet(
    recipient: TransferRecipient?,
    aliasInput: String,
    isLoading: Boolean,
    onAliasChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    aliasErrorMessage: String? = null,
) {
    if (recipient == null) return

    var isBlankAliasError by remember { mutableStateOf(false) }

    val effectiveErrorMessage = when {
        isBlankAliasError -> stringResource(R.string.error_alias_required)
        !aliasErrorMessage.isNullOrBlank() -> aliasErrorMessage
        else -> null
    }
    val isAliasError = isBlankAliasError || !aliasErrorMessage.isNullOrBlank()

    LaunchedEffect(aliasInput) {
        if (aliasInput.isNotBlank()) {
            isBlankAliasError = false
        }
    }

    BsbLoadingDialog(isVisible = isLoading)

    BsbBottomSheet(
        onDismissRequest = onDismiss,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismiss,
        primaryButtonText = stringResource(R.string.action_save),
        onPrimaryClick = {
            if (aliasInput.isBlank()) {
                isBlankAliasError = true
            } else {
                isBlankAliasError = false
                onSave()
            }
        },
        primaryButtonEnabled = !isLoading,
        modifier = modifier,
    ) {
        EditRecipientContent(
            recipient = recipient,
            aliasInput = aliasInput,
            onAliasChanged = { newAlias ->
                if (isBlankAliasError && newAlias.isNotBlank()) {
                    isBlankAliasError = false
                }
                onAliasChanged(newAlias)
            },
            isError = isAliasError,
            errorMessage = effectiveErrorMessage,
        )
    }
}

@Composable
fun EditRecipientContent(
    recipient: TransferRecipient,
    aliasInput: String,
    onAliasChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null,
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            text = stringResource(R.string.title_account_owner),
            style = Bsb.Font.BodyM.Bold,
            color = Bsb.Color.Text.Neutral950,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)
        ) {
            Box(
                modifier = Modifier
                    .size(Dimension.SIZE_60)
                    .background(color = Bsb.Color.BG.Brand50, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = recipient.displayInitialsName,
                    style = Bsb.Font.Heading6.Bold,
                    color = Bsb.Color.Text.Brand500
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_2)
            ) {
                Text(
                    text = recipient.name,
                    style = Bsb.Font.BodyS.Bold.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = TextSize.SIZE_14
                    ),
                    color = Bsb.Color.Text.Neutral950,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = recipient.bankName,
                    style = Bsb.Font.BodyS.Regular,
                    color = Bsb.Color.Text.Neutral400,
                    maxLines = 1
                )
                Text(
                    text = recipient.accountNumber,
                    style = Bsb.Font.BodyS.Medium,
                    color = Bsb.Color.Text.Neutral400,
                    maxLines = 1
                )
            }
        }


        HorizontalDivider(
            color = Bsb.Color.Border.Light100,
            thickness = Dimension.SIZE_1
        )

        Text(
            text = stringResource(R.string.title_change_alias_name),
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
        )

        Text(
            text = stringResource(R.string.change_alias_name_desc),
            style = Bsb.Font.BodyXS.Medium,
            color = Bsb.Color.Text.Neutral400,
        )

        // Alias Text Input
        BsbInputField(
            value = aliasInput,
            onValueChange = { newAlias ->
                val filteredAlias = newAlias
                    .replace("\r\n", " ")
                    .replace("\n", " ")
                    .toAlphaNumericDotSpaceOnly()
                    .take(30)
                onAliasChanged(filteredAlias)
            },
            placeholder = stringResource(R.string.label_alias),
            isError = isError,
            errorMessage = errorMessage,
            isClearTextEnable = true,
            singleLine = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_person),
                    contentDescription = null,
                    tint = if (isError) Bsb.Color.Icons.Danger500 else Bsb.Color.Primitive.Neutral200,
                    modifier = Modifier.size(Dimension.SIZE_20)
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EditRecipientContentPreview() {
    Box(modifier = Modifier.padding(Dimension.SIZE_16)) {
        EditRecipientContent(
            recipient = TransferRecipient(
                name = "Muhammad Yahya",
                bankCode = "BSB",
                bankName = "Bank Sumselbabel",
                accountNumber = "1988877771",
                nameInitials = "MY"
            ),
            aliasInput = "",
            onAliasChanged = {}
        )
    }
}
