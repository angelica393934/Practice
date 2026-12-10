package com.bsb.newmobile.coreui.molecule.bottomsheet.error

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionErrorBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = onDismissRequest,
    dismissable: Boolean = true,
) {
    val title = stringResource(R.string.connection_error_title)
    val desc = stringResource(R.string.connection_error_desc)
    val button = stringResource(R.string.try_again_button)
    BsbBottomSheet(
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { dismissable || it != SheetValue.Hidden },
        ),
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = dismissable),
        showDragHandle = false,
        showCloseButton = false,
        title = null,
        primaryButtonText = button,
        onPrimaryClick = onRetryClick,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Spacer(modifier = Modifier.height(Dimension.SIZE_40))
        Image(
            painter = painterResource(Bsb.Illustration.ConnectionError),
            contentDescription = null,
            modifier = Modifier
                .height(Dimension.SIZE_166)
                .align(Alignment.CenterHorizontally),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        // 2. Teks
        Text(
            text = title,
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_4))

        // 3. Deskripsi
        Text(
            text = desc,
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_14))

    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectionErrorBottomSheetPreview() {
    Surface {
        ConnectionErrorBottomSheet(
            onDismissRequest = {},
        )
    }
}