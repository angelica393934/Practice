package com.bsb.newmobile.coreui.screen.ack.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.core.utils.toAnnotatedCurrency
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.accordion.BsbAccordion
import com.bsb.newmobile.coreui.screen.ack.AckAdditionalInfo
import com.bsb.newmobile.coreui.screen.ack.AckFooter
import com.bsb.newmobile.coreui.screen.ack.AckFooterOptions
import com.bsb.newmobile.coreui.screen.ack.AckIntent
import com.bsb.newmobile.coreui.screen.ack.AckPreviewData
import com.bsb.newmobile.coreui.screen.ack.AckReceipt
import com.bsb.newmobile.coreui.screen.ack.AckRow
import com.bsb.newmobile.coreui.screen.ack.AckSection
import com.bsb.newmobile.coreui.screen.ack.AckStatus
import com.bsb.newmobile.coreui.screen.ack.asString
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
internal fun AckSectionContent(
    section: AckSection,
    modifier: Modifier = Modifier,
) {
    when (section) {
        is AckSection.Party -> AckPartySection(section, modifier)
        is AckSection.Details -> AckDetailsSection(section, modifier)
    }
}

@Composable
private fun AckPartySection(
    party: AckSection.Party,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AckSectionTitle(text = party.title.asString())
        Spacer(modifier = Modifier.height(Dimension.SIZE_6))
        Text(
            text = party.name,
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_2))
        Text(
            text = party.subtitle.asString(),
            style = Bsb.Font.BodyXXS.Medium,
            color = Bsb.Color.Text.Others500,
        )

        party.note?.takeIf { it.isNotBlank() }?.let { note ->
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimension.SIZE_8),
                color = Bsb.Color.State.Info50,
            ) {
                Text(
                    text = note,
                    style = Bsb.Font.BodyXS.Regular,
                    color = Bsb.Color.Text.Neutral950,
                    modifier = Modifier.padding(Dimension.SIZE_10),
                )
            }
        }
    }
}

@Composable
private fun AckDetailsSection(
    details: AckSection.Details,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AckSectionTitle(text = details.title.asString())
        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        details.rows.forEach { row ->
            when (row) {
                is AckRow.Text -> AckDetailRow(label = row.label.asString(), value = row.value.asString())
                is AckRow.Amount -> AckAmountRow(label = row.label.asString(), amount = row.amount)
            }
        }

        details.total?.let { total ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimension.SIZE_8),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = total.label.asString(),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Text(
                    text = total.amount.toAnnotatedCurrency(),
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )
            }
        }
    }
}

@Composable
private fun AckSectionTitle(text: String) {
    Text(
        text = text,
        style = Bsb.Font.BodyS.Bold,
        color = Bsb.Color.Primitive.LegacyPrimary1,
    )
}

@Composable
internal fun AckDetailRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimension.SIZE_4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Bsb.Font.BodyXS.Medium,
            color = Bsb.Color.Text.Others500,
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
        Text(
            text = value,
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
internal fun AckAmountRow(
    label: String,
    amount: Long,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimension.SIZE_4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Bsb.Font.BodyXS.Medium,
            color = Bsb.Color.Text.Others500,
        )
        Text(
            text = amount.toAnnotatedCurrency(prefix = "Rp", fontWeight = FontWeight.W400),
            style = Bsb.Font.BodyS.Medium,
            color = Bsb.Color.Text.Neutral950,
        )
    }
}

@Composable
internal fun AckFailureReason(
    reason: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimension.SIZE_12),
        color = Bsb.Color.State.Danger50,
        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Danger100),
    ) {
        Row(
            modifier = Modifier.padding(Dimension.SIZE_12),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.info),
                contentDescription = null,
                tint = Bsb.Color.Icons.Danger500,
                modifier = Modifier.size(Dimension.SIZE_18),
            )
            Spacer(modifier = Modifier.width(Dimension.SIZE_8))
            Text(
                text = reason,
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Danger500,
            )
        }
    }
}

@Composable
internal fun AckBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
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
                text = message,
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral800,
            )
        }
    }
}

