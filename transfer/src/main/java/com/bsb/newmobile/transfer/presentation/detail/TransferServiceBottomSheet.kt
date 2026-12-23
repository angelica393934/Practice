package com.bsb.newmobile.transfer.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.number.FormattedCurrencyText
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferServiceStatus
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServiceCatalog
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServicePreviewData
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServiceOption
import com.bsb.newmobile.transfer.presentation.detail.model.TransferServiceValue

private const val INACTIVE_CONTENT_ALPHA = 0.5f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferServiceBottomSheet(
    options: List<TransferServiceOption>,
    selectedCode: String?,
    onSelect: (TransferServiceOption) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        showDragHandle = true,
        showCloseButton = false,
        modifier = modifier,
    ) {
        TransferServiceContent(
            options = options,
            selectedCode = selectedCode,
            onSelect = onSelect,
        )
    }
}

@Composable
private fun TransferServiceContent(
    options: List<TransferServiceOption>,
    selectedCode: String?,
    onSelect: (TransferServiceOption) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.label_transfer_service),
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
        )
        options.forEach { option ->
            TransferServiceOptionCard(
                option = option,
                isSelected = option.code == selectedCode,
                onClick = { onSelect(option) },
            )
        }
        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
    }
}

@Composable
private fun TransferServiceOptionCard(
    option: TransferServiceOption,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(Dimension.SIZE_16)
    val (backgroundColor, borderColor) = when {
        option.status == TransferServiceStatus.MAINTENANCE ->
            Bsb.Color.State.Warning50 to Bsb.Color.Border.Light100
        option.status == TransferServiceStatus.COMING_SOON ->
            Bsb.Color.State.Disable50 to Bsb.Color.Border.Light200
        isSelected -> Bsb.Color.BG.Brand50 to Bsb.Color.Border.Brand500
        else -> Color.White to Bsb.Color.Border.Light200
    }
    val contentAlpha = if (option.isSelectable) 1f else INACTIVE_CONTENT_ALPHA

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
            .border(Dimension.SIZE_1, borderColor, shape)
            .then(
                if (option.isSelectable && !isSelected) Modifier.safeClickable { onClick() } else Modifier
            )
            .padding(Dimension.SIZE_16),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = option.name,
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Brand500,
                modifier = Modifier
                    .weight(1f)
                    .alpha(contentAlpha),
            )
            if (isSelected) {
                Icon(
                    painter = painterResource(id = Bsb.Icon.sys.checkCircle),
                    contentDescription = null,
                    tint = Bsb.Color.Icons.Brand500,
                    modifier = Modifier.size(Dimension.SIZE_20),
                )
            }
        }

        Column(
            modifier = Modifier.alpha(contentAlpha),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
        ) {
            option.rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(row.labelRes),
                        style = Bsb.Font.BodyS.Regular,
                        color = Bsb.Color.Text.Brand700,
                        modifier = Modifier.weight(1f),
                    )
                    when (val value = row.value) {
                        is TransferServiceValue.Amount -> FormattedCurrencyText(
                            amount = value.amount,
                            color = Bsb.Color.Text.Neutral950,
                            style = Bsb.Font.BodyS.Regular,
                            centsColor = Bsb.Color.Text.Neutral950,
                        )
                        is TransferServiceValue.Text -> ServiceValueText(
                            text = stringResource(value.res, *value.formatArgs.toTypedArray()),
                        )
                        is TransferServiceValue.Raw -> ServiceValueText(text = value.text)
                    }
                }
            }
        }

        when (option.status) {
            TransferServiceStatus.AVAILABLE -> Unit
            TransferServiceStatus.COMING_SOON -> StatusFooter(
                iconRes = Bsb.Icon.sys.infoCircle,
                iconTint = Bsb.Color.Icons.Info500,
                text = stringResource(R.string.label_coming_soon),
                textColor = Bsb.Color.Text.Info500,
            )
            TransferServiceStatus.MAINTENANCE -> StatusFooter(
                iconRes = Bsb.Icon.sys.warningTriangle,
                iconTint = Color.Unspecified,
                text = stringResource(R.string.label_under_maintenance),
                textColor = Bsb.Color.Text.Warning500,
            )
        }
    }
}

@Composable
private fun ServiceValueText(text: String) {
    Text(
        text = text,
        style = Bsb.Font.BodyS.Regular,
        color = Bsb.Color.Text.Neutral950,
        textAlign = TextAlign.End,
    )
}

@Composable
private fun StatusFooter(
    iconRes: Int,
    iconTint: Color,
    text: String,
    textColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_6),
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(Dimension.SIZE_16),
        )
        Text(
            text = text,
            style = Bsb.Font.BodyS.Medium,
            color = textColor,
        )
    }
}

@Preview(name = "Transfer Service Bottom Sheet", showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 393)
@Composable
private fun TransferServiceContentPreview() {
    Surface {
        Column(modifier = Modifier.padding(Dimension.SIZE_24)) {
            TransferServiceContent(
                options = TransferServicePreviewData.options,
                selectedCode = TransferServiceCatalog.CODE_ONLINE,
                onSelect = {},
            )
        }
    }
}

@Preview(name = "Transfer Service - Normal (not selected)", showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 393)
@Composable
private fun TransferServiceNormalPreview() {
    Surface {
        Column(modifier = Modifier.padding(Dimension.SIZE_24)) {
            TransferServiceContent(
                options = TransferServicePreviewData.options.take(1),
                selectedCode = null,
                onSelect = {},
            )
        }
    }
}
