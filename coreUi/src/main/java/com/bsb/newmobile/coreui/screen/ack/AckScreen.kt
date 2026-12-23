package com.bsb.newmobile.coreui.screen.ack

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.divider.DashedDivider
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.screen.ack.components.AckAdditionalInfoAccordion
import com.bsb.newmobile.coreui.screen.ack.components.AckBanner
import com.bsb.newmobile.coreui.screen.ack.components.AckFailureReason
import com.bsb.newmobile.coreui.screen.ack.components.AckFooterButtons
import com.bsb.newmobile.coreui.screen.ack.components.AckSectionContent
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun AckScreen(
    state: AckState,
    snackbarHostState: SnackbarHostState,
    onIntent: (AckIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarVariant: BsbSnackbarVariant = BsbSnackbarVariant.SUCCESS,
    onClose: (() -> Unit)? = null,
    footerOptions: AckFooterOptions = AckFooterOptions(),
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)
    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                state.receipt?.let { receipt ->
                    AckFooterButtons(
                        receipt = receipt,
                        onIntent = onIntent,
                        options = footerOptions,
                    )
                }
            },
            containerColor = Color.White,
        ) { innerPadding ->
            if (state.isLoading) {
                BsbLoadingDialog(isVisible = true)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White),
                ) {
                    val receipt = state.receipt
                    if (receipt != null) {
                        Image(
                            painter = painterResource(Bsb.Background.Onboarding),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(Dimension.SIZE_160),
                            contentScale = ContentScale.FillBounds,
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .verticalScroll(scrollState),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimension.SIZE_24),
                            ) {
                                Image(
                                    painter = painterResource(Bsb.Icon.sys.bsbLogoLong),
                                    contentDescription = "Bank SumselBabel",
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = Dimension.SIZE_24)
                                        .height(Dimension.SIZE_32),
                                    contentScale = ContentScale.Fit,
                                )
                            }

                            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                            AckContent(
                                receipt = receipt,
                                modifier = Modifier.padding(horizontal = Dimension.SIZE_24),
                            )
                        }

                        // Stays put while the receipt scrolls
                        if (onClose != null) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.action_close),
                                tint = Color.Unspecified,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = Dimension.SIZE_28, end = Dimension.SIZE_24)
                                    .statusBarsPadding()
                                    .size(Dimension.SIZE_24)
                                    .clip(CircleShape)
                                    .safeClickable { onClose() },
                            )
                        }
                    }
                }
            }
        }

        BsbSnackbarHost(
            hostState = snackbarHostState,
            variant = snackbarVariant,
        )
    }
}

@Composable
private fun AckContent(
    receipt: AckReceipt,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AckCard(receipt = receipt)

        receipt.additionalInfo?.takeIf { it.rows.isNotEmpty() }?.let { info ->
            Spacer(modifier = Modifier.height(Dimension.SIZE_16))
            AckAdditionalInfoAccordion(info = info)
        }

        receipt.banners.forEach { banner ->
            Spacer(modifier = Modifier.height(Dimension.SIZE_16))
            AckBanner(message = banner.asString())
        }

        receipt.footerNote?.let { note ->
            Spacer(modifier = Modifier.height(Dimension.SIZE_16))
            Text(
                text = note.asString(),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral600,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))
    }
}

@Composable
private fun AckCard(receipt: AckReceipt) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = Dimension.SIZE_2)
            .background(Color.White)
    ) {
        Image(
            painter = painterResource(Bsb.Illustration.Watermark),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimension.SIZE_20),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(receipt.iconOverride ?: receipt.status.iconRes),
                contentDescription = null,
                modifier = Modifier.size(Dimension.SIZE_60),
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            Text(
                text = receipt.title.asString(),
                style = Bsb.Font.BodyXL.Bold,
                color = Bsb.Color.Text.Neutral950,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_6))

            Text(
                text = receipt.transactedAt,
                style = Bsb.Font.BodyXXS.Medium,
                color = Bsb.Color.Text.Others500,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_2))

            Text(
                text = stringResource(R.string.ack_label_reference, receipt.reference.ifEmpty { "-" }),
                style = Bsb.Font.BodyXXS.Medium,
                color = Bsb.Color.Text.Others500,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            receipt.failureMessage?.let { failure ->
                AckFailureReason(
                    reason = failure.asString(),
                    modifier = Modifier.padding(horizontal = Dimension.SIZE_20),
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))
            }

            receipt.sections.forEachIndexed { index, section ->
                DashedDivider()
                Spacer(modifier = Modifier.height(if (index == 0) Dimension.SIZE_16 else Dimension.SIZE_12))
                AckSectionContent(
                    section = section,
                    modifier = Modifier.padding(horizontal = Dimension.SIZE_20),
                )
                if (index != receipt.sections.lastIndex) {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                }
            }
        }
    }
}

@Preview(name = "Success", showBackground = true, heightDp = 1100)
@Composable
private fun AckScreenSuccessPreview() {
    AckScreenPreview(AckPreviewData.success)
}

@Preview(name = "Success with close button (not from MPIN)", showBackground = true, heightDp = 1100)
@Composable
private fun AckScreenWithCloseButtonPreview() {
    AckScreenPreview(AckPreviewData.success, isCloseButtonVisible = true)
}

@Preview(name = "Failed", showBackground = true, heightDp = 1100)
@Composable
private fun AckScreenFailedPreview() {
    AckScreenPreview(AckPreviewData.failed)
}

@Preview(name = "Pending", showBackground = true, heightDp = 1100)
@Composable
private fun AckScreenPendingPreview() {
    AckScreenPreview(AckPreviewData.pending)
}

@Preview(name = "Scheduled transfer", showBackground = true, heightDp = 1300)
@Composable
private fun AckScreenScheduledPreview() {
    AckScreenPreview(AckPreviewData.scheduled)
}

@Preview(name = "Receipt image", showBackground = true, widthDp = 393, heightDp = 760)
@Composable
private fun AckReceiptImagePreview() {
    AckReceiptImage(AckPreviewData.success, AckRenderOptions(includeAdditionalInfo = false))
}

@Preview(name = "Receipt image with additional info", showBackground = true, widthDp = 393, heightDp = 1100)
@Composable
private fun AckReceiptImageWithAdditionalInfoPreview() {
    AckReceiptImage(AckPreviewData.success)
}

@Composable
private fun AckScreenPreview(receipt: AckReceipt, isCloseButtonVisible: Boolean = false) {
    BsbTheme {
        AckScreen(
            state = AckState(id = receipt.id, receipt = receipt),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
            onClose = if (isCloseButtonVisible) ({}) else null,
        )
    }
}

/** Shows what Simpan / Bagikan would produce, drawn by [AckReceiptRenderer]. */
@Composable
private fun AckReceiptImage(
    receipt: AckReceipt,
    options: AckRenderOptions = AckRenderOptions(),
) {
    val context = LocalContext.current
    val bitmap = remember(receipt, options) { AckReceiptRenderer.render(context, receipt, options) }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth(),
        contentScale = ContentScale.FillWidth,
    )
}
