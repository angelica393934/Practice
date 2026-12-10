package com.bsb.newmobile.authorization.presentation.biometric

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.checkbox.BsbCheckbox
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BiometricActivationTncScreen(
    onBackClick: () -> Unit,
    onAcceptTnc: () -> Unit,
    modifier: Modifier = Modifier
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    var isTncAccepted by remember { mutableStateOf(false) }

    val tncItems = remember {
        listOf(
            buildAnnotatedString {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    append("Biometric Login")
                }
                append(" merupakan fitur keamanan tambahan yang memungkinkan Anda mengakses aplikasi Bank Sumsel Babel Mobile menggunakan sidik jari atau pengenalan wajah pada perangkat Anda.")
            },
            buildAnnotatedString {
                append("Anda tetap dapat menggunakan aplikasi Bank Sumsel Babel Mobile tanpa ")
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    append("Biometric Login")
                }
                append(", dengan masuk menggunakan User ID dan Password yang telah Anda buat sebelumnya.")
            },
            buildAnnotatedString {
                append("Pengguna dapat menonaktifkan Biometric Login kapan saja melalui menu Pengaturan aplikasi tanpa memengaruhi akses melalui metode login lain (User ID dan password).")
            },
            buildAnnotatedString {
                append("Anda bertanggung jawab penuh atas kebenaran, keaslian, dan kepemilikan data biometrik yang terdaftar pada ponsel Anda.")
            },
            buildAnnotatedString {
                append("Pengguna wajib memastikan biometrik yang terdaftar pada perangkat hanya milik Pengguna.")
            },
            buildAnnotatedString {
                append("Anda dapat menghubungi Call Center Bank Sumsel Babel 1500711 apabila membutuhkan informasi lebih lanjut.")
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        containerColor = Color.White,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = Dimension.SIZE_16,
                            end = Dimension.SIZE_24,
                            top = Dimension.SIZE_8,
                            bottom = Dimension.SIZE_12
                        ),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(Dimension.SIZE_40)
                            .clip(CircleShape)
                            .safeClickable(
                                role = Role.Button,
                                onClick = onBackClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_chevron_left),
                            contentDescription = stringResource(id = com.bsb.newmobile.coreui.R.string.action_back),
                            modifier = Modifier.size(Dimension.SIZE_24),
                            tint = Bsb.Color.Primitive.Neutral950
                        )
                    }

                    Spacer(modifier = Modifier.width(Dimension.SIZE_8))

                    Text(
                        text = stringResource(R.string.title_biometric_tnc),
                        style = Bsb.Font.BodyXL.Bold,
                        color = Bsb.Color.Text.Neutral950,
                        modifier = Modifier.padding(top = Dimension.SIZE_4, start = Dimension.SIZE_12),
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            val minHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimension.SIZE_24),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_24))

                Image(
                    painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_bsb_logo_long),
                    contentDescription = null,
                    modifier = Modifier.size(width = 160.dp, height = 48.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_24))

                tncItems.forEachIndexed { index, item ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${index + 1}.",
                            style = Bsb.Font.BodyS.Medium,
                            color = Bsb.Color.Text.Neutral950,
                            modifier = Modifier.width(Dimension.SIZE_20)
                        )
                        Text(
                            text = item,
                            style = Bsb.Font.BodyS.Medium,
                            color = Bsb.Color.Text.Neutral950,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (index < tncItems.lastIndex) {
                        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
                    }
                }

                Spacer(modifier = Modifier.height(Dimension.SIZE_24))

                Spacer(modifier = Modifier.weight(1f))

                BsbCheckbox(
                    checked = isTncAccepted,
                    onCheckedChange = { isTncAccepted = it },
                    text = stringResource(R.string.biometric_tnc_agreement),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_20))

                BsbButton(
                    text = stringResource(R.string.action_continue),
                    onClick = onAcceptTnc,
                    enabled = isTncAccepted,
                    variant = BsbButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_24))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BiometricActivationTncScreenPreview() {
    BiometricActivationTncScreen(
        onBackClick = {},
        onAcceptTnc = {}
    )
}

