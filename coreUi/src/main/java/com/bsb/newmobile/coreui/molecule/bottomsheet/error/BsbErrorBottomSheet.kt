package com.bsb.newmobile.coreui.molecule.bottomsheet.error

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheetButtonOrientation
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BsbErrorBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    @DrawableRes illustrationRes: Int = Bsb.Illustration.Failed,
    primaryButtonText: String? = stringResource(R.string.try_again_button),
    onPrimaryClick: (() -> Unit)? = null,
    primaryButtonVariant: BsbButtonVariant = BsbButtonVariant.PRIMARY,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    secondaryButtonVariant: BsbButtonVariant = BsbButtonVariant.SECONDARY,
    buttonOrientation: BsbBottomSheetButtonOrientation = BsbBottomSheetButtonOrientation.VERTICAL,
    showCloseButton: Boolean = false,
    showDragHandle: Boolean = false,
) {
    BsbBottomSheet(
        showDragHandle = showDragHandle,
        showCloseButton = showCloseButton,
        onCloseClick = onDismissRequest,
        primaryButtonText = primaryButtonText,
        onPrimaryClick = onPrimaryClick ?: onDismissRequest,
        primaryButtonVariant = primaryButtonVariant,
        secondaryButtonText = secondaryButtonText,
        onSecondaryClick = onSecondaryClick,
        secondaryButtonVariant = secondaryButtonVariant,
        buttonOrientation = buttonOrientation,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        FlexibleImage(
            modifier = Modifier.padding(horizontal = Dimension.SIZE_66),
            style = ImageConfig.Resource(id = illustrationRes, contentScale = ContentScale.FillWidth)
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = title,
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        if (!description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))

            Text(
                text = description,
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral400,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbErrorBottomSheetPreview() {
    Surface {
        BsbErrorBottomSheet(
            title = "Nomor Rekening Tidak Ditemukan",
            description = "Pastikan nomor rekening yang Anda masukkan valid. Coba kembali pilih bank tujuan dan masukkan nomor rekening tujuan.",
            onDismissRequest = {},
        )
    }
}