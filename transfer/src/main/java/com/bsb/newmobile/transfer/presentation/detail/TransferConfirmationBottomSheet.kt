package com.bsb.newmobile.transfer.presentation.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.parseYearMonthIndonesian
import com.bsb.newmobile.coreui.atom.button.BsbButton
import java.time.temporal.ChronoUnit
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.atom.loading.BsbCircularLoadingIndicator
import com.bsb.newmobile.coreui.atom.number.FormattedCurrencyText
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferQuote
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServiceCatalog
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServicePreviewData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferConfirmationBottomSheet(
    confirmation: TransferConfirmation?,
    isScheduledTransfer: Boolean = false,
    scheduledDate: ScheduledDate? = null,
    isLoading: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    if (confirmation == null) return

    BsbBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismiss,
        modifier = modifier,
    ) {
        TransferConfirmationContent(
            confirmation = confirmation,
            isScheduledTransfer = isScheduledTransfer,
            scheduledDate = scheduledDate,
            isLoading = isLoading,
            onConfirm = onConfirm,
        )
    }
}

@Composable
private fun TransferConfirmationContent(
    confirmation: TransferConfirmation,
    isScheduledTransfer: Boolean,
    scheduledDate: ScheduledDate?,
    isLoading: Boolean,
    onConfirm: () -> Unit,
) {
    val quote = confirmation.quote
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState, overscrollEffect = null)
    ) {
        if (isScheduledTransfer) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.title_check_scheduled_transfer),
                style = Bsb.Font.BodyXL.Bold,
                color = Bsb.Color.Text.Neutral950,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_8))

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.subtitle_check_scheduled_transfer),
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral600,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.title_check_transaction_again),
                style = Bsb.Font.BodyXL.Bold,
                color = Bsb.Color.Text.Neutral950,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        // Card 1: Penerima
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Bsb.Color.Text.NeutralFff,
            border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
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
                        name = quote.destination.name,
                        size = Dimension.SIZE_54,
                        backgroundColor = Bsb.Color.BG.Brand50,
                    )

                    Spacer(modifier = Modifier.width(Dimension.SIZE_14))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = quote.destination.name,
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Neutral950,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = quote.destination.bankName.uppercase(),
                            style = Bsb.Font.BodyXS.Medium,
                            color = Bsb.Color.Text.Neutral400,
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                        Text(
                            text = quote.destination.accountNumber,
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

        // Card 2: Jadwal Transfer (if scheduled)
        if (isScheduledTransfer) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))

            val isMonthly = scheduledDate?.frequency == ScheduledFrequency.MONTHLY

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimension.SIZE_16),
                color = Bsb.Color.Text.NeutralFff,
                border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimension.SIZE_16)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                    ) {
                        Icon(
                            painter = painterResource(id = Bsb.Icon.sys.date),
                            contentDescription = null,
                            tint = Bsb.Color.Icons.Brand500,
                            modifier = Modifier.size(Dimension.SIZE_20),
                        )

                        Text(
                            text = stringResource(R.string.label_transfer_schedule),
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Neutral950,
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                    DetailRow(
                        label = stringResource(R.string.label_frequent),
                        value = if (isMonthly) stringResource(R.string.label_every_month) else stringResource(R.string.label_once),
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    DetailRow(
                        label = stringResource(R.string.label_transfer_date),
                        value = if (isMonthly) {
                            stringResource(R.string.format_scheduled_day_of_month, scheduledDate?.dayOfMonth ?: 1)
                        } else {
                            scheduledDate?.dateText.orEmpty().ifBlank { "-" }
                        },
                    )

                    if (isMonthly) {
                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                        val startTxt = scheduledDate?.startMonthText.orEmpty()
                        val endTxt = scheduledDate?.endMonthText.orEmpty()

                        DetailRow(
                            label = stringResource(R.string.label_periode),
                            value = if (startTxt.isNotBlank() && endTxt.isNotBlank()) "$startTxt–$endTxt" else "-",
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                        val countText = scheduledDate?.rangeText?.substringAfter("(")?.substringBefore(")")?.ifBlank { null }
                            ?: stringResource(R.string.format_transfer_times, 6)

                        DetailRow(
                            label = stringResource(R.string.label_number_of_transfers),
                            value = countText,
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    DetailRow(
                        label = stringResource(R.string.label_process_time),
                        value = stringResource(R.string.value_process_time),
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Dimension.SIZE_12),
                        color = Bsb.Color.State.Warning50,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimension.SIZE_12),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                        ) {
                            Icon(
                                painter = painterResource(id = Bsb.Icon.sys.info),
                                contentDescription = null,
                                tint = Bsb.Color.Icons.Warning500,
                                modifier = Modifier.size(Dimension.SIZE_18),
                            )

                            Text(
                                text = stringResource(R.string.desc_balance_deducted_notice),
                                style = Bsb.Font.BodyXS.Regular,
                                color = Bsb.Color.Text.Neutral800,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        // Card 2: Transaction Detail Card
        val isMonthly = isScheduledTransfer && scheduledDate?.frequency == ScheduledFrequency.MONTHLY

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Bsb.Color.Text.NeutralFff,
            border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Text(
                    text = stringResource(R.string.label_transaction_detail),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                // Transfer Service
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_transfer_service),
                        style = Bsb.Font.BodyS.Regular,
                        color = Bsb.Color.Text.Neutral600,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = confirmation.serviceLabel.ifBlank { stringResource(R.string.title_transfer_same_bank) },
                        style = Bsb.Font.BodyS.Medium,
                        color = Bsb.Color.Text.Neutral950,
                        textAlign = TextAlign.End,
                    )
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                // Transfer Nominal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_transfer_amount),
                        style = Bsb.Font.BodyS.Regular,
                        color = Bsb.Color.Text.Neutral600,
                        modifier = Modifier.weight(1f),
                    )
                    FormattedCurrencyText(amount = quote.amount)
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                // Transfer Fee
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_transfer_fee),
                        style = Bsb.Font.BodyS.Regular,
                        color = Bsb.Color.Text.Neutral600,
                        modifier = Modifier.weight(1f),
                    )
                    if (confirmation.fee > 0L) {
                        FormattedCurrencyText(
                            amount = confirmation.fee,
                            isBold = confirmation.transferService != null,
                            color = Bsb.Color.Text.Neutral950,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.label_free),
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Neutral950,
                            textAlign = TextAlign.End,
                        )
                    }
                }

                HorizontalDivider(
                    color = Bsb.Color.Border.Light100,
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
                        style = Bsb.Font.BodyM.Bold,
                        color = Bsb.Color.Primitive.Green700,
                        modifier = Modifier.weight(1f),
                    )
                    FormattedCurrencyText(
                        amount = confirmation.total,
                        style = Bsb.Font.BodyM.Bold,
                        color = Bsb.Color.Text.Success600,
                        centsStyle = Bsb.Font.BodyXXS.Medium,
                        centsColor = Bsb.Color.Text.Success600,
                    )
                }

                if (isMonthly) {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    val count = if (scheduledDate?.startMonthText != null && scheduledDate.endMonthText != null) {
                        val startYM = scheduledDate.startMonthText.parseYearMonthIndonesian()
                        val endYM = scheduledDate.endMonthText.parseYearMonthIndonesian()
                        if (startYM != null && endYM != null) {
                            (ChronoUnit.MONTHS.between(startYM, endYM) + 1).toInt()
                        } else 1
                    } else 1

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_total_during_period),
                            style = Bsb.Font.BodyS.Regular,
                            color = Bsb.Color.Text.Neutral600,
                            modifier = Modifier.weight(1f),
                        )
                        FormattedCurrencyText(
                            amount = confirmation.total * count,
                            color = Bsb.Color.Text.Neutral600,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        // Card 4: Keterangan
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Bsb.Color.Text.NeutralFff,
            border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = Bsb.Icon.sys.noteTransfer),
                        contentDescription = null,
                        tint = Bsb.Color.Primitive.Neutral950,
                        modifier = Modifier.size(Dimension.SIZE_20),
                    )
                    Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                    Text(
                        text = stringResource(R.string.label_notes),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                Text(
                    text = quote.note.ifBlank { "-" },
                    style = Bsb.Font.BodyS.Medium,
                    color = Bsb.Color.Text.Neutral900,
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        // Card 4: Rekening Sumber Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimension.SIZE_16),
            color = Bsb.Color.Text.NeutralFff,
            border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16)
            ) {
                Text(
                    text = stringResource(R.string.label_source_account),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                Text(
                    text = quote.source.ownerName.uppercase(),
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_4))

                Text(
                    text = stringResource(
                        R.string.format_bank_account_detail,
                        quote.source.bankName.ifBlank { stringResource(R.string.bank_name_full) }.uppercase(),
                        quote.source.accountNumber
                    ),
                    style = Bsb.Font.BodyS.Regular,
                    color = Bsb.Color.Text.Neutral600,
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        if (!confirmation.matchesQuote) {
            Text(
                text = stringResource(R.string.error_interbank_confirmation_mismatch),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Danger500,
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))
        }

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
            val buttonText = if (isScheduledTransfer) stringResource(R.string.action_create_schedule) else stringResource(R.string.action_transfer)
            BsbButton(
                text = buttonText,
                variant = BsbButtonVariant.PRIMARY,
                containerBrush = Bsb.Color.GradientButton.Primary,
                enabled = confirmation.matchesQuote,
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50),
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral600,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.End,
        )
    }
}

