package com.bsb.newmobile.coreui.molecule.selectable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbSelectableAccountCard(
    name: String,
    bankName: String,
    accountNumber: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initials: String? = null,
    onEditClick: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    val displayInitials = initials ?: name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.take(1).uppercase() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .background(if (checked) Bsb.Color.Primitive.Secondary50 else Color.Transparent)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = Dimension.SIZE_22, vertical = Dimension.SIZE_8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_14)
    ) {
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_18)
                .background(
                    color = if (checked) Bsb.Color.Primitive.Secondary300 else Color.Transparent,
                    shape = RoundedCornerShape(Dimension.SIZE_5)
                )
                .border(
                    width = Dimension.SIZE_1_HALF,
                    color = if (checked) Bsb.Color.Border.Secondary500 else Bsb.Color.Border.Light400,
                    shape = RoundedCornerShape(Dimension.SIZE_6)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(Dimension.SIZE_12),
                    tint = Color.White
                )
            }
        }

        Box(
            modifier = Modifier
                .size(Dimension.SIZE_60)
                .background(
                    color = if (checked) Bsb.Color.Primitive.Secondary200 else Bsb.Color.BG.Brand50,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayInitials,
                style = Bsb.Font.Heading6.Bold,
                color = if (checked) Bsb.Color.Primitive.Secondary500 else Bsb.Color.Text.Brand500
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_0)
        ) {
            Text(
                text = name,
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
                maxLines = 1
            )
            Text(
                text = bankName,
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral400,
                maxLines = 1
            )
            Text(
                text = accountNumber,
                style = Bsb.Font.BodyS.Medium,
                color = Bsb.Color.Text.Neutral400,
                maxLines = 1
            )
        }

        if (!checked && onEditClick != null) {
            Box(
                modifier = Modifier
                    .size(Dimension.SIZE_24)
                    .safeClickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onEditClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.edit_account),
                    modifier = Modifier.size(Dimension.SIZE_20),
                    tint = Bsb.Color.Icons.Brand500
                )
            }
        }
    }
}

private data class AccountCardPreviewItem(
    val name: String,
    val bankName: String,
    val accountNumber: String,
    val initials: String,
    val editable: Boolean
)

@Preview(showBackground = true, widthDp = 354, heightDp = 1240)
@Composable
private fun BsbSelectableAccountCardPreview() {
    val accounts = listOf(
        AccountCardPreviewItem("Muhammad Yahya", "Bank Sumselbabel", "1988877771", "MY", false),
        AccountCardPreviewItem("Mustofa Ibrahim", "Bank Mandiri", "176619726561521", "MI", true),
        AccountCardPreviewItem("Asep Kusen", "Bank BRI", "12002764872891", "AK", true),
        AccountCardPreviewItem("Maman Driver", "Bank BRI", "12002764872891", "MD", true),
        AccountCardPreviewItem("Yanto Kebun", "Bank Sumselbabel", "1988877734", "MD", true),
        AccountCardPreviewItem("Slamet Tukang", "Bank BCA", "98642904", "ST", true)
    )
    val unselectedStates = remember { mutableStateListOf(false, false, false, false, false, false) }
    val selectedStates = remember { mutableStateListOf(true, true, true, true, true, true) }

    Surface(color = Color.White) {
        Column(
            modifier = Modifier.padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_10),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_28)
        ) {
            accounts.forEachIndexed { index, account ->
                BsbSelectableAccountCard(
                    name = account.name,
                    bankName = account.bankName,
                    accountNumber = account.accountNumber,
                    initials = account.initials,
                    checked = unselectedStates[index],
                    onCheckedChange = { unselectedStates[index] = it },
                    onEditClick = if (account.editable) ({}) else null
                )
                BsbSelectableAccountCard(
                    name = account.name,
                    bankName = account.bankName,
                    accountNumber = account.accountNumber,
                    initials = account.initials,
                    checked = selectedStates[index],
                    onCheckedChange = { selectedStates[index] = it },
                    onEditClick = if (account.editable) ({}) else null
                )
            }
        }
    }
}
