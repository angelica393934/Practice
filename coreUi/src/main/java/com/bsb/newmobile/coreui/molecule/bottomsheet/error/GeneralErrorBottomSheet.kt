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
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.bsb.newmobile.core.error.ErrorCode
import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralErrorBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = onDismissRequest,
    dismissable: Boolean = true,
    errorCode: ErrorCode? = null,
    button: String = stringResource(R.string.try_again_button),
) {
    val title = stringResource(R.string.general_error_title)
    val desc = stringResource(R.string.general_error_desc)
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
            painter = painterResource(Bsb.Illustration.Maintenance),
            contentDescription = null,
            modifier = Modifier
                .height(Dimension.SIZE_166)
                .align(Alignment.CenterHorizontally),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = title,
            style = Bsb.Font.BodyXL.Bold,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_4))

        Text(
            text = desc,
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        // Lets support trace the report back to the failure
        if (errorCode != null) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            Text(
                text = stringResource(R.string.general_error_code, errorCode.label),
                style = Bsb.Font.BodyXS.Bold,
                color = Bsb.Color.Text.Neutral400,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.height(Dimension.SIZE_14))
    }
}

/** The sheet closes before [onRetry] runs, so a failed retry can show it again. */
@Composable
fun <R> GeneralErrorBottomSheet(
    error: GeneralError<R>,
    onRetry: (R) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val retry = error.retry
    GeneralErrorBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        onRetryClick = {
            onDismissRequest()
            retry?.let(onRetry)
        },
        errorCode = error.errorCode,
        button = stringResource(
            if (retry == null) R.string.oke_button else R.string.try_again_button
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun GeneralErrorBottomSheetPreview() {
    Surface {
        GeneralErrorBottomSheet(
            onDismissRequest = {},
        )
    }
}

private class ErrorCodePreviewProvider : PreviewParameterProvider<ErrorCode> {
    override val values = ErrorCode.entries.asSequence()
}

// One sheet per code, to compare with iOS
@Preview(showBackground = true)
@Composable
private fun GeneralErrorBottomSheetCodePreview(
    @PreviewParameter(ErrorCodePreviewProvider::class) errorCode: ErrorCode,
) {
    Surface {
        GeneralErrorBottomSheet(
            onDismissRequest = {},
            errorCode = errorCode,
        )
    }
}