@Composable
internal fun AckAdditionalInfoAccordion(
    info: AckAdditionalInfo,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    BsbAccordion(
        title = info.title.asString(),
        modifier = modifier,
        initialExpanded = initiallyExpanded,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
            info.rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = row.label.asString(),
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Others500,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = row.value.asString(),
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Neutral950,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun AckFooterButtons(
    receipt: AckReceipt,
    onIntent: (AckIntent) -> Unit,
    options: AckFooterOptions = AckFooterOptions(),
) {
    // Only a successful receipt hides "Kembali ke Beranda"; the other states would be left without it
    val isBackToHomeVisible = options.isBackToHomeVisible ||
        receipt.footer != AckFooter.ByStatus ||
        receipt.status != AckStatus.SUCCESS

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
            .padding(
                top = Dimension.SIZE_16,
                start = Dimension.SIZE_24,
                bottom = Dimension.SIZE_24,
                end = Dimension.SIZE_24
            )
    ) {
        when (receipt.footer) {
            AckFooter.Scheduled -> {
                BsbButton(
                    text = stringResource(R.string.ack_action_view_schedule_list),
                    onClick = { onIntent(AckIntent.ClickScheduledList) },
                    variant = BsbButtonVariant.PRIMARY,
                    containerBrush = Bsb.Color.GradientButton.Primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimension.SIZE_48),
                )
                Spacer(modifier = Modifier.height(Dimension.SIZE_12))
            }

            AckFooter.ByStatus -> when (receipt.status) {
                AckStatus.PENDING -> {
                    AckPillButton(
                        text = stringResource(R.string.ack_action_update_status),
                        iconRes = Bsb.Icon.sys.refreshWhite,
                        iconTint = Color.Unspecified,
                        textColor = Bsb.Color.Text.NeutralFff,
                        containerColor = Bsb.Color.BG.Brand500,
                        onClick = { onIntent(AckIntent.ClickRecheckStatus) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                }

                AckStatus.SUCCESS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                    ) {
                        AckPillButton(
                            text = stringResource(R.string.ack_action_save),
                            iconRes = Bsb.Icon.sys.saveBlue,
                            iconTint = Color.Unspecified,
                            textColor = Bsb.Color.Text.Brand500,
                            containerColor = Bsb.Color.BG.Brand50,
                            onClick = { onIntent(AckIntent.ClickSaveReceipt) },
                            modifier = Modifier.weight(1f),
                        )
                        if (options.isShareVisible) {
                            AckPillButton(
                                text = stringResource(R.string.ack_action_share),
                                iconRes = Bsb.Icon.sys.shareTransfer,
                                iconTint = Color.White,
                                textColor = Color.White,
                                containerColor = Bsb.Color.BG.Brand500,
                                onClick = { onIntent(AckIntent.ClickShareReceipt) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (options.isPayAgainVisible) {
                            BsbButton(
                                text = stringResource(R.string.ack_action_pay_again),
                                onClick = { onIntent(AckIntent.ClickPayAgain) },
                                variant = BsbButtonVariant.PRIMARY,
                                containerBrush = Bsb.Color.GradientButton.Primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(Dimension.SIZE_48),
                            )
                        }
                    }
                    if (isBackToHomeVisible) {
                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                    }
                }

                AckStatus.FAILED -> Unit
            }
        }

        if (isBackToHomeVisible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_48)
                    .clip(RoundedCornerShape(Dimension.SIZE_100))
                    .border(
                        BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Brand500),
                        shape = RoundedCornerShape(Dimension.SIZE_100),
                    )
                    .safeClickable { onIntent(AckIntent.ClickBackToHome) },
                contentAlignment = Alignment.Center,
            ) {
                AckButtonLabel(
                    text = stringResource(R.string.ack_action_back_to_home),
                    iconRes = Bsb.Icon.bottomNav.homeTransparent,
                    iconTint = Color.Unspecified,
                    textColor = Bsb.Color.Text.Brand500,
                )
            }
        }
    }
}

