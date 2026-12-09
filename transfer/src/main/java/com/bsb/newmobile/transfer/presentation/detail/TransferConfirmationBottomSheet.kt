package com.bsb.newmobile.transfer.presentation.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.atom.loading.BsbCircularLoadingIndicator
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.util.CurrencyFormatter
import com.bsb.newmobile.coreui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferConfirmationBottomSheet(
    quote: TransferQuote?,
    isLoading: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    if (quote == null) return

    BsbBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismiss,
        modifier = modifier,
    ) {
        TransferConfirmationContent(
            quote = quote,
            isLoading = isLoading,
            onConfirm = onConfirm,
        )
    }
}

@Composable
private fun TransferConfirmationContent(
    quote: TransferQuote,
    isLoading: Boolean,
    onConfirm: () -> Unit,
) {
    val colors = Bsb.Color.baseColor
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState, overscrollEffect = null)
    ) {
        // Header Title
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.title_check_transaction_again),
            style = Bsb.Font.heading2,
            color = colors.gray950,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        // Card 1: Recipient Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Color.White,
            border = BorderStroke(Dimension.SIZE_1, colors.strokeGray),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Text(
                    text = stringResource(R.string.label_recipient),
                    style = Bsb.Font.text6,
                    color = colors.gray950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BsbInitialAvatar(
                        name = quote.destination.name,
                        size = Dimension.SIZE_54,
                        backgroundColor = colors.primary8,
                    )

                    Spacer(modifier = Modifier.width(Dimension.SIZE_14))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = quote.destination.name,
                            style = Bsb.Font.text6,
                            color = colors.gray950,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = quote.destination.bankName.uppercase(),
                            style = Bsb.Font.caption2,
                            color = colors.gray400,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = quote.destination.accountNumber,
                            style = Bsb.Font.caption2,
                            color = colors.gray400,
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
                        style = Bsb.Font.caption2,
                        color = colors.orange500,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        // Card 2: Transaction Detail Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Color.White,
            border = BorderStroke(Dimension.SIZE_1, colors.strokeGray),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Text(
                    text = stringResource(R.string.label_transaction_detail),
                    style = Bsb.Font.text6,
                    color = colors.gray950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                // Transfer Service
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_transfer_service),
                        style = Bsb.Font.text4,
                        color = colors.gray400,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = quote.serviceLabel.ifBlank { stringResource(R.string.title_transfer_same_bank) },
                        style = Bsb.Font.text5,
                        color = colors.gray400,
                        textAlign = TextAlign.End,
                    )
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                // Transfer Nominal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_transfer_amount),
                        style = Bsb.Font.text4,
                        color = colors.gray400,
                        modifier = Modifier.weight(1f),
                    )
                    FormattedCurrencyText(amount = quote.amount, color = colors.gray400)
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                // Transfer Fee
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_transfer_fee),
                        style = Bsb.Font.text4,
                        color = colors.gray400,
                        modifier = Modifier.weight(1f),
                    )
                    if (quote.fee > 0L) {
                        FormattedCurrencyText(amount = quote.fee, color = colors.gray400)
                    } else {
                        Text(
                            text = stringResource(R.string.label_free),
                            style = Bsb.Font.text6,
                            color = colors.gray400,
                            textAlign = TextAlign.End,
                        )
                    }
                }

                HorizontalDivider(
                    color = colors.gray100,
                    thickness = Dimension.SIZE_1,
                    modifier = Modifier.padding(vertical = Dimension.SIZE_16)
                )

                // Total Transaction
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_total_transaction),
                        style = Bsb.Font.heading3,
                        color = colors.green700,
                        modifier = Modifier.weight(1f),
                    )
                    FormattedCurrencyText(
                        amount = quote.total,
                        isBold = true,
                        color = colors.green700,
                    )
                }
            }
        }

        // Card 3: Info Card (if note is present)
        if (quote.note.isNotBlank()) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimension.SIZE_16),
                color = Color.White,
                border = BorderStroke(Dimension.SIZE_1, colors.strokeGray),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimension.SIZE_16)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = CoreUiR.drawable.ic_document),
                            contentDescription = null,
                            tint = colors.gray950,
                            modifier = Modifier.size(Dimension.SIZE_20),
                        )
                        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                        Text(
                            text = stringResource(R.string.label_notes),
                            style = Bsb.Font.text6,
                            color = colors.gray950,
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                    Text(
                        text = quote.note,
                        style = Bsb.Font.text5,
                        color = colors.gray900,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        // Card 4: Rekening Sumber Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Color.White,
            border = BorderStroke(Dimension.SIZE_1, colors.strokeGray),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Text(
                    text = stringResource(R.string.label_source_account),
                    style = Bsb.Font.text5,
                    color = colors.gray400,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                Text(
                    text = quote.source.ownerName.uppercase(),
                    style = Bsb.Font.text3,
                    color = colors.gray950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_4))

                Text(
                    text = stringResource(
                        R.string.format_bank_account_detail,
                        quote.source.bankName.ifBlank { stringResource(R.string.bank_name_full) }.uppercase(),
                        quote.source.accountNumber
                    ),
                    style = Bsb.Font.text4,
                    color = colors.gray400,
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        // Action Button
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50),
                contentAlignment = Alignment.Center,
            ) {
                BsbCircularLoadingIndicator()
            }
        } else {
            BsbButton(
                text = stringResource(R.string.action_transfer),
                variant = BsbButtonVariant.PRIMARY,
                trailingIconRes = CoreUiR.drawable.ic_arrow_forward,
                onClick = onConfirm,
                iconTint = Bsb.Color.baseColor.white,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50),
            )
        }
    }
}

@Composable
private fun FormattedCurrencyText(
    amount: Long,
    modifier: Modifier = Modifier,
    isBold: Boolean = false,
    color: Color = Bsb.Color.baseColor.gray700,
) {
    val amountStr = "Rp${CurrencyFormatter.formatNumber(amount)}"
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = amountStr,
            style = if (isBold) Bsb.Font.heading3 else Bsb.Font.text5,
            color = color,
        )
        Text(
            text = "00",
            style = Bsb.Font.caption1.copy(
                fontSize = TextSize.SIZE_8,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            ),
            color = color,
            modifier = Modifier.padding(top = Dimension.SIZE_2),
        )
    }
}

@Preview(name = "Transfer Confirmation Bottom Sheet", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun TransferConfirmationBottomSheetPreview() {
    val sampleQuote = TransferQuote(
        quoteId = "123",
        transferType = "BSB",
        serviceLabel = "Transfer Sesama",
        executionLabel = "Segera",
        source = TransferAccountParty(
            accountNumber = "1987212345",
            ownerName = "ROBET DAVIS CHANIAGO",
            bankName = "BANK SUMSELBABEL",
        ),
        destination = TransferAccountParty(
            name = "MUHAMMAD YAHYA",
            bankName = "BANK SUMSELBABEL",
            accountNumber = "1988877771",
        ),
        amount = 1_000_000L,
        fee = 0L,
        total = 1_000_000L,
        note = "Patungan futsal malam minggu ini",
        expiresIn = 300,
    )
    androidx.compose.material3.Surface {
        Column(modifier = Modifier.padding(Dimension.SIZE_24)) {
            TransferConfirmationContent(
                quote = sampleQuote,
                isLoading = false,
                onConfirm = {},
            )
        }
    }
}
