package com.bsb.newmobile.transfer.presentation.recipient

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheetButtonOrientation
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteSavedRecipientsBottomSheet(
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val colors = Bsb.Color.baseColor

    BsbLoadingDialog(isVisible = isLoading)

    BsbBottomSheet(
        onDismissRequest = onDismiss,
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismiss,
        primaryButtonText = stringResource(R.string.action_delete_now),
        onPrimaryClick = onConfirmDelete,
        primaryButtonEnabled = !isLoading,
        primaryButtonVariant = BsbButtonVariant.PRIMARY,
        secondaryButtonText = stringResource(R.string.cancel),
        onSecondaryClick = onDismiss,
        buttonOrientation = BsbBottomSheetButtonOrientation.HORIZONTAL,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)
        ) {
            Text(
                text = stringResource(R.string.title_delete_selected_account),
                style = Bsb.Font.heading3,
                color = colors.gray950,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.desc_delete_selected_account),
                style = Bsb.Font.text4,
                color = colors.gray600,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeleteSavedRecipientsBottomSheetPreview() {
    DeleteSavedRecipientsBottomSheet(
        onConfirmDelete = {},
        onDismiss = {}
    )
}
