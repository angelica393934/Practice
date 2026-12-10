package com.bsb.newmobile.authorization.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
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
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricSuccessBottomSheet(
    onDismissRequest: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        showDragHandle = true,
        showCloseButton = false,
        title = null,
        primaryButtonText = null,
        secondaryButtonText = null
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.img_biometric),
                contentDescription = null,
                modifier = Modifier.size(width = 249.dp, height = 166.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_24))

            Text(
                text = stringResource(R.string.title_biometric_success),
                style = Bsb.Font.BodyXL.Bold,
                color = Bsb.Color.Text.Neutral950,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_8))

            Text(
                text = stringResource(R.string.message_biometric_success),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Others500,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_32))

            BsbButton(
                text = stringResource(R.string.action_explore_app),
                onClick = onExploreClick,
                variant = BsbButtonVariant.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun BiometricSuccessBottomSheetPreview() {
    Surface {
        BiometricSuccessBottomSheet(
            onDismissRequest = {},
            onExploreClick = {}
        )
    }
}

