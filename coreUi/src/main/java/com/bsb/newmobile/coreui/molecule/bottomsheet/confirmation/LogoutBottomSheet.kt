package com.bsb.newmobile.coreui.molecule.bottomsheet.confirmation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheetButtonOrientation
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogoutBottomSheet(
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbBottomSheet(
        showDragHandle = true,
        showCloseButton = true,
        title = null,
        primaryButtonText = stringResource(R.string.action_exit),
        onPrimaryClick = onConfirmClick,
        secondaryButtonText = stringResource(R.string.action_cancel_logout),
        onSecondaryClick = onDismissRequest,
        buttonOrientation = BsbBottomSheetButtonOrientation.HORIZONTAL,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Image(
            painter = painterResource(Bsb.Illustration.Logout),
            contentDescription = null,
            modifier = Modifier
                .width(Dimension.SIZE_250)
                .align(Alignment.CenterHorizontally),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = stringResource(R.string.logout_confirmation_title),
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_4))

        Text(
            text = stringResource(R.string.logout_confirmation_description),
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LogoutBottomSheetPreview() {
    Surface {
        LogoutBottomSheet(
            onDismissRequest = {},
            onConfirmClick = {},
        )
    }
}
