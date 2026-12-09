package com.bsb.newmobile.transfer.presentation.ack

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.spacer.Spacer
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.divider.DashedDivider
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Colors
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.util.CurrencyFormatter
import com.bsb.newmobile.transfer.util.TransferAckStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TransferAckScreenRoute(
    reference: String,
    isCloseButtonVisible: Boolean = true,
    onNavigateToHome: () -> Unit,
    onNavigateBack: () -> Unit = {},
    viewModel: TransferAckViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val savedReceiptMessage = stringResource(R.string.message_receipt_saved)
    val saveReceiptFailedMessage = stringResource(R.string.error_save_receipt_failed)
    val storagePermissionRequiredMessage = stringResource(R.string.error_storage_permission_required)

    var pendingReceiptToSave by remember { mutableStateOf<TransferReceipt?>(null) }

    fun performSaveReceipt(receipt: TransferReceipt) {
        coroutineScope.launch {
            isSaving = true
            val isSuccess = withContext(Dispatchers.IO) {
                TransferReceiptBitmapHelper.saveReceipt(context, receipt)
            }
            isSaving = false

            if (isSuccess) {
                snackbarHostState.showSnackbar(savedReceiptMessage)
            } else {
                snackbarHostState.showSnackbar(saveReceiptFailedMessage)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        val receipt = pendingReceiptToSave
        pendingReceiptToSave = null
        if (isGranted) {
            if (receipt != null) {
                performSaveReceipt(receipt)
            }
        } else {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(storagePermissionRequiredMessage)
            }
        }
    }

    fun handleSaveReceipt(receipt: TransferReceipt) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            performSaveReceipt(receipt)
        } else {
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED

            if (isGranted) {
                performSaveReceipt(receipt)
            } else {
                pendingReceiptToSave = receipt
                permissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    BackHandler {
        onNavigateBack()
    }

    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    LaunchedEffect(reference) {
        viewModel.onIntent(TransferAckIntent.LoadReceipt(reference))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TransferAckEffect.NavigateToHome -> onNavigateToHome()
                is TransferAckEffect.ShowToast -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
                is TransferAckEffect.SaveReceipt -> {
                    handleSaveReceipt(effect.receipt)
                }
                is TransferAckEffect.ShareReceipt -> {
                    coroutineScope.launch(Dispatchers.IO) {
                        TransferReceiptBitmapHelper.shareReceipt(context, effect.receipt)
                    }
                }
            }
        }
    }

    TransferAckScreen(
        state = state,
        isSaving = isSaving,
        snackbarHostState = snackbarHostState,
        isCloseButtonVisible = isCloseButtonVisible,
        onNavigateBack = onNavigateBack,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun TransferAckScreen(
    state: TransferAckState,
    isSaving: Boolean,
    snackbarHostState: SnackbarHostState,
    isCloseButtonVisible: Boolean = true,
    onIntent: (TransferAckIntent) -> Unit,
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            val receipt = state.receipt
            val ackStatus = receipt?.let { TransferAckStatus.from(it.status) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
                    .padding(
                        top = Dimension.SIZE_16,
                        start = Dimension.SIZE_24,
                        bottom = Dimension.SIZE_24,
                        end = Dimension.SIZE_24
                    )
            ) {
                if (ackStatus == TransferAckStatus.PENDING) {
                    // Recheck Status Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimension.SIZE_48)
                            .clip(RoundedCornerShape(Dimension.SIZE_100))
                            .background(Bsb.Color.baseColor.primary2)
                            .safeClickable { onIntent(TransferAckIntent.ClickRecheckStatus) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(Bsb.Icon.sys.refreshWhite),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(Dimension.SIZE_18),
                            )
                            Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                            Text(
                                text = stringResource(R.string.action_update_status),
                                style = Bsb.Font.button2,
                                color = Bsb.Color.baseColor.white,
                            )
                        }
                    }
                } else if (ackStatus != TransferAckStatus.FAILED) {
                    // Actions Row: Simpan & Bagikan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                    ) {
                        // Save Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(Dimension.SIZE_48)
                                .clip(RoundedCornerShape(Dimension.SIZE_100))
                                .background(Bsb.Color.baseColor.primary8)
                                .safeClickable { onIntent(TransferAckIntent.ClickSaveReceipt) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(Bsb.Icon.sys.saveBlue),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(Dimension.SIZE_18),
                                )
                                Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                                Text(
                                    text = stringResource(R.string.action_save),
                                    style = Bsb.Font.button2,
                                    color = Bsb.Color.baseColor.primary2,
                                )
                            }
                        }

                        // Share Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(Dimension.SIZE_48)
                                .clip(RoundedCornerShape(Dimension.SIZE_100))
                                .background(Bsb.Color.baseColor.primary2)
                                .safeClickable { onIntent(TransferAckIntent.ClickShareReceipt) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_share_white),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(Dimension.SIZE_18),
                                )
                                Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                                Text(
                                    text = stringResource(R.string.action_share),
                                    style = Bsb.Font.button2,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                if (ackStatus != TransferAckStatus.FAILED) {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                }

                // Back to Home Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimension.SIZE_48)
                        .clip(RoundedCornerShape(Dimension.SIZE_100))
                        .border(
                            BorderStroke(Dimension.SIZE_1, Bsb.Color.baseColor.primary2),
                            shape = RoundedCornerShape(Dimension.SIZE_100),
                        )
                        .safeClickable { onIntent(TransferAckIntent.ClickBackToHome) },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_home_cyan),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(Dimension.SIZE_18),
                        )
                        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                        Text(
                            text = stringResource(R.string.action_back_to_home),
                            style = Bsb.Font.button2,
                            color = Bsb.Color.baseColor.primary2,
                        )
                    }
                }
            }
        },
        containerColor = Color.White,
    ) { innerPadding ->
        if (state.isLoading) {
            BsbLoadingDialog(isVisible = true)
        } else {
            // Receipt Box
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
            ) {
                val receipt = state.receipt
                if (receipt != null) {
                    val ackStatus = TransferAckStatus.from(receipt.status)

                    Image(
                        painter = painterResource(com.bsb.newmobile.coreui.R.drawable.bg_onboarding),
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
                        // Header Background with Logo
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimension.SIZE_24),
                        ) {
                            // Centered Bank Logo
                            Image(
                                painter = painterResource(com.bsb.newmobile.coreui.R.drawable.ic_bsb_logo_long),
                                contentDescription = "Bank SumselBabel",
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = Dimension.SIZE_24)
                                    .height(Dimension.SIZE_32),
                                contentScale = ContentScale.Fit,
                            )
                        }

                        Spacer(Dimension.SIZE_16)

                        // White Receipt Card Container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimension.SIZE_24)
                                .shadow(elevation = Dimension.SIZE_2)
                                .background(Color.White)
                        ) {
                            // Watermark decoration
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
                                // Status Icon
                                Image(
                                    painter = painterResource(ackStatus.illustrationRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(Dimension.SIZE_60),
                                )

                                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                                // Status Title
                                Text(
                                    text = stringResource(ackStatus.titleRes),
                                    style = Bsb.Font.heading2,
                                    color = Bsb.Color.baseColor.gray950,
                                    textAlign = TextAlign.Center,
                                )

                                Spacer(modifier = Modifier.height(Dimension.SIZE_6))

                                // Date & Time
                                val formattedDate = if (receipt.transactedAt.isNotBlank() && receipt.transactedAt.all { it.isDigit() }) {
                                    val epochSeconds = receipt.transactedAt.toLongOrNull() ?: 0L
                                    val sdf = java.text.SimpleDateFormat("dd MMMM yyyy - HH:mm 'WIB'", java.util.Locale.Builder().setLanguage("id").setRegion("ID").build())
                                    sdf.format(java.util.Date(epochSeconds * 1000))
                                } else {
                                    receipt.transactedAt
                                }
                                Text(
                                    text = formattedDate,
                                    style = Bsb.Font.text7,
                                    color = Bsb.Color.baseColor.gray500,
                                    textAlign = TextAlign.Center,
                                )

                                Spacer(modifier = Modifier.height(Dimension.SIZE_2))

                                // Reference Number
                                Text(
                                    text = "Ref - ${receipt.reference.ifEmpty { "-" }}",
                                    style = Bsb.Font.text7,
                                    color = Bsb.Color.baseColor.gray500,
                                    textAlign = TextAlign.Center,
                                )

                                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                                // Failure Reason
                                if (receipt.failureReason.isNotBlank()) {
                                    AckFailureReason(
                                        reason = receipt.failureReason,
                                        modifier = Modifier.padding(horizontal = Dimension.SIZE_20),
                                    )

                                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                                }

                                DashedDivider()

                                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                                // 1. Recipient Section
                                Column(modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimension.SIZE_20)) {
                                    Text(
                                        text = stringResource(R.string.label_recipient),
                                        style = Bsb.Font.text6,
                                        color = Bsb.Color.baseColor.primary1,
                                    )
                                    Spacer(modifier = Modifier.height(Dimension.SIZE_6))
                                    Text(
                                        text = receipt.destination.name.uppercase(),
                                        style = Bsb.Font.text6,
                                        color = Bsb.Color.baseColor.gray950,
                                    )
                                    Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                                    Text(
                                        text = "${receipt.destination.bankName} - ${receipt.destination.accountNumber}",
                                        style = Bsb.Font.text7,
                                        color = Bsb.Color.baseColor.gray500,
                                    )
                                }

                                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                                DashedDivider()

                                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                                // 2. Transaction Detail Section
                                Column(modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimension.SIZE_20)) {
                                    Text(
                                        text = stringResource(R.string.label_transaction_detail),
                                        style = Bsb.Font.text6,
                                        color = Bsb.Color.baseColor.primary1,
                                    )
                                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                                    AckDetailRow(
                                        label = stringResource(R.string.label_transfer_service),
                                        value = receipt.serviceLabel,
                                    )

                                    AckAmountRow(
                                        label = stringResource(R.string.label_transfer_amount),
                                        amount = receipt.amount,
                                    )

                                    if (receipt.fee == 0L) {
                                        AckDetailRow(
                                            label = stringResource(R.string.label_service_fee),
                                            value = stringResource(R.string.label_free),
                                        )
                                    } else {
                                        AckAmountRow(
                                            label = stringResource(R.string.label_service_fee),
                                            amount = receipt.fee,
                                        )
                                    }

                                    // Total Transfer Box
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = Dimension.SIZE_8)
                                        ,
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.label_total_transfer),
                                            style = Bsb.Font.button2,
                                            color = Bsb.Color.baseColor.gray950,
                                        )

                                        val prefix = "Rp "
                                        val formatted = CurrencyFormatter.formatNumber(receipt.total)
                                        val annotatedTotal = buildAnnotatedString {
                                            append("$prefix$formatted ")
                                            withStyle(
                                                SpanStyle(
                                                    fontWeight = FontWeight.W500,
                                                    fontSize = TextSize.SIZE_8,
                                                    baselineShift = BaselineShift(0.4f)
                                                )
                                            ) {
                                                append("00")
                                            }
                                        }
                                        Text(
                                            text = annotatedTotal,
                                            style = Bsb.Font.text3,
                                            color = Bsb.Color.baseColor.gray950,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                                DashedDivider()

                                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                                // 3. Sender Section
                                Column(modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimension.SIZE_20)) {
                                    Text(
                                        text = stringResource(R.string.label_sender),
                                        style = Bsb.Font.text6,
                                        color = Bsb.Color.baseColor.primary1,
                                    )
                                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                                    Text(
                                        text = receipt.source.ownerName.uppercase(),
                                        style = Bsb.Font.text6,
                                        color = Bsb.Color.baseColor.gray950,
                                    )
                                    Spacer(modifier = Modifier.height(Dimension.SIZE_2))
                                    val sourceBankName = receipt.source.bankName.ifBlank { "Bank Sumsel Babel" }
                                    val sourceAccNumber = receipt.source.accountNumber
                                    val maskedAccountNumber = if (sourceAccNumber.length > 4) {
                                        sourceAccNumber.take(5) + "****" + sourceAccNumber.takeLast(2)
                                    } else {
                                        sourceAccNumber
                                    }
                                    Text(
                                        text = "$sourceBankName - $maskedAccountNumber",
                                        style = Bsb.Font.text7,
                                        color = Bsb.Color.baseColor.gray500,
                                    )

                                    val noteText = receipt.note.ifBlank { "-" }
                                    if (noteText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Bsb.Color.baseColor.primary8)
                                                .padding(
                                                    horizontal = Dimension.SIZE_12,
                                                    vertical = Dimension.SIZE_10
                                                ),
                                        ) {
                                            Text(
                                                text = noteText,
                                                style = Bsb.Font.text7,
                                                color = Bsb.Color.baseColor.gray950,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Start,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                        // Message below card
                        Text(
                            text = stringResource(R.string.message_valid_transaction_receipt),
                            style = Bsb.Font.caption2,
                            color = Bsb.Color.baseColor.gray500,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimension.SIZE_24),
                        )

                        Spacer(modifier = Modifier.height(Dimension.SIZE_24))
                    }


                    // Close Button
                    if (isCloseButtonVisible) {
                        Icon(
                            painter = painterResource(com.bsb.newmobile.coreui.R.drawable.ic_close),
                            contentDescription = stringResource(com.bsb.newmobile.coreui.R.string.action_close),
                            tint = Color.Unspecified,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = Dimension.SIZE_28, end = Dimension.SIZE_24)
                                .statusBarsPadding()
                                .size(Dimension.SIZE_24)
                                .clip(CircleShape)
                                .safeClickable { onNavigateBack() },
                        )
                    }
                }
                
                // Top-anchored Snackbar Host
                BsbSnackbarHost(
                    hostState = snackbarHostState,
                    variant = BsbSnackbarVariant.SUCCESS
                )

                if (isSaving) {
                    BsbLoadingDialog(isVisible = true)
                }
            }
        }
    }
}

@Composable
private fun AckFailureReason(
    reason: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimension.SIZE_8))
            .background(Bsb.Color.baseColor.red50.copy(alpha = 0.4f))
            .padding(horizontal = Dimension.SIZE_12, vertical = Dimension.SIZE_6),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_info_outline_red),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(Dimension.SIZE_16),
        )
        Text(
            text = reason,
            style = Bsb.Font.text7,
            color = Bsb.Color.baseColor.red600,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AckDetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = Dimension.SIZE_8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Bsb.Font.caption2,
            color = Bsb.Color.baseColor.gray500,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_16))
        Text(
            text = value,
            style = Bsb.Font.caption2,
            color = Bsb.Color.baseColor.gray500,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun AckAmountRow(
    label: String,
    amount: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = Dimension.SIZE_8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Bsb.Font.caption2,
            color = Bsb.Color.baseColor.gray500,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_16))

        val prefix = "Rp "
        val formatted = CurrencyFormatter.formatNumber(amount)
        val annotatedAmount = buildAnnotatedString {
            append("$prefix$formatted ")
            withStyle(
                SpanStyle(
                    fontSize = TextSize.SIZE_8,
                    baselineShift = BaselineShift(0.3f),
                    fontWeight = FontWeight.W500
                )
            ) {
                append("00")
            }
        }
        Text(
            text = annotatedAmount,
            style = Bsb.Font.caption2,
            color = Bsb.Color.baseColor.gray500,
            textAlign = TextAlign.End,
        )
    }
}

private fun createPreviewReceipt(status: String, statusLabel: String) = TransferReceipt(
    reference = "123456789012345678901234567890",
    status = status,
    statusLabel = statusLabel,
    transactedAt = "1755638400",
    transferType = "BSB",
    serviceLabel = "Transfer Sesama",
    source = TransferAccountParty(
        accountNumber = "19309****77",
        ownerName = "ROBET DAVIS CHANIAGO",
        bankName = "Bank Sumsel Babel",
    ),
    destination = TransferAccountParty(
        name = "MUHAMMAD YAHYA",
        bankName = "Bank Sumsel Babel",
        accountNumber = "1988877771",
    ),
    amount = 1000000L,
    fee = 0L,
    total = 1001000L,
    note = "Beli jajan bakso selama 1 tahun",
)

//@Preview(name = "Transfer Ack - Sukses", showBackground = true, widthDp = 393, heightDp = 852)
//@Composable
//private fun TransferAckSuccessPreview() {
//    TransferAckScreen(
//        state = TransferAckState(
//            isLoading = false,
//            receipt = createPreviewReceipt("SUCCESS", "Berhasil"),
//        ),
//        onIntent = {},
//    )
//}
//
//@Preview(name = "Transfer Ack - Gagal", showBackground = true, widthDp = 393, heightDp = 852)
//@Composable
//private fun TransferAckFailedPreview() {
//    TransferAckScreen(
//        state = TransferAckState(
//            isLoading = false,
//            receipt = createPreviewReceipt("FAILED", "Gagal"),
//        ),
//        onIntent = {},
//    )
//}
//
@Preview(name = "Transfer Ack - Dalam Proses", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun TransferAckPendingPreview() {
    TransferAckScreen(
        state = TransferAckState(
            isLoading = false,
            receipt = createPreviewReceipt("PENDING", "Dalam Proses"),
        ),
        isSaving = false,
        snackbarHostState = SnackbarHostState(),
        onIntent = {},
    )
}
