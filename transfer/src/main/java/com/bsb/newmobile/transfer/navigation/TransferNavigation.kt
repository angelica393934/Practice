package com.bsb.newmobile.transfer.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.bsb.newmobile.navigation.back
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.ChooseBankDestination
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.InputRecipientDestination
import com.bsb.newmobile.navigation.destination.MpinDestination
import com.bsb.newmobile.navigation.destination.TransferAckDestination
import com.bsb.newmobile.navigation.destination.TransferDestination
import com.bsb.newmobile.navigation.destination.TransferDetailDestination
import com.bsb.newmobile.navigation.destination.TransferDraft
import com.bsb.newmobile.navigation.goTo
import com.bsb.newmobile.navigation.replaceLast
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.transfer.presentation.TransferRoute
import com.bsb.newmobile.transfer.presentation.ack.TransferAckScreenRoute
import com.bsb.newmobile.transfer.presentation.detail.TransferDetailScreenRoute
import com.bsb.newmobile.transfer.presentation.recipient.InputRecipientScreenRoute
import com.bsb.newmobile.transfer.presentation.recipient.bank.ChooseBankScreenRoute
import com.bsb.newmobile.transfer.util.constants.TransferConstants

fun EntryProviderScope<AppNavKey>.transferNavigation(
    backStack: MutableList<AppNavKey>
) {
    // The content key ignores the draft so attaching one keeps the screen and its ViewModel
    entry<TransferDestination>(clazzContentKey = { TRANSFER_CONTENT_KEY }) {
        TransferRoute(
            onNavigateBack = {
                backStack.back()
            },
            onNavigateToTransferDetail = {
                backStack.goToTransferDetail()
            },
            onNavigateToNewTransfer = {
                backStack.goTo(
                    InputRecipientDestination(
                        draft = backStack.transferDraft,
                        bankCode = TransferConstants.BSB_BANK_CODE,
                        bankName = TransferConstants.BSB_BANK_NAME,
                    )
                )
            },
            onSkipToNewTransfer = {
                backStack.replaceLast(
                    InputRecipientDestination(
                        draft = backStack.transferDraft,
                        bankCode = TransferConstants.BSB_BANK_CODE,
                        bankName = TransferConstants.BSB_BANK_NAME,
                    )
                )
            }
        )
    }

    entry<InputRecipientDestination>(clazzContentKey = { INPUT_RECIPIENT_CONTENT_KEY }) { key ->
        val viewModel: com.bsb.newmobile.transfer.presentation.recipient.InputRecipientViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()

        androidx.navigation3.runtime.result.ResultEffect<String>(resultKey = ChooseBankDestination.RESULT_KEY) { bankCode ->
            viewModel.onIntent(com.bsb.newmobile.transfer.presentation.recipient.InputRecipientIntent.SelectBankByCode(bankCode))
        }

        val initialBankCode = key.bankCode
        val initialBankName = key.bankName
        androidx.compose.runtime.LaunchedEffect(initialBankCode, initialBankName) {
            if (!initialBankCode.isNullOrBlank()) {
                viewModel.onIntent(
                    com.bsb.newmobile.transfer.presentation.recipient.InputRecipientIntent.SelectBank(
                        com.bsb.newmobile.transfer.domain.model.Bank(
                            bankCode = initialBankCode,
                            bankName = initialBankName ?: TransferConstants.BSB_BANK_NAME,
                            isSameBank = initialBankCode.equals(TransferConstants.BSB_BANK_CODE, ignoreCase = true),
                        )
                    )
                )
            }
        }

        InputRecipientScreenRoute(
            onNavigateBack = {
                backStack.back()
            },
            onNavigateToTransferDetail = { alias ->
                backStack.goToTransferDetail(alias)
            },
            onNavigateToChooseBank = {
                backStack.goTo(ChooseBankDestination)
            },
            viewModel = viewModel,
        )
    }

    entry<ChooseBankDestination> {
        val resultBus = androidx.navigation3.runtime.result.LocalResultEventBus.current
        ChooseBankScreenRoute(
            onBankSelected = { bank ->
                resultBus.sendResult(ChooseBankDestination.RESULT_KEY, bank.bankCode)
                val hasInputRecipientInStack = backStack.any { it is InputRecipientDestination }
                if (hasInputRecipientInStack) {
                    backStack.back()
                } else {
                    backStack.replaceLast(
                        InputRecipientDestination(
                            draft = backStack.transferDraft,
                            bankCode = bank.bankCode,
                            bankName = bank.bankName,
                        )
                    )
                }
            },
            onBack = {
                backStack.back()
            }
        )
    }

    entry<TransferDetailDestination> { key ->
        TransferDetailScreenRoute(
            alias = key.alias,
            draft = key.draft,
            onNavigateBack = {
                backStack.back()
            },
            onNavigateToInputRecipient = { draft ->
                backStack.backWithTransferDraft(draft)
            },
            onNavigateToMpin = { quoteId, alias ->
                backStack.goTo(MpinDestination(purpose = MpinPurpose.TRANSFER, quoteId = quoteId, alias = alias))
            },
            onNavigateToAck = { reference ->
                backStack.goTo(TransferAckDestination(reference))
            }
        )
    }

    entry<TransferAckDestination> { key ->
        val resultBus = androidx.navigation3.runtime.result.LocalResultEventBus.current
        val goHome = {
            resultBus.sendResult(TransferAckDestination.RESULT_KEY, true)
            backStack.clearAndGoTo(HomeDashboardDestination)
        }
        TransferAckScreenRoute(
            reference = key.reference,
            isCloseButtonVisible = !key.isFromMpin,
            onNavigateToHome = goHome,
            onNavigateBack = {
                if (key.isFromMpin) goHome() else backStack.back()
            }
        )
    }
}

private const val TRANSFER_CONTENT_KEY = "TransferDestination"
private const val INPUT_RECIPIENT_CONTENT_KEY = "InputRecipientDestination"

// Looks past screens like Choose Bank that sit on top of the screen holding the draft
private val MutableList<AppNavKey>.transferDraft: TransferDraft?
    get() = when (val holder =
        lastOrNull { it is TransferDestination || it is InputRecipientDestination }) {
        is TransferDestination -> holder.draft
        is InputRecipientDestination -> holder.draft
        else -> null
    }

private fun MutableList<AppNavKey>.backWithTransferDraft(draft: TransferDraft) {
    back()
    when (val current = lastOrNull()) {
        is TransferDestination -> replaceLast(current.copy(draft = draft))
        is InputRecipientDestination -> replaceLast(current.copy(draft = draft))
        else -> Unit
    }
}

private fun MutableList<AppNavKey>.goToTransferDetail(alias: String? = null) {
    val draft = transferDraft
    // The draft is consumed here so it can't refill a later transfer from the same back stack
    indices.forEach { index ->
        when (val key = this[index]) {
            is TransferDestination -> if (key.draft != null) this[index] = key.copy(draft = null)
            is InputRecipientDestination -> if (key.draft != null) this[index] =
                key.copy(draft = null)

            else -> Unit
        }
    }
    val previousDetailIndex = indexOfLast { it is TransferDetailDestination }
    if (previousDetailIndex != -1) {
        subList(previousDetailIndex, size).clear()
    }
    goTo(TransferDetailDestination(alias, draft))
}
