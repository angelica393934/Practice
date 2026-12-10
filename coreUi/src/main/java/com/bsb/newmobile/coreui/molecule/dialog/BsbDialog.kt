package com.bsb.newmobile.coreui.molecule.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.interaction.trackUserInteraction
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    buttonText: String = "OK",
    onButtonClick: (() -> Unit)? = null,
    buttonVariant: BsbButtonVariant = BsbButtonVariant.PRIMARY,
    buttonEnabled: Boolean = true,
    properties: DialogProperties = DialogProperties(),
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .trackUserInteraction(),
            shape = RoundedCornerShape(Dimension.SIZE_24),
            colors = CardDefaults.cardColors(
                containerColor = Bsb.Color.BG.Light50,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val hasTitle = !title.isNullOrBlank()
                val hasMessage = !message.isNullOrBlank()

                if (hasTitle) {
                    Text(
                        text = title,
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                        textAlign = TextAlign.Center,
                    )
                }

                if (hasTitle && hasMessage) {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_20))
                }

                if (hasMessage) {
                    Text(
                        text = message,
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Text.Neutral400,
                        textAlign = TextAlign.Center,
                    )
                }

                if (hasTitle || hasMessage) {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_20))
                }

                BsbButton(
                    text = buttonText,
                    onClick = onButtonClick ?: onDismissRequest,
                    variant = buttonVariant,
                    enabled = buttonEnabled,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbDialogPreview() {
    Surface(modifier = Modifier.padding(Dimension.SIZE_16)) {
        BsbDialog(
            title = stringResource(id = R.string.session_expired_title),
            message = stringResource(id = R.string.session_expired_desc),
            buttonText = stringResource(id = R.string.session_expired_button),
            onDismissRequest = {},
        )
    }
}
