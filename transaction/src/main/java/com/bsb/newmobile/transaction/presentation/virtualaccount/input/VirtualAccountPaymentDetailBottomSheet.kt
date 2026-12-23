package com.bsb.newmobile.transaction.presentation.virtualaccount.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.extensions.toAlphaNumericDotSpaceOnly
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.atom.switchs.BsbSwitch
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedRecipientState
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountServiceLogo


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualAccountPaymentDetailBottomSheet(
    inquiry: VirtualAccountInquiry,
    logoUrl: String,
    isSaveChecked: Boolean,
    aliasName: String,
    onToggleSave: (Boolean) -> Unit,
    onAliasChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    categoryIconUrl: String = "",
) {
    val saved = inquiry.savedRecipient
    val isSaveAvailable = !saved.isAlreadySaved && saved.canSaveMore

    BsbBottomSheet(
        onDismissRequest = onDismiss,
        showDragHandle = true,
        showCloseButton = false,
        primaryButtonText = stringResource(R.string.action_va_continue),
        onPrimaryClick = onConfirm,
        primaryButtonEnabled = !isSaveChecked || aliasName.isNotBlank(),
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.title_va_payment_detail),
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Color.White,
            border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Text(
                    text = stringResource(R.string.label_va_payment_destination),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VirtualAccountServiceLogo(
                        logoUrl = logoUrl,
                        categoryIconUrl = categoryIconUrl,
                        contentDescription = inquiry.serviceName,
                        size = Dimension.SIZE_54,
                    )
                    Spacer(modifier = Modifier.width(Dimension.SIZE_12))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = inquiry.serviceName,
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Neutral950,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = inquiry.customerName,
                            style = Bsb.Font.BodyXS.Medium,
                            color = Bsb.Color.Text.Neutral400,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = inquiry.fullVaNumber,
                            style = Bsb.Font.BodyXS.Medium,
                            color = Bsb.Color.Text.Neutral400,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = Bsb.Icon.sys.infoOrange),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(Dimension.SIZE_16),
                    )
                    Spacer(modifier = Modifier.width(Dimension.SIZE_4))
                    Text(
                        text = stringResource(R.string.message_va_ensure_number_correct),
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Primitive.Secondary500,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.label_va_save_destination),
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950,
                modifier = Modifier.weight(1f),
            )
            BsbSwitch(
                checked = isSaveChecked,
                onCheckedChange = onToggleSave,
                enabled = isSaveAvailable,
                width = Dimension.SIZE_54,
                height = Dimension.SIZE_32,
                thumbSize = Dimension.SIZE_24,
                thumbPadding = Dimension.SIZE_4,
            )
        }

        saved.unavailableHintRes()?.let { hint ->
            Text(
                text = stringResource(hint),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Primitive.Secondary400,
            )
        }

        if (isSaveChecked) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))

            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.label_va_alias_name))
                    append(" ")
                    withStyle(SpanStyle(
                        color = Bsb.Color.Text.Danger500,
                        baselineShift = BaselineShift(-0.2f),
                        fontSize = TextSize.SIZE_14
                        )
                    ) {
                        append("*")
                    }
                },
                style = Bsb.Font.BodyXS.Medium,
                color = Bsb.Color.Text.Neutral950,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_8))

            // TODO(va-saved-list): cek alias ganda seperti di Input Recipient setelah API daftar tersimpan VA ada
            BsbInputField(
                value = aliasName,
                onValueChange = { newAlias ->
                    onAliasChange(
                        newAlias
                            .replace("\r\n", " ")
                            .replace("\n", " ")
                            .toAlphaNumericDotSpaceOnly()
                    )
                },
                placeholder = stringResource(R.string.hint_va_alias_name),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
    }
}

private fun VirtualAccountSavedRecipientState.unavailableHintRes(): Int? = when {
    isAlreadySaved -> R.string.message_va_already_saved
    !canSaveMore -> R.string.message_va_save_limit_reached
    else -> null
}

@Preview(name = "Detail Pembayaran", showBackground = true, widthDp = 393, heightDp = 700)
@Composable
private fun VirtualAccountPaymentDetailBottomSheetPreview() {
    VirtualAccountPaymentDetailBottomSheet(
        inquiry = VirtualAccountInquiry(
            inquiryId = "INQ-1",
            serviceName = "Pajak Daerah Belitung",
            fullVaNumber = "9053280000123456",
            customerName = "Abdullah",
        ),
        logoUrl = "",
        isSaveChecked = true,
        aliasName = "Bayar Pajak Daerah",
        onToggleSave = {},
        onAliasChange = {},
        onConfirm = {},
        onDismiss = {},
    )
}