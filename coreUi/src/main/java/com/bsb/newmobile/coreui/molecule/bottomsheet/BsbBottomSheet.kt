package com.bsb.newmobile.coreui.molecule.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.interaction.trackUserInteraction
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

enum class BsbBottomSheetButtonOrientation {
    VERTICAL,
    HORIZONTAL,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BsbBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    properties: ModalBottomSheetProperties = ModalBottomSheetDefaults.properties,
    title: String? = null,
    showDragHandle: Boolean = true,
    showCloseButton: Boolean = true,
    onCloseClick: (() -> Unit)? = null,
    primaryButtonText: String? = null,
    onPrimaryClick: (() -> Unit)? = null,
    primaryButtonEnabled: Boolean = true,
    primaryButtonVariant: BsbButtonVariant = BsbButtonVariant.PRIMARY,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    secondaryButtonEnabled: Boolean = true,
    secondaryButtonVariant: BsbButtonVariant = BsbButtonVariant.SECONDARY,
    buttonOrientation: BsbBottomSheetButtonOrientation = BsbBottomSheetButtonOrientation.VERTICAL,
    contentPadding: PaddingValues =
        PaddingValues(
            start = Dimension.SIZE_24,
            top = Dimension.SIZE_16,
            end = Dimension.SIZE_24,
            bottom = Dimension.SIZE_24,
        ),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        properties = properties,
        modifier = modifier,
        containerColor = Bsb.Color.BG.LightFff,
        dragHandle = null,
        shape =
            RoundedCornerShape(
                topStart = Dimension.SIZE_24,
                topEnd = Dimension.SIZE_24,
            ),
    ) {
        Column(
            modifier =
                Modifier
                    .trackUserInteraction()
                    .fillMaxWidth()
                    .padding(contentPadding),
        ) {
            // Header Section
            if (showDragHandle || !title.isNullOrBlank() || showCloseButton) {
                val headerHeight = if (!title.isNullOrBlank()) Dimension.SIZE_48 else Dimension.SIZE_32
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(headerHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    if (showDragHandle && title.isNullOrBlank()) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_line),
                            contentDescription = null,
                            modifier =
                                Modifier.size(
                                    width = Dimension.SIZE_60,
                                    height = Dimension.SIZE_4,
                                ),
                            tint = Bsb.Color.Icons.Neutral400,
                        )
                    }

                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title,
                            style = Bsb.Font.BodyM.Bold,
                            color = Bsb.Color.Text.Neutral950,
                            textAlign = TextAlign.Center,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimension.SIZE_48),
                        )
                    }

                    if (showCloseButton) {
                        Box(
                            modifier =
                                Modifier
                                    .size(Dimension.SIZE_26)
                                    .align(Alignment.CenterEnd)
                                    .safeClickable(
                                        role = Role.Button,
                                        onClick = onCloseClick ?: onDismissRequest,
                                    ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = stringResource(R.string.action_close),
                                modifier = Modifier.size(Dimension.SIZE_24),
                                tint = Bsb.Color.Primitive.Neutral950,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Dimension.SIZE_16))
            }

            // Custom Content
            content()

            val hasPrimary = !primaryButtonText.isNullOrBlank()
            val hasSecondary = !secondaryButtonText.isNullOrBlank()

            if (hasPrimary || hasSecondary) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                if (hasPrimary && hasSecondary) {
                    if (buttonOrientation == BsbBottomSheetButtonOrientation.HORIZONTAL) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_18),
                        ) {
                            BsbButton(
                                text = secondaryButtonText,
                                onClick = onSecondaryClick ?: {},
                                variant = secondaryButtonVariant,
                                enabled = secondaryButtonEnabled,
                                modifier = Modifier.weight(1f),
                            )
                            BsbButton(
                                text = primaryButtonText,
                                onClick = onPrimaryClick ?: {},
                                variant = primaryButtonVariant,
                                enabled = primaryButtonEnabled,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_14),
                        ) {
                            BsbButton(
                                text = primaryButtonText,
                                onClick = onPrimaryClick ?: {},
                                variant = primaryButtonVariant,
                                enabled = primaryButtonEnabled,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            BsbButton(
                                text = secondaryButtonText,
                                onClick = onSecondaryClick ?: {},
                                variant = secondaryButtonVariant,
                                enabled = secondaryButtonEnabled,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else if (hasPrimary) {
                    BsbButton(
                        text = primaryButtonText,
                        onClick = onPrimaryClick ?: {},
                        variant = primaryButtonVariant,
                        enabled = primaryButtonEnabled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    BsbButton(
                        text = secondaryButtonText!!,
                        onClick = onSecondaryClick ?: {},
                        variant = secondaryButtonVariant,
                        enabled = secondaryButtonEnabled,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun BsbBottomSheetPreview() {
    Surface {
        BsbBottomSheet(
            onDismissRequest = {},
            title = "Masuk",
            primaryButtonText = "Lanjutkan",
            secondaryButtonText = "Atur Ulang",
            buttonOrientation = BsbBottomSheetButtonOrientation.HORIZONTAL,
        ) {
            Text(
                text = "Pilih opsi atau masukkan kredensial Anda untuk melanjutkan ke aplikasi banking.",
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral600,
            )
        }
    }
}
