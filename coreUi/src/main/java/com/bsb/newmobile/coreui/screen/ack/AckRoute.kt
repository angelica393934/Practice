package com.bsb.newmobile.coreui.screen.ack

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The reusable ACK screen with its effects (save, share, navigation). Each feature calls it from
 * its own nav entry with its own [AckViewModel] subclass, e.g.
 * `AckRoute(id = key.reference, viewModel = hiltViewModel<TransferAckViewModel>(), …)`.
 *
 * [isCloseButtonVisible] shows the top-right close button, which calls [onNavigateBack]. Hide it
 * when the ACK ends a payment flow (after MPIN), where only the footer buttons should lead away.
 *
 * [footerOptions] picks the footer buttons of a successful receipt; "Bayar Lagi" calls
 * [onNavigateToPayAgain].
 */
@Composable
fun AckRoute(
    id: String,
    viewModel: AckViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToScheduledList: () -> Unit = {},
    onNavigateToPayAgain: () -> Unit = {},
    isCloseButtonVisible: Boolean = true,
    footerOptions: AckFooterOptions = AckFooterOptions(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarVariant by remember { mutableStateOf(BsbSnackbarVariant.SUCCESS) }
    val savedReceiptMessage = stringResource(R.string.ack_message_receipt_saved)
    val saveReceiptFailedMessage = stringResource(R.string.ack_error_save_receipt_failed)
    val storagePermissionRequiredMessage = stringResource(R.string.ack_error_storage_permission_required)

    var pendingReceiptToSave by remember { mutableStateOf<AckReceipt?>(null) }

    fun showSnackbar(message: String, variant: BsbSnackbarVariant) {
        coroutineScope.launch {
            snackbarVariant = variant
            snackbarHostState.showSnackbar(message)
        }
    }

    fun performSaveReceipt(receipt: AckReceipt) {
        coroutineScope.launch {
            val isSuccess = withContext(Dispatchers.IO) {
                AckReceiptRenderer.saveReceipt(context, receipt)
            }
            if (isSuccess) {
                showSnackbar(savedReceiptMessage, BsbSnackbarVariant.SUCCESS)
            } else {
                showSnackbar(saveReceiptFailedMessage, BsbSnackbarVariant.ERROR)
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
            showSnackbar(storagePermissionRequiredMessage, BsbSnackbarVariant.ERROR)
        }
    }

    fun handleSaveReceipt(receipt: AckReceipt) {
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

    LaunchedEffect(id) {
        viewModel.onIntent(AckIntent.LoadReceipt(id))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AckEffect.NavigateToHome -> onNavigateToHome()
                is AckEffect.NavigateToScheduledList -> onNavigateToScheduledList()
                is AckEffect.NavigateToPayAgain -> onNavigateToPayAgain()
                is AckEffect.ShowToast -> showSnackbar(effect.message, BsbSnackbarVariant.ERROR)
                is AckEffect.SaveReceipt -> handleSaveReceipt(effect.receipt)
                is AckEffect.ShareReceipt -> {
                    coroutineScope.launch(Dispatchers.IO) {
                        AckReceiptRenderer.shareReceipt(context, effect.receipt)
                    }
                }
            }
        }
    }

    AckScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        snackbarVariant = snackbarVariant,
        onIntent = viewModel::onIntent,
        onClose = if (isCloseButtonVisible) onNavigateBack else null,
        footerOptions = footerOptions,
    )
}
