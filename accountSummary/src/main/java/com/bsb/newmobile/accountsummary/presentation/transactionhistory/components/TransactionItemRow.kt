package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import com.bsb.newmobile.accountsummary.domain.model.TransactionDirection
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.core.extensions.isNotNull
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import java.util.Locale

@Composable
fun TransactionItemRow(
    modifier: Modifier = Modifier,
    item: TransactionHistoryItem,
    onItemClick: ((TransactionHistoryItem) -> Unit)? = null,
) {
    val isCredit = item.direction == TransactionDirection.CREDIT
    val amountColor = if (isCredit) Bsb.Color.Text.Success600 else Bsb.Color.Text.Neutral950
    val sign = if (isCredit) "+ " else "- "
    val formattedNumber = String.format(Locale.US, "%,d", item.amount)

    val annotatedAmount = buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = amountColor,
                fontWeight = FontWeight.Bold,
            )
        ) {
            append("$sign Rp$formattedNumber")
        }
        withStyle(
            SpanStyle(
                color = amountColor,
                fontSize = TextSize.SIZE_10,
                fontWeight = FontWeight.Normal,
                baselineShift = BaselineShift(0.3f),
            )
        ) {
            append("00")
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(
                enabled = onItemClick.isNotNull(),
                role = Role.Button,
                onClick = { onItemClick?.let { it(item) } },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(Dimension.SIZE_40)
                    .background(
                        color = if (isCredit) Bsb.Color.State.Success50 else Bsb.Color.State.Danger50,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(
                        id = if (isCredit) R.drawable.ic_arrow_downward else R.drawable.ic_arrow_upward
                    ),
                    contentDescription = if (isCredit) "Uang Masuk" else "Uang Keluar",
                    modifier = Modifier.size(Dimension.SIZE_24),
                    tint = if (isCredit) Bsb.Color.Primitive.Green500 else Bsb.Color.Icons.Danger500,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = Dimension.SIZE_12),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_2),
            ) {
                if (item.title.isNotEmpty()) {
                    Text(
                        text = item.title,
                        style = Bsb.Font.BodyS.Medium,
                        color = Bsb.Color.Text.Neutral950,
                    )
                }

                if (item.description.isNotBlank()) {
                    Text(
                        text = item.description,
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral400,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Dimension.SIZE_2),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isCredit) "Uang Masuk" else "Uang Keluar",
                        style = Bsb.Font.BodyXXS.Medium,
                        color = Bsb.Color.Text.Neutral400,
                    )

                    Text(
                        text = annotatedAmount,
                        style = Bsb.Font.BodyM.Bold,
                    )
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = Dimension.SIZE_24),
            thickness = Dimension.SIZE_1,
            color = Bsb.Color.Border.Light100,
        )
    }
}
