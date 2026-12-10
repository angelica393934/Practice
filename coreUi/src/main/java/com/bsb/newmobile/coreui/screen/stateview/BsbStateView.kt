package com.bsb.newmobile.coreui.screen.stateview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbStateView(
    icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    buttonText: String? = null,
    buttonVariant: BsbButtonVariant = BsbButtonVariant.SECONDARY,
    onButtonClick: (() -> Unit)? = null,
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimension.SIZE_32, vertical = Dimension.SIZE_40),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        FlexibleImage(
            modifier = Modifier.padding(horizontal = Dimension.SIZE_66),
            style = ImageConfig.Resource(id = icon, contentScale = ContentScale.FillWidth)
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = title,
            style = Bsb.Font.BodyM.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
        )

        if (subtitle != null) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_4))
            Text(
                text = subtitle,
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral400,
                textAlign = TextAlign.Center,
            )
        }

        if (buttonText != null && onButtonClick != null) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_24))
            BsbButton(
                text = buttonText,
                onClick = onButtonClick,
                variant = buttonVariant,
            )
        }
    }
}
