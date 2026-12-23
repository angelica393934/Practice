package com.bsb.newmobile.transaction.presentation.virtualaccount.saved.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.atom.image.model.ImageSize
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem

private val SavedCardShape = RoundedCornerShape(Bsb.Radius.Large)
private val SAVED_LOGO_SIZE = Dimension.SIZE_48

@Composable
internal fun VirtualAccountSavedItemCard(
    item: VirtualAccountSavedItem,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SavedCardShape)
            .border(Dimension.SIZE_1, Bsb.Color.Border.Light100, SavedCardShape)
            .background(Color.White)
            .safeClickable(onClick = onClick)
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VirtualAccountSavedLogo(
            logoUrl = item.logoUrl,
            destinationName = item.serviceName.ifBlank { item.alias },
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.alias,
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.customerName.isNotBlank()) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                Text(
                    text = item.customerName,
                    style = Bsb.Font.BodyXS.Regular,
                    color = Bsb.Color.Text.Neutral400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(Dimension.SIZE_2))
            Text(
                text = item.vaNumber,
                style = Bsb.Font.BodyXS.Medium,
                color = Bsb.Color.Text.Neutral600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
        SavedItemActionIcon(
            iconRes = Bsb.Icon.sys.pencil,
            contentDescription = stringResource(R.string.action_va_saved_edit),
            tint = Bsb.Color.Icons.Brand500,
            onClick = onEditClick,
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_4))
        SavedItemActionIcon(
            iconRes = Bsb.Icon.sys.trash,
            contentDescription = stringResource(R.string.action_va_saved_delete),
            tint = Bsb.Color.Icons.Danger500,
            onClick = onDeleteClick,
        )
    }
}

@Composable
internal fun VirtualAccountSavedLogo(
    logoUrl: String,
    destinationName: String,
    modifier: Modifier = Modifier,
    size: Dp = SAVED_LOGO_SIZE,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        BsbInitialAvatar(
            name = destinationName,
            size = size,
        )
        if (logoUrl.isNotBlank()) {
            FlexibleImage(
                style = ImageConfig.Url(
                    url = logoUrl,
                    contentDescription = destinationName,
                    contentScale = ContentScale.Fit,
                    size = ImageSize.Fixed(size, size),
                ),
            )
        }
    }
}

@Composable
private fun SavedItemActionIcon(
    iconRes: Int,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(Dimension.SIZE_32)
            .safeClickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(Dimension.SIZE_24),
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountSavedItemCardPreview() {
    VirtualAccountSavedItemCard(
        item = VirtualAccountSavedItem(
            savedRecipientId = "SAV-883920",
            alias = "Pajak Rumah Belitung",
            serviceCode = "VA_PAJAK_BELITUNG",
            serviceName = "Pajak Daerah Belitung",
            categoryId = "CAT_PAJAK_DAERAH",
            categoryName = "Pajak Daerah",
            vaNumber = "905328000123456",
            prefixCode = "90532",
            subscriberNumber = "8000123456",
            customerName = "BUDI SANTOSO",
            billerReference = "BILL-BLT-202612-8821",
            format = VirtualAccountFormat(
                prefixCode = "90532",
                fullNumberLengths = listOf(15),
                subscriberNumberMinLength = 10,
                subscriberNumberMaxLength = 10,
                stripPrefixOnceOnly = true,
                inputHint = "Masukkan 10 digit nomor pelanggan",
            ),
        ),
        onClick = {},
        onEditClick = {},
        onDeleteClick = {},
        modifier = Modifier.padding(Dimension.SIZE_16),
    )
}
