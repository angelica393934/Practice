package com.bsb.newmobile.dashboard.presentation.notification.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.presentation.common.appendRupiahWithCents
import com.bsb.newmobile.dashboard.presentation.message.extractAmountFromBody
import com.bsb.newmobile.dashboard.presentation.notification.NotificationRowUi

// TODO(unconfirmed): amount is parsed from the body until the API has a dedicated field (U10)
private val bodyAmountRegex = Regex("""Rp\s*([0-9]+(?:[.,][0-9]{3})*)(?:,00)?""")

internal fun formatNotificationBody(
    body: String,
    category: NotificationCategory,
    amountColor: Color,
): AnnotatedString = when (category) {
    NotificationCategory.TRANSACTION -> highlightedBody(body, amountColor)
    NotificationCategory.PROMO,
    NotificationCategory.INFO -> AnnotatedString(body)
}

private fun highlightedBody(body: String, amountColor: Color): AnnotatedString = buildAnnotatedString {
    val match = bodyAmountRegex.find(body)
    if (match == null) {
        append(body)
        return@buildAnnotatedString
    }
    append(body.substring(0, match.range.first))
    withStyle(SpanStyle(color = amountColor, fontWeight = FontWeight.Bold)) {
        appendRupiahWithCents(extractAmountFromBody("Rp${match.groupValues[1]}"), amountColor)
    }
    append(body.substring(match.range.last + 1))
}

@Composable
fun NotificationItemRow(
    item: NotificationRowUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val amountColor = Bsb.Color.Text.Success600

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (item.isRead) Bsb.Color.BG.LightFff else Bsb.Color.State.Warning50)
            .safeClickable(onClick = onClick)
            .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_40)
                .background(if (item.isRead) Bsb.Color.BG.Brand50 else Bsb.Color.BG.LightFff, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = item.iconRes),
                contentDescription = null,
                tint = Bsb.Color.Icons.Brand500,
                modifier = Modifier.size(Dimension.SIZE_24),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
        ) {
            Text(
                text = item.title,
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatNotificationBody(item.body, item.category, amountColor),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral400,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationItemRowTransactionPreview() {
    NotificationItemRow(
        item = NotificationRowUi(
            id = "1",
            category = NotificationCategory.TRANSACTION,
            title = "Pembayaran VA Berhasil",
            body = "Pembayaran sebesar Rp252.500 berhasil dari rekening utama.",
            isRead = false,
            iconRes = Bsb.Icon.sys.circleArrowUpRight,
            reference = null,
            dateGroupKey = "2026-08-29",
            dateLabel = "29 Agustus 2026",
        ),
        onClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun NotificationItemRowTopUpPreview() {
    NotificationItemRow(
        item = NotificationRowUi(
            id = "2",
            category = NotificationCategory.TRANSACTION,
            title = "Top Up DANA Berhasil",
            body = "Top up DANA sebesar Rp250.000 berhasil. Jika Anda tidak melakukan transaksi ini, hubungi 1500711.",
            isRead = true,
            iconRes = Bsb.Icon.sys.wallet,
            reference = null,
            dateGroupKey = "2026-08-29",
            dateLabel = "29 Agustus 2026",
        ),
        onClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun NotificationItemRowIncomingTransferPreview() {
    NotificationItemRow(
        item = NotificationRowUi(
            id = "3",
            category = NotificationCategory.TRANSACTION,
            title = "Transfer Masuk",
            body = "Kamu menerima Rp1.000.000 dari YAH** HUS*** ke rekening ***2490.",
            isRead = true,
            iconRes = Bsb.Icon.sys.circleArrowDownLeft,
            reference = null,
            dateGroupKey = "2026-08-28",
            dateLabel = "28 Agustus 2026",
        ),
        onClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun NotificationItemRowPromoPreview() {
    NotificationItemRow(
        item = NotificationRowUi(
            id = "4",
            category = NotificationCategory.PROMO,
            title = "Cashback 20% Top Up GoPay",
            body = "Top up min. Rp50.000, cashback maks. Rp20.000. Berlaku hingga 31 Agustus 2026.",
            isRead = false,
            iconRes = Bsb.Icon.sys.discount,
            reference = null,
            dateGroupKey = "2026-08-29",
            dateLabel = "29 Agustus 2026",
        ),
        onClick = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun NotificationItemRowInfoReadPreview() {
    NotificationItemRow(
        item = NotificationRowUi(
            id = "5",
            category = NotificationCategory.INFO,
            title = "Jadwal Pemeliharaan Sistem",
            body = "Transfer sementara tidak tersedia 30 Agustus 2026, pukul 01.00–03.00 WIB.",
            isRead = true,
            iconRes = Bsb.Icon.sys.infoCircle,
            reference = null,
            dateGroupKey = "2026-08-29",
            dateLabel = "29 Agustus 2026",
        ),
        onClick = {},
    )
}
