package com.bsb.newmobile.transfer.presentation.recipient

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.extensions.toAlphaNumericDotSpaceOnly
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.atom.switchs.BsbSwitch
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.RecipientInquiry
import com.bsb.newmobile.coreui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipientDetailBottomSheet(
    inquiry: RecipientInquiry?,
    isSaveRecipientChecked: Boolean,
    aliasName: String,
    onToggleSaveRecipient: (Boolean) -> Unit,
    onAliasNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    aliasErrorMessage: String? = null,
) {
    if (inquiry == null) return
    var isBlankAliasError by remember { mutableStateOf(false) }

    val effectiveErrorMessage = when {
        isBlankAliasError -> stringResource(R.string.error_alias_required)
        !aliasErrorMessage.isNullOrBlank() -> aliasErrorMessage
        else -> null
    }
    val isAliasError = isBlankAliasError || !aliasErrorMessage.isNullOrBlank()

    BsbBottomSheet(
        onDismissRequest = onDismiss,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismiss,
        primaryButtonText = stringResource(R.string.btn_continue),
        onPrimaryClick = {
            if (isSaveRecipientChecked && aliasName.isBlank()) {
                isBlankAliasError = true
            } else {
                isBlankAliasError = false
                onConfirm()
            }
        },
        contentPadding = PaddingValues(
            start = Dimension.SIZE_16,
            top = Dimension.SIZE_16,
            end = Dimension.SIZE_16,
            bottom = Dimension.SIZE_16,
        ),
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.title_account_detail),
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_18))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Color.White,
            border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light200),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Text(
                    text = stringResource(R.string.label_recipient),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BsbInitialAvatar(
                        name = inquiry.name,
                        size = Dimension.SIZE_54,
                        backgroundColor = Bsb.Color.BG.Brand50,
                    )

                    Spacer(modifier = Modifier.width(Dimension.SIZE_12))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = inquiry.name,
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Neutral950,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = inquiry.bankName.uppercase(),
                            style = Bsb.Font.BodyXS.Medium,
                            color = Bsb.Color.Text.Neutral400,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = inquiry.accountNumber,
                            style = Bsb.Font.BodyXS.Medium,
                            color = Bsb.Color.Text.Neutral400,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(id = Bsb.Icon.sys.infoOrange),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(Dimension.SIZE_16),
                    )

                    Spacer(modifier = Modifier.width(Dimension.SIZE_4))

                    Text(
                        text = stringResource(R.string.message_ensure_recipient_correct),
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Primitive.Secondary500,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_20))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.label_save_recipient),
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )
                if (inquiry.isSaved) {
                    Text(
                        text = stringResource(R.string.label_saved_account_exist),
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Primitive.Secondary400,
                    )
                }
            }

            BsbSwitch(
                checked = isSaveRecipientChecked,
                onCheckedChange = { checked ->
                    if (!checked) isBlankAliasError = false
                    onToggleSaveRecipient(checked)
                },
                width = Dimension.SIZE_54,
                height = Dimension.SIZE_32,
                thumbSize = Dimension.SIZE_24,
                thumbPadding = Dimension.SIZE_4,
            )
        }

        if (isSaveRecipientChecked) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))

            Text(
                text = stringResource(R.string.label_alias_name),
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_8))

            BsbInputField(
                value = aliasName,
                onValueChange = { newAlias ->
                    val filteredAlias = newAlias
                        .replace("\r\n", " ")
                        .replace("\n", " ")
                        .toAlphaNumericDotSpaceOnly()
                        .take(30)
                    if (isBlankAliasError && filteredAlias.isNotBlank()) {
                        isBlankAliasError = false
                    }
                    onAliasNameChange(filteredAlias)
                },
                placeholder = stringResource(R.string.placeholder_alias_name),
                isError = isAliasError,
                errorMessage = effectiveErrorMessage,
                isClearTextEnable = true,
                singleLine = true,
                shape = RoundedCornerShape(Dimension.SIZE_100),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = CoreUiR.drawable.ic_person),
                        contentDescription = null,
                        tint = if (isAliasError) Bsb.Color.Icons.Danger500 else Bsb.Color.Primitive.Neutral300,
                        modifier = Modifier.size(Dimension.SIZE_20),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))
    }
}

@Preview(name = "Recipient Detail Bottom Sheet", showBackground = true)
@Composable
private fun RecipientDetailBottomSheetPreview() {
    RecipientDetailBottomSheet(
        inquiry = RecipientInquiry(
            inquiryId = "1",
            name = "Muhammad Yahya",
            initials = "MY",
            bankCode = "BSB",
            bankName = "Bank Sumsel Babel",
            accountNumber = "1988877771",
            expiresIn = 300,
        ),
        isSaveRecipientChecked = false,
        aliasName = "",
        onToggleSaveRecipient = {},
        onAliasNameChange = {},
        onConfirm = {},
        onDismiss = {},
    )
}
