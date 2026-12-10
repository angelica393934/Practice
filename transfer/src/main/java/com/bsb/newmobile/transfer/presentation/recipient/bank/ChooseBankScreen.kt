package com.bsb.newmobile.transfer.presentation.recipient.bank

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.Bank
import com.bsb.newmobile.transfer.util.constants.TransferConstants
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_20)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimension.SIZE_20),
                color = Color.White,
                border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimension.SIZE_16)
                ) {
                    Text(
                        text = stringResource(R.string.label_same_bank),
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                    val banksToDisplay = state.sameBanks.ifEmpty {
                        listOf(
                            Bank(
                                bankCode = TransferConstants.BSB_BANK_CODE,
                                bankName = stringResource(R.string.format_bank_sumselbabel, "").trim().removeSuffix("-").trim(),
                                isSameBank = true
                            )
                        )
                    }

                    banksToDisplay.forEach { bank ->
                        ChooseBankItemRow(
                            bank = bank,
                            onSelect = { onIntent(ChooseBankIntent.SelectBank(bank)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChooseBankItemRow(
    bank: Bank,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(onClick = onSelect)
            .padding(top = Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_50)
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
                style = Bsb.Font.BodyS.Medium,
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

@Preview(name = "Choose Bank Screen", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ChooseBankScreenPreview() {
    ChooseBankScreen(
        state = ChooseBankState(
            banks = listOf(
                Bank(
                    bankCode = "BSB",
                    bankName = "Bank Sumselbabel",
                    isSameBank = true
                )
            )
        ),
        onIntent = {},
    )
}
