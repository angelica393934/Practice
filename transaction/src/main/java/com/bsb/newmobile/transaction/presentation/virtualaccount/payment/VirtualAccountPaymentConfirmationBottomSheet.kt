package com.bsb.newmobile.transaction.presentation.virtualaccount.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.number.FormattedCurrencyText
import com.bsb.newmobile.coreui.molecule.accordion.BsbAccordion
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountQuote
import com.bsb.newmobile.transaction.navigation.VirtualAccountInfoItem
import com.bsb.newmobile.transaction.navigation.VirtualAccountPaymentDetailDestination
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountServiceLogo
import com.bsb.newmobile.coreui.R as CoreUiR

private val CardShape = RoundedCornerShape(Dimension.SIZE_16)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VirtualAccountPaymentConfirmationBottomSheet(
    destination: VirtualAccountPaymentDetailDestination,
    quote: VirtualAccountQuote,
    sourceAccount: UserAccount?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbBottomSheet(
        onDismissRequest = onDismiss,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismiss,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState(), overscrollEffect = null)
        ) {
            Text(
                text = stringResource(R.string.title_va_confirm_payment),
                style = Bsb.Font.BodyXL.Bold,
                color = Bsb.Color.Text.Neutral950,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            if (!quote.billUnchanged) {
                BillChangedBanner()
                Spacer(modifier = Modifier.height(Dimension.SIZE_12))
            }

            DestinationCard(destination)
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))
            TransactionDetailCard(destination, quote)
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))
            SourceAccountCard(quote, sourceAccount)

            if (destination.additionalInfo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                AdditionalInfoCard(destination.additionalInfo)
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            BsbButton(
                text = stringResource(R.string.action_va_pay_now),
                variant = BsbButtonVariant.PRIMARY,
                containerBrush = Bsb.Color.GradientButton.Primary,
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50),
            )
        }
    }
}

@Composable
private fun ConfirmationCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = Color.White,
        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
    ) {
        Column(modifier = Modifier.padding(Dimension.SIZE_16), content = content)
    }
}

@Composable
private fun BillChangedBanner() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = Bsb.Color.State.Warning50,
    ) {
        Row(
            modifier = Modifier.padding(Dimension.SIZE_12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.info),
                contentDescription = null,
                tint = Bsb.Color.Icons.Warning500,
                modifier = Modifier.size(Dimension.SIZE_18),
            )
            Spacer(modifier = Modifier.width(Dimension.SIZE_8))
            Text(
                text = stringResource(R.string.message_va_bill_changed),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral800,
            )
        }
    }
}

@Composable
private fun DestinationCard(destination: VirtualAccountPaymentDetailDestination) {
    ConfirmationCard {
        Text(
            text = stringResource(R.string.label_va_payment_destination),
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
        Row(verticalAlignment = Alignment.CenterVertically) {
            VirtualAccountServiceLogo(
                logoUrl = destination.logoUrl,
                categoryIconUrl = destination.categoryIconUrl,
                contentDescription = destination.serviceName,
                size = Dimension.SIZE_54,
            )
            Spacer(modifier = Modifier.width(Dimension.SIZE_12))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = destination.serviceName,
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )
                if (destination.customerName.isNotBlank()) {
                    Text(
                        text = destination.customerName,
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Neutral400,
                    )
                }
                Text(
                    text = destination.fullVaNumber,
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

@Composable
private fun TransactionDetailCard(
    destination: VirtualAccountPaymentDetailDestination,
    quote: VirtualAccountQuote,
) {
    ConfirmationCard {
        Text(
            text = stringResource(R.string.label_va_transaction_detail),
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        DetailRow(
            label = stringResource(R.string.label_va_service_type),
            value = { ValueText(destination.serviceName) },
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
        DetailRow(
            label = stringResource(R.string.label_va_payment_method),
            value = { ValueText(stringResource(R.string.value_va_transfer_service)) },
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
        DetailRow(
            label = stringResource(R.string.label_va_bill_amount),
            value = {
                FormattedCurrencyText(
                    amount = quote.billAmount
                )
            },
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
        DetailRow(
            label = stringResource(R.string.label_va_admin_fee),
            value = {
                if (quote.adminFee > 0L) {
                    FormattedCurrencyText(
                        amount = quote.adminFee,
                        isBold = true
                    )
                } else {
                    ValueText(stringResource(CoreUiR.string.ack_label_free), isBold = true)
                }
            },
        )

        HorizontalDivider(
            color = Bsb.Color.Border.Light100,
            thickness = Dimension.SIZE_1,
            modifier = Modifier.padding(vertical = Dimension.SIZE_16),
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.label_va_total_payment),
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Success600,
                modifier = Modifier.weight(1f),
            )
            FormattedCurrencyText(
                amount = quote.totalAmount,
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Success600,
                centsStyle = Bsb.Font.BodyXXS.Medium,
                centsColor = Bsb.Color.Text.Success600,
            )
        }
    }
}

@Composable
private fun SourceAccountCard(quote: VirtualAccountQuote, sourceAccount: UserAccount?) {
    // Nomor tersamar dari API dipakai bila ada, kalau tidak nomor rekening yang dipilih
    val accountNumber = quote.sourceAccountNumberMasked
        .ifBlank { sourceAccount?.accountNumber.orEmpty() }
    ConfirmationCard {
        Text(
            text = stringResource(R.string.label_va_source_account),
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
        Text(
            text = sourceAccount?.ownerName.orEmpty().uppercase(),
            style = Bsb.Font.BodyM.Bold,
            color = Bsb.Color.Text.Neutral950,
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_4))
        Text(
            text = stringResource(R.string.format_va_sender_account, accountNumber).uppercase(),
            style = Bsb.Font.BodyXS.Regular,
            color = Bsb.Color.Text.Neutral600,
        )
    }
}

@Composable
private fun AdditionalInfoCard(info: List<VirtualAccountInfoItem>) {
    BsbAccordion(title = stringResource(CoreUiR.string.ack_label_additional_info), shape = RoundedCornerShape(Dimension.SIZE_16)) {
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Dimension.SIZE_8)) {
            info.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Dimension.SIZE_12),
                ) {
                    Text(
                        text = item.label,
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral400,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = item.value,
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Neutral400,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: @Composable () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral400,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
        value()
    }
}

@Composable
private fun ValueText(text: String, isBold: Boolean = false) {
    Text(
        text = text,
        style = if (isBold) Bsb.Font.BodyS.Bold else Bsb.Font.BodyS.Medium,
        color = Bsb.Color.Text.Neutral400,
        textAlign = TextAlign.End,
    )
}


@Preview(name = "Periksa Kembali", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountPaymentConfirmationPreview() {
    VirtualAccountPaymentConfirmationBottomSheet(
        destination = VirtualAccountPaymentDetailDestination(
            inquiryId = "INQ-1",
            serviceCode = "VA_PAJAK_BELITUNG",
            serviceName = "Pajak Daerah Belitung",
            customerName = "Abdullah",
            fullVaNumber = "9053280000123456",
            additionalInfo = listOf(
                VirtualAccountInfoItem("amountType", "CLOSED"),
                VirtualAccountInfoItem("patientName", "IMRON"),
            ),
        ),
        quote = VirtualAccountQuote(
            inquiryId = "INQ-1",
            quoteId = "CHK-1",
            billAmount = 250_000,
            adminFee = 2_500,
            totalAmount = 252_500,
            sourceAccountNumberMasked = "7676790 2345",
        ),
        sourceAccount = null,
        onConfirm = {},
        onDismiss = {},
    )
}