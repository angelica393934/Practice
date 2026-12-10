package com.bsb.newmobile.transfer.presentation.recipient.bank

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.atom.image.model.ImageSize
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.screen.stateview.BsbStateView
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.coreui.R as coreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseBankBottomSheet(
    onBankSelected: (Bank) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChooseBankViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BsbLoadingDialog(isVisible = state.isLoading)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ChooseBankEffect.BankSelected -> onBankSelected(effect.bank)
                ChooseBankEffect.NavigateBack -> onDismiss()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(
            topStart = Dimension.SIZE_24,
            topEnd = Dimension.SIZE_24,
        ),
        modifier = modifier,
    ) {
        ChooseBankBottomSheetContent(
            state = state,
            onSearchQueryChange = { viewModel.onIntent(ChooseBankIntent.UpdateSearchQuery(it)) },
            onBankSelected = onBankSelected,
            onDismiss = onDismiss,
        )
    }

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(ChooseBankIntent.DismissGeneralError) },
        )
    }
}

@Composable
fun BankItemRow(
    bank: Bank,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(enabled = bank.enabled, onClick = onSelect)
            .padding(vertical = Dimension.SIZE_10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // TODO Uncomment when API Ready
//        FlexibleImage(
//            modifier = Modifier.clip(CircleShape),
//            style = ImageConfig.Url(
//                url = bank.logoUrl,
//                size = ImageSize.Fixed(width = Dimension.SIZE_50, height = Dimension.SIZE_50)
//            )
//        )

        FlexibleImage(
            modifier = Modifier.clip(CircleShape),
            style = ImageConfig.Resource(
                id = R.drawable.img_bank_icon_bsb,
                size = ImageSize.Fixed(width = Dimension.SIZE_50, height = Dimension.SIZE_50)
            )
        )

        Spacer(modifier = Modifier.width(Dimension.SIZE_16))

        Text(
            text = bank.bankName,
            style = Bsb.Font.BodyM.Medium,
            color = if (bank.enabled) Bsb.Color.Text.Neutral950 else Bsb.Color.Text.Neutral400,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ChooseBankBottomSheetContent(
    state: ChooseBankState,
    onSearchQueryChange: (String) -> Unit,
    onBankSelected: (Bank) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimension.SIZE_24)
            .navigationBarsPadding(),
    ) {
        Spacer(modifier = Modifier.height(Dimension.SIZE_12))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_32),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(width = Dimension.SIZE_48, height = Dimension.SIZE_4)
                    .clip(RoundedCornerShape(Dimension.SIZE_100))
                    .background(Bsb.Color.Border.Light400),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(Dimension.SIZE_24)
                    .safeClickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = onDismiss,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(Bsb.Icon.sys.closeBlack),
                    contentDescription = null,
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        // Search Box
        BsbInputField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = stringResource(R.string.hint_search),
            isClearTextEnable = true,
            singleLine = true,
            contentPadding = PaddingValues(
                horizontal = Dimension.SIZE_16,
                vertical = Dimension.SIZE_10
            ),
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(R.string.hint_search),
                    tint = Bsb.Color.Icons.Neutral400,
                    modifier = Modifier.size(Dimension.SIZE_20),
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_44),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_20))

        if (!state.isLoading) {
            val hasSameBanks = state.sameBanks.isNotEmpty()
            val hasOtherBanks = state.otherBanks.isNotEmpty()

            if (!hasSameBanks && !hasOtherBanks) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    BsbStateView(
                        icon = Bsb.Illustration.Empty.filter,
                        title = stringResource(coreUiR.string.title_empty_filter),
                        subtitle = stringResource(coreUiR.string.message_empty_filter)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                ) {
                    if (hasSameBanks) {
                        item {
                            Text(
                                text = stringResource(R.string.label_same_bank),
                                style = Bsb.Font.BodyM.Bold,
                                color = Bsb.Color.Text.Neutral950,
                                modifier = Modifier.padding(bottom = Dimension.SIZE_12),
                            )
                        }
                        items(state.sameBanks, key = { it.bankCode }) { bank ->
                            BankItemRow(
                                bank = bank,
                                onSelect = { onBankSelected(bank) },
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                        }
                    }

                    if (hasOtherBanks) {
                        item {
                            Text(
                                text = stringResource(R.string.section_other_banks),
                                style = Bsb.Font.BodyM.Bold,
                                color = Bsb.Color.Text.Neutral950,
                                modifier = Modifier.padding(bottom = Dimension.SIZE_12),
                            )
                        }
                        items(state.otherBanks, key = { it.bankCode }) { bank ->
                            BankItemRow(
                                bank = bank,
                                onSelect = { onBankSelected(bank) },
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(Dimension.SIZE_24))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Choose Bank Bottom Sheet", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ChooseBankBottomSheetPreview() {
    ChooseBankBottomSheetContent(
        state = ChooseBankState(),
        onSearchQueryChange = {},
        onBankSelected = { _ -> },
        onDismiss = {},
    )
}
