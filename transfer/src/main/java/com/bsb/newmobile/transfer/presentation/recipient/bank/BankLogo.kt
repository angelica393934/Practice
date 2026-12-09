package com.bsb.newmobile.transfer.presentation.recipient.bank

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.util.constants.TransferConstants

@Composable
fun BankLogo(
    bankCode: String,
    modifier: Modifier = Modifier,
) {
    val code = bankCode.uppercase()
    when (code) {
        TransferConstants.BSB_BANK_CODE, "BSB" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Bsb.Color.baseColor.primary2),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "BANK\nSUMSELBABEL",
                    color = Bsb.Color.baseColor.gray50,
                    fontSize = 6.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 7.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "ALLO" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color(0xFF232323)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "allo\nbank",
                    color = Color(0xFFFFD600),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "AMAR" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(Dimension.SIZE_1, Bsb.Color.baseColor.gray200, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "amar\nbank",
                    color = Color(0xFF00A3E0),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 9.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "AZN" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(Dimension.SIZE_1, Bsb.Color.baseColor.gray200, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ANZ",
                    color = Color(0xFF004165),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "AGI" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color(0xFF13294B)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "AGI",
                    color = Color(0xFFFFCC00),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "BJB" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(Dimension.SIZE_1, Bsb.Color.baseColor.gray200, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "bank bjb",
                    color = Color(0xFF005696),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "014", "BCA" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(Dimension.SIZE_1, Bsb.Color.baseColor.gray200, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "BCA",
                    color = Color(0xFF005BAA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "008", "MANDIRI" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color(0xFF003D79)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "mandırı",
                    color = Color(0xFFF3A012),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "BALI" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color(0xFF134E27)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "BALI",
                    color = Color(0xFFFFD700),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "CIMB" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(Dimension.SIZE_1, Bsb.Color.baseColor.gray200, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "CIMB",
                    color = Color(0xFFED1C24),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        "DANAMON" -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(Dimension.SIZE_1, Bsb.Color.baseColor.gray200, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Danamon",
                    color = Color(0xFFFF7A00),
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        else -> {
            Box(
                modifier = modifier
                    .size(Dimension.SIZE_40)
                    .clip(CircleShape)
                    .background(Bsb.Color.baseColor.primary8),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = code.take(3),
                    style = Bsb.Font.text8,
                    color = Bsb.Color.baseColor.primary2,
                )
            }
        }
    }
}

