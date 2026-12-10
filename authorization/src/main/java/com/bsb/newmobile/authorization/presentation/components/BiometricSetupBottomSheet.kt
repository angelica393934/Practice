package com.bsb.newmobile.authorization.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricSetupBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    onActivateBiometricClick: () -> Unit,
    onActivatePinClick: () -> Unit,
    onLaterClick: () -> Unit,
    modifier: Modifier = Modifier,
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
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.img_biometric),
                contentDescription = null,
                modifier = Modifier.size(width = 249.dp, height = 166.dp),
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.height(Dimension.SIZE_40))
            
            Text(
                text = "Atur Keamanan Akses Masuk",
                style = Bsb.Font.BodyM.Bold,
                color = Bsb.Color.Text.Neutral950,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(Dimension.SIZE_4))
            
            Text(
                text = "Gunakan sidik jari atau pengenalan wajah yang tersedia\ndi perangkat Anda untuk masuk ke New BSB Mobile\ndengan mudah dan aman.\n\nAnda juga bisa memilih untuk buat PIN khusus akses\nmasuk jika diperlukan.",
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Others500,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(Dimension.SIZE_40))
            
            BsbButton(
                text = "Aktifkan Biometric",
                onClick = onActivateBiometricClick,
                variant = BsbButtonVariant.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(Dimension.SIZE_10))
            
            BsbButton(
                text = "Aktifkan PIN Akses Masuk",
                onClick = onActivatePinClick,
                variant = BsbButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(Dimension.SIZE_10))
            
            BsbButton(
                text = "Lain Kali",
                onClick = onLaterClick,
                variant = BsbButtonVariant.TEXT,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun BiometricSetupBottomSheetPreview() {
    Surface {
        BiometricSetupBottomSheet(
            onDismissRequest = {},
            sheetState = rememberModalBottomSheetState(),
            onActivateBiometricClick = {},
            onActivatePinClick = {},
            onLaterClick = {}
        )
    }
}
