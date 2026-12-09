package com.bsb.newmobile.dashboard.presentation.bottomsheet

import android.content.Intent
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.molecule.card.BsbActionCard
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.coreui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onContactCenterClick: (() -> Unit)? = null,
    onEmailClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val contactNumber = stringResource(R.string.number_contact_center)
    val emailAddress = stringResource(R.string.email_contact_center)

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = null,
        showDragHandle = true,
        showCloseButton = true,
    ) {
        Text(
            text = stringResource(R.string.title_help_center),
            style = Bsb.Font.heading3.copy(fontWeight = FontWeight.Bold),
            color = Bsb.Color.baseColor.gray950,
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_8))

        Text(
            text = stringResource(R.string.desc_help_center),
            style = Bsb.Font.text4,
            color = Bsb.Color.baseColor.gray400,
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        BsbActionCard(
            title = stringResource(R.string.title_contact_center),
            subtitle = contactNumber,
            leadingIconRes = CoreUiR.drawable.ic_headset,
            onClick = {
                if (onContactCenterClick != null) {
                    onContactCenterClick()
                } else {
                    val intent = Intent(Intent.ACTION_DIAL, "tel:$contactNumber".toUri())
                    context.startActivity(intent)
                }
            },
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_8))

        BsbActionCard(
            title = stringResource(R.string.title_email),
            subtitle = emailAddress,
            leadingIconRes = CoreUiR.drawable.ic_mail,
            onClick = {
                if (onEmailClick != null) {
                    onEmailClick()
                } else {
                    val intent = Intent(Intent.ACTION_SENDTO, "mailto:$emailAddress".toUri())
                    context.startActivity(intent)
                }
            },
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))
    }
}

@Preview(showBackground = true)
@Composable
private fun HelpCenterBottomSheetPreview() {
    HelpCenterBottomSheet(
        onDismissRequest = {},
    )
}