@Composable
private fun AckPillButton(
    text: String,
    iconRes: Int,
    iconTint: Color,
    textColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(Dimension.SIZE_48)
            .clip(RoundedCornerShape(Dimension.SIZE_100))
            .background(containerColor)
            .safeClickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        AckButtonLabel(text = text, iconRes = iconRes, iconTint = iconTint, textColor = textColor)
    }
}

@Composable
private fun AckButtonLabel(
    text: String,
    iconRes: Int,
    iconTint: Color,
    textColor: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(Dimension.SIZE_18),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
        Text(
            text = text,
            style = Bsb.Font.BodyS.Bold,
            color = textColor,
        )
    }
}

@Preview(name = "Party", showBackground = true)
@Composable
private fun AckPartySectionPreview() {
    AckComponentPreview {
        AckSectionContent(section = AckPreviewData.recipient)
    }
}

@Preview(name = "Party with note", showBackground = true)
@Composable
private fun AckPartySectionWithNotePreview() {
    AckComponentPreview {
        AckSectionContent(section = AckPreviewData.senderWithNote)
    }
}

@Preview(name = "Details with total", showBackground = true)
@Composable
private fun AckDetailsSectionPreview() {
    AckComponentPreview {
        AckSectionContent(section = AckPreviewData.details)
    }
}

@Preview(name = "Details, long value and free fee", showBackground = true)
@Composable
private fun AckDetailsSectionLongValuePreview() {
    AckComponentPreview {
        AckSectionContent(section = AckPreviewData.detailsWithLongValueAndFreeFee)
    }
}

@Preview(name = "Failure reason", showBackground = true)
@Composable
private fun AckFailureReasonPreview() {
    AckComponentPreview {
        AckFailureReason(
            reason = "Pembayaran Virtual Account gagal. Cek riwayat transaksi sebelum mencoba lagi.",
        )
    }
}

@Preview(name = "Banner", showBackground = true)
@Composable
private fun AckBannerPreview() {
    AckComponentPreview {
        AckBanner(message = "Pastikan saldo cukup sebelum pukul 06.00 WIB pada 25 Desember 2026.")
    }
}

@Preview(name = "Additional info, collapsed", showBackground = true)
@Composable
private fun AckAdditionalInfoCollapsedPreview() {
    AckComponentPreview {
        AckAdditionalInfoAccordion(info = AckPreviewData.additionalInfo)
    }
}

@Preview(name = "Additional info, expanded", showBackground = true)
@Composable
private fun AckAdditionalInfoExpandedPreview() {
    AckComponentPreview {
        AckAdditionalInfoAccordion(info = AckPreviewData.additionalInfo, initiallyExpanded = true)
    }
}

@Preview(name = "Footer, success", showBackground = true)
@Composable
private fun AckFooterSuccessPreview() {
    BsbTheme {
        AckFooterButtons(receipt = AckPreviewData.success, onIntent = {})
    }
}

@Preview(name = "Footer, success with pay again", showBackground = true)
@Composable
private fun AckFooterPayAgainPreview() {
    BsbTheme {
        AckFooterButtons(
            receipt = AckPreviewData.success,
            onIntent = {},
            options = AckFooterOptions(
                isShareVisible = false,
                isPayAgainVisible = true,
                isBackToHomeVisible = false,
            ),
        )
    }
}

@Preview(name = "Footer, pending", showBackground = true)
@Composable
private fun AckFooterPendingPreview() {
    BsbTheme {
        AckFooterButtons(receipt = AckPreviewData.pending, onIntent = {})
    }
}

@Preview(name = "Footer, failed", showBackground = true)
@Composable
private fun AckFooterFailedPreview() {
    BsbTheme {
        AckFooterButtons(receipt = AckPreviewData.failed, onIntent = {})
    }
}

@Preview(name = "Footer, scheduled", showBackground = true)
@Composable
private fun AckFooterScheduledPreview() {
    BsbTheme {
        AckFooterButtons(receipt = AckPreviewData.scheduled, onIntent = {})
    }
}

@Composable
private fun AckComponentPreview(content: @Composable () -> Unit) {
    BsbTheme {
        Box(
            modifier = Modifier
                .background(Color.White)
                .padding(Dimension.SIZE_20),
        ) {
            content()
        }
    }
}
