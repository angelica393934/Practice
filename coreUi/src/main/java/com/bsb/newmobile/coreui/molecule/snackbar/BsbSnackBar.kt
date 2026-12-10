package com.bsb.newmobile.coreui.molecule.snackbar

import android.view.Gravity
import android.view.Window
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

enum class BsbSnackbarVariant {
    SUCCESS,
    ERROR,
    INFO,
}

enum class BsbSnackbarPosition {
    TOP,
    BOTTOM,
}

/**
 * Snackbar rendered in its own Dialog window, so it always sits on the front-most layer
 * (above ModalBottomSheet, other dialogs, etc.).
 *
 * The window is not focusable and not touch-modal, so touches outside the snackbar
 * still reach the screen / bottom sheet underneath.
 */
@Composable
fun BsbSnackbar(
    message: String,
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    variant: BsbSnackbarVariant = BsbSnackbarVariant.SUCCESS,
    showIcon: Boolean = variant == BsbSnackbarVariant.SUCCESS,
    containerColor: Color? = null,
    contentColor: Color? = null,
    durationMs: Long? = 3000L,
    position: BsbSnackbarPosition = BsbSnackbarPosition.BOTTOM,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    // durationMs == null: the caller owns the timer (see BsbSnackbarHost).
    if (durationMs != null) {
        LaunchedEffect(visible, message) {
            if (visible) {
                delay(durationMs)
                currentOnDismiss()
            }
        }
    }

    if (!visible) return

    Dialog(
        onDismissRequest = { currentOnDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        val dialogWindow = getDialogWindow()

        SideEffect {
            dialogWindow?.let { window ->
                window.setDimAmount(0f)
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                )
                window.setBackgroundDrawableResource(android.R.color.transparent)
                window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                )
                window.setGravity(
                    when (position) {
                        BsbSnackbarPosition.TOP -> Gravity.TOP
                        BsbSnackbarPosition.BOTTOM -> Gravity.BOTTOM
                    }
                )
            }
        }

        val isTop = position == BsbSnackbarPosition.TOP

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isTop) Modifier.statusBarsPadding() else Modifier.navigationBarsPadding()),
            contentAlignment = if (isTop) Alignment.TopCenter else Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { if (isTop) -it else it },
                exit = fadeOut(tween(300)) + slideOutVertically(tween(300)) { if (isTop) -it else it },
            ) {
                BsbStatusSnackbar(
                    message = message,
                    modifier = modifier.padding(
                        horizontal = Dimension.SIZE_16,
                        vertical = Dimension.SIZE_12,
                    ),
                    variant = variant,
                    showIcon = showIcon,
                    containerColor = containerColor,
                    contentColor = contentColor,
                    trailingContent = trailingContent,
                )
            }
        }
    }
}

/**
 * Drop-in replacement for Material's SnackbarHost: keeps the `SnackbarHostState.showSnackbar(...)`
 * flow, but renders the current snackbar through [BsbSnackbar] (Dialog window, always front-most).
 */
@Composable
fun BsbSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    variant: BsbSnackbarVariant = BsbSnackbarVariant.SUCCESS,
    showIcon: Boolean = variant == BsbSnackbarVariant.SUCCESS,
    containerColor: Color? = null,
    contentColor: Color? = null,
    durationMs: Long? = 3000L,
    position: BsbSnackbarPosition = BsbSnackbarPosition.TOP,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val data = hostState.currentSnackbarData
    // Keep the last message so the text doesn't blank out while the dialog is closing.
    var lastMessage by remember { mutableStateOf("") }
    if (data != null) lastMessage = data.visuals.message

    // Keyed by the SnackbarData instance (not by the message), so every snackbar gets its own
    // timer, even when a queued one has the same text and shows right after the previous one.
    // durationMs == null means the snackbar does not dismiss automatically.
    LaunchedEffect(data, durationMs) {
        if (data != null && durationMs != null) {
            delay(durationMs.milliseconds)
            data.dismiss()
        }
    }

    BsbSnackbar(
        message = lastMessage,
        visible = data != null,
        onDismiss = { data?.dismiss() },
        modifier = modifier,
        variant = variant,
        showIcon = showIcon,
        containerColor = containerColor,
        contentColor = contentColor,
        durationMs = null,
        position = position,
        trailingContent = trailingContent,
    )
}

/** Pure visual content of the snackbar (no window). Used by [BsbSnackbar] and previews. */
@Composable
fun BsbStatusSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    variant: BsbSnackbarVariant = BsbSnackbarVariant.SUCCESS,
    showIcon: Boolean = variant == BsbSnackbarVariant.SUCCESS,
    containerColor: Color? = null,
    contentColor: Color? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val backgroundColor = containerColor ?: when (variant) {
        BsbSnackbarVariant.SUCCESS -> Bsb.Color.State.Success50
        BsbSnackbarVariant.ERROR -> Bsb.Color.State.Danger50
        BsbSnackbarVariant.INFO -> Bsb.Color.BG.Brand50
    }
    val foregroundColor = contentColor ?: when (variant) {
        BsbSnackbarVariant.SUCCESS -> Bsb.Color.Primitive.Green700
        BsbSnackbarVariant.ERROR -> Bsb.Color.Primitive.Red700
        BsbSnackbarVariant.INFO -> Bsb.Color.Primitive.LegacyPrimary1
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(Dimension.SIZE_12))
            .padding(horizontal = Dimension.SIZE_10, vertical = Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        if (showIcon) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.checkCircleSnackbar),
                contentDescription = null,
                modifier = Modifier.size(Dimension.SIZE_24),
                tint = Bsb.Color.Primitive.Green700,
            )
        }

        Text(
            text = message,
            style = Bsb.Font.BodyXS.Bold,
            color = foregroundColor,
            modifier = Modifier.weight(1f),
        )

        if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Composable
private fun getDialogWindow(): Window? =
    (LocalView.current.parent as? DialogWindowProvider)?.window

@Preview(showBackground = true)
@Composable
private fun BsbStatusSnackbarPreview() {
    BsbTheme {
        BsbStatusSnackbar(message = "Kode OTP Berhasil di Kirim")
    }
}