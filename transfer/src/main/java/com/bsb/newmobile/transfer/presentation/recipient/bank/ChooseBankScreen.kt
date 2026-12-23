package com.bsb.newmobile.transfer.presentation.recipient.bank

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.coreui.R as CoreUiR

@Composable
fun ChooseBankScreenRoute(
    onBankSelected: (Bank) -> Unit,
    onBack: () -> Unit,
    viewModel: ChooseBankViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ChooseBankEffect.BankSelected -> onBankSelected(effect.bank)
                is ChooseBankEffect.NavigateBack -> onBack()
            }
        }
    }

    ChooseBankScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(ChooseBankIntent.DismissGeneralError) },
        )
    }
}

@Composable
fun ChooseBankScreen(
    state: ChooseBankState,
    onIntent: (ChooseBankIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect()

    BsbLoadingDialog(isVisible = state.isLoading)

    val filteredState = state.copy(searchQuery = state.searchQuery.trim())
    val sameBanks = filteredState.sameBanks
    val otherBanks = filteredState.otherBanks

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_choose_bank),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(ChooseBankIntent.ClickBack) },
            )
        },
        containerColor = Color.White,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = Dimension.SIZE_16),
        ) {
            item {
                Spacer(modifier = Modifier.height(Dimension.SIZE_24))

                BsbInputField(
                    value = state.searchQuery,
                    onValueChange = { onIntent(ChooseBankIntent.UpdateSearchQuery(it)) },
                    placeholder = stringResource(R.string.search_bank_hint),
                    isClearTextEnable = true,
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = null,
                            tint = Bsb.Color.Icons.Neutral400,
                            modifier = Modifier.size(Dimension.SIZE_20),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))
            }

            if (sameBanks.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.label_same_bank),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                    sameBanks.forEach { bank ->
                        SameBankItemRow(
                            bank = bank,
                            onSelect = { onIntent(ChooseBankIntent.SelectBank(bank)) },
                        )
                        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                    }
                }
            }

            if (otherBanks.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                    Text(
                        text = stringResource(R.string.section_other_banks),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                }

                items(otherBanks, key = { it.bankCode }) { bank ->
                    OtherBankItemRow(
                        bank = bank,
                        onSelect = { onIntent(ChooseBankIntent.SelectBank(bank)) },
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                }
            }

            item {
                Spacer(modifier = Modifier.height(Dimension.SIZE_24))
            }
        }
    }
}

@Composable
private fun SameBankItemRow(
    bank: Bank,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(onClick = onSelect),
        shape = RoundedCornerShape(Dimension.SIZE_16),
        color = Color.White,
        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light200),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimension.SIZE_16),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(Dimension.SIZE_48)
                    .background(Bsb.Color.BG.Light50, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_bank_icon_bsb),
                    contentDescription = bank.bankName,
                    modifier = Modifier.size(Dimension.SIZE_36),
                )
            }

            Spacer(modifier = Modifier.width(Dimension.SIZE_16))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bank.bankName,
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )
                Spacer(modifier = Modifier.height(Dimension.SIZE_4))
                Text(
                    text = stringResource(R.string.label_free_transfer_fee),
                    style = Bsb.Font.BodyXXS.Medium,
                    color = Bsb.Color.Text.Success600,
                )
            }

            Icon(
                painter = painterResource(id = CoreUiR.drawable.ic_chevron_right_small),
                contentDescription = null,
                tint = Bsb.Color.Icons.Brand500,
                modifier = Modifier.size(Dimension.SIZE_20),
            )
        }
    }
}

@Composable
private fun OtherBankItemRow(
    bank: Bank,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(enabled = bank.enabled, onClick = onSelect),
        shape = RoundedCornerShape(Dimension.SIZE_16),
        color = Color.White,
        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light200),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimension.SIZE_16),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BankLogo(bankCode = bank.bankCode, logoUrl = bank.logoUrl)

            Spacer(modifier = Modifier.width(Dimension.SIZE_16))

            Text(
                text = bank.bankName,
                style = Bsb.Font.BodyS.Medium,
                color = if (bank.enabled) Bsb.Color.Text.Neutral950 else Bsb.Color.Text.Neutral400,
                modifier = Modifier.weight(1f),
            )

            Icon(
                painter = painterResource(id = CoreUiR.drawable.ic_chevron_right_small),
                contentDescription = null,
                tint = Bsb.Color.Icons.Brand500,
                modifier = Modifier.size(Dimension.SIZE_20),
            )
        }
    }
}

@Preview(name = "Choose Bank Screen", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ChooseBankScreenPreview() {
    ChooseBankScreen(
        state = ChooseBankState(),
        onIntent = {},
    )
}