@Preview(name = "Transfer Confirmation Bottom Sheet", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun TransferConfirmationBottomSheetPreview() {
    val service = TransferServicePreviewData.options.first { it.code == TransferServiceCatalog.CODE_ONLINE }
    val amount = 1_000_000L
    val sampleQuote = TransferQuote(
        quoteId = "123",
        transferType = "014",
        serviceLabel = service.name,
        executionLabel = "Segera",
        source = TransferAccountParty(
            accountNumber = "1987212345",
            ownerName = "ROBET DAVIS CHANIAGO",
            bankName = "BANK SUMSELBABEL",
        ),
        destination = TransferAccountParty(
            name = "Muhammad Yahya",
            bankName = "Bank BCA",
            accountNumber = "7061234567",
        ),
        amount = amount,
        fee = service.fee,
        total = amount + service.fee,
        note = "Patungan futsal malam minggu ini",
        expiresIn = 300,
    )
    androidx.compose.material3.Surface {
        Column(modifier = Modifier.padding(Dimension.SIZE_24)) {
            TransferConfirmationContent(
                confirmation = TransferConfirmation(sampleQuote, service),
                isScheduledTransfer = true,
                scheduledDate = ScheduledDate(
                    frequency = ScheduledFrequency.ONCE,
                    dayOfMonth = 25,
                    dateText = "Jumat, 25 Desember 2026",
                ),
                isLoading = false,
                onConfirm = {},
            )
        }
    }
}
