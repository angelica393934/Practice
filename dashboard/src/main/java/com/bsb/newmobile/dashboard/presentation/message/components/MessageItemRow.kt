package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.presentation.message.MessageItem
import com.bsb.newmobile.dashboard.presentation.message.MessageStatus
import java.util.Locale

@Composable
fun MessageItemRow(
    item: MessageItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .safeClickable(onClick = onClick)
            .then(modifier)
    ) {
        HorizontalDivider(
            thickness = Dimension.SIZE_0_5,
            color = Bsb.Color.Border.Light100,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = item.title,
                    style = Bsb.Font.BodyXS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                    modifier = Modifier.weight(1f)
                )

                if (item.amount > 0) {
                    Text(
                        text = buildAnnotatedString {
                            append("Rp${String.format(Locale.US, "%,d", item.amount)}")
                            withStyle(
                                SpanStyle(
                                    fontSize = TextSize.SIZE_10,
                                    baselineShift = BaselineShift.Superscript,
                                    color = Bsb.Color.Text.Others500
                                )
                            ) {
                                append("00")
                            }
                        },
                        style = Bsb.Font.BodyS.Regular,
                        color = Bsb.Color.Text.Neutral950,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(Dimension.SIZE_140)
                    )
                }
            }

            if (item.sourceAccount.isNotEmpty() || item.destinationAccount.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)) {
                        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)) {
                            Text(
                                text = stringResource(R.string.label_message_from),
                                style = Bsb.Font.BodyXS.Regular,
                                color = Bsb.Color.Text.Neutral400
                            )
                            Text(
                                text = stringResource(R.string.label_message_to),
                                style = Bsb.Font.BodyXS.Regular,
                                color = Bsb.Color.Text.Neutral400
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)) {
                            Text(
                                text = item.sourceAccount,
                                style = Bsb.Font.BodyXS.Medium,
                                color = Bsb.Color.Text.Neutral400
                            )
                            Text(
                                text = item.destinationAccount,
                                style = Bsb.Font.BodyXS.Medium,
                                color = Bsb.Color.Text.Neutral400
                            )
                        }
                    }

                    MessageStatusChip(status = item.status)
                }
            } else if (item.body.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.body,
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Neutral400,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = Dimension.SIZE_0_5,
            color = Bsb.Color.Border.Light100,
        )
    }
}

@Composable
private fun MessageStatusChip(
    status: MessageStatus,
    modifier: Modifier = Modifier,
) {
    val (labelRes, backgroundColor) = when (status) {
        MessageStatus.SUCCESS -> R.string.label_message_status_success to Bsb.Color.State.Success500
        MessageStatus.FAILED -> R.string.label_message_status_failed to Bsb.Color.Primitive.Red700
        MessageStatus.IN_PROGRESS -> R.string.label_message_status_in_progress to Bsb.Color.Primitive.Secondary600
    }

    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(Dimension.SIZE_20))
            .padding(horizontal = Dimension.SIZE_14, vertical = Dimension.SIZE_4),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(labelRes),
            style = Bsb.Font.BodyXXS.Medium,
            color = Bsb.Color.Text.NeutralFff
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MessageItemRowPreview() {
    Surface {
        MessageItemRow(
            item = MessageItem(
                id = "1",
                title = "Transfer Sesama Bank Sumsel Babel",
                sourceAccount = "19309005640",
                destinationAccount = "20309005624",
                amount = 123_456_789L,
                isDebit = true,
                status = MessageStatus.FAILED,
            ),
            onClick = {},
            modifier = Modifier.padding(horizontal = Dimension.SIZE_24)
        )
    }
}
