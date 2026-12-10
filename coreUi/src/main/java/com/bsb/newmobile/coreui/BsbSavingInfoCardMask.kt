package com.bsb.newmobile.coreui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbSavingInfoCardMask(
    modifier: Modifier = Modifier,
    accountLabel: String,
    balance: String,
    accountNumber: String,
    @DrawableRes decorationRes: Int = R.drawable.bg_saving_card_logo,
    buttonText: String? = null,
    onButtonClick: (() -> Unit)? = null,
    isError: Boolean = false,
    border: BorderStroke? = null,
) {
    val cardBorder = border ?: BorderStroke(
        width = Dimension.SIZE_1,
        color = if (isError) Bsb.Color.Border.Danger500 else Bsb.Color.Border.Light100
    )
    val cardShape = RoundedCornerShape(Dimension.SIZE_12)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        color = Color.White,
        border = cardBorder
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            BsbSavingCardDecoration(decorationRes = decorationRes)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimension.SIZE_12, horizontal = Dimension.SIZE_16),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)
                ) {
                    Text(
                        text = accountLabel,
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral800
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)) {
                        val separatorIndex = balance.indexOfLast { it == '.' || it == ',' }
                        val (mainAmount, decimalPart) = if (
                            separatorIndex != -1 &&
                            separatorIndex == balance.length - 3 &&
                            balance.substring(separatorIndex + 1).all { it.isDigit() }
                        ) {
                            balance.substring(0, separatorIndex) to balance.substring(separatorIndex + 1)
                        } else {
                            balance to ""
                        }

                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = mainAmount,
                                style = Bsb.Font.BodyS.Bold,
                                color = Bsb.Color.Text.Neutral950,
                            )
                            if (decimalPart.isNotEmpty()) {
                                Text(
                                    text = decimalPart,
                                    style = Bsb.Font.BodyXXS.Medium,
                                    color = Bsb.Color.Text.Neutral300,
                                    modifier = Modifier.padding(top = Dimension.SIZE_2),
                                )
                            }
                        }

                        // Masked account number
                        Text(
                            text = accountNumber.let {
                                if (it.length > 5) {
                                    it.substring(0, 5) + "******"
                                } else {
                                    it
                                }
                            },
                            style = Bsb.Font.BodyXS.Regular,
                            color = Bsb.Color.Text.Neutral400,
                        )
                    }
                }

                if (buttonText != null && onButtonClick != null) {
                    BsbButton(
                        text = buttonText,
                        onClick = onButtonClick,
                        variant = BsbButtonVariant.SECONDARY,
                        modifier = Modifier.padding(start = Dimension.SIZE_8),
                        minHeight = Dimension.SIZE_40,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun BsbSavingInfoCardMaskPreview() {
    Surface {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)) {
            BsbSavingInfoCardMask(
                accountLabel = "Rekening Lain",
                balance = "Rp 1,245,000.00",
                accountNumber = "19872******",
                modifier = Modifier.padding(Dimension.SIZE_16)
            )
            BsbSavingInfoCardMask(
                accountLabel = "Rekening Utama",
                balance = "Rp 1,245,000.00",
                accountNumber = "19872******",
                buttonText = "Ubah",
                onButtonClick = {},
                modifier = Modifier.padding(horizontal = Dimension.SIZE_16)
            )
            BsbSavingInfoCardMask(
                accountLabel = "Rekening Utama",
                balance = "Rp 1,245,000.00",
                accountNumber = "19872******",
                buttonText = "Ubah",
                onButtonClick = {},
                isError = true,
                modifier = Modifier.padding(horizontal = Dimension.SIZE_16)
            )
        }
    }
}
