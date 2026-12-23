package com.bsb.newmobile.transfer.presentation.recipient.bank

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.transfer.util.constants.TransferConstants

@Composable
fun BankLogo(
    bankCode: String,
    modifier: Modifier = Modifier,
    logoUrl: String? = null,
) {
    val code = bankCode.uppercase()
    when {
        code == TransferConstants.BSB_BANK_CODE || code == "BSB" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Bsb.Color.BG.Brand500),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.bank_logo_bsb),
                    color = Bsb.Color.Primitive.Neutral50,
                    fontSize = TextSize.SIZE_6,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 7.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        !logoUrl.isNullOrBlank() -> {
            AsyncImage(
                model = logoUrl,
                contentDescription = null,
                placeholder = painterResource(Bsb.Icon.sys.defaultBankLogo),
                error = painterResource(Bsb.Icon.sys.defaultBankLogo),
                contentScale = ContentScale.Fit,
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape),
            )
        }
        else -> {
            Image(
                painter = painterResource(Bsb.Icon.sys.defaultBankLogo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = modifier.size(Dimension.SIZE_40),
            )
        }
    }
}
