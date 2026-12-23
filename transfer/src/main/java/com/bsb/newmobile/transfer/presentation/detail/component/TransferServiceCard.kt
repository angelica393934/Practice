package com.bsb.newmobile.transfer.presentation.detail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.atom.button.BsbChangeButton
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R

/** "Layanan Transfer" card on the transfer detail screen (interbank only). */
@Composable
fun TransferServiceCard(
    serviceName: String,
    onChangeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimension.SIZE_16),
        color = Color.White,
        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_14),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.label_transfer_service),
                    style = Bsb.Font.BodyXXS.Medium,
                    color = Bsb.Color.Text.Neutral400,
                )
                Spacer(modifier = Modifier.height(Dimension.SIZE_4))
                Text(
                    text = serviceName,
                    style = Bsb.Font.BodyS.Medium,
                    color = Bsb.Color.Text.Neutral950,
                )
            }
            BsbChangeButton(
                onClick = onChangeClick,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransferServiceCardPreview() {
    TransferServiceCard(
        serviceName = "Transfer Online",
        onChangeClick = {},
        modifier = Modifier.padding(Dimension.SIZE_16),
    )
}
