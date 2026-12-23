package com.bsb.newmobile.transaction.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.result.LocalResultEventBus
import com.bsb.newmobile.coreui.screen.ack.AckFooterOptions
import com.bsb.newmobile.coreui.screen.ack.AckRoute
import com.bsb.newmobile.navigation.back
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.MpinDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountCategoryDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountPayAgain
import com.bsb.newmobile.navigation.goTo
import com.bsb.newmobile.navigation.replaceLast
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.presentation.virtualaccount.ack.VirtualAccountAckViewModel
import com.bsb.newmobile.transaction.presentation.virtualaccount.category.VirtualAccountCategoryRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.input.VirtualAccountInputRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.input.VirtualAccountInputService
import com.bsb.newmobile.transaction.presentation.virtualaccount.list.VirtualAccountListRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.VirtualAccountPaymentDetailRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.recent.VirtualAccountRecentTransactionsRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.saved.VirtualAccountSavedListRoute

fun EntryProviderScope<AppNavKey>.transactionNavigation(
    backStack: MutableList<AppNavKey>
) {
    entry<VirtualAccountCategoryDestination> {
        VirtualAccountCategoryRoute(
            onNavigateBack = {
                backStack.back()
            },
            onNavigateToRecentTransactions = {
                backStack.goTo(VirtualAccountRecentTransactionsDestination)
            },
            onNavigateToSavedList = {
                backStack.goTo(VirtualAccountSavedListDestination)
            },
            onNavigateToSearch = {
                backStack.goTo(VirtualAccountListDestination())
            },
            onNavigateToCategory = { category ->
                backStack.goTo(
                    VirtualAccountListDestination(
                        categoryId = category.id,
                        categoryName = category.name,
                    )
                )
            },
        )
    }

    entry<VirtualAccountListDestination>(
        clazzContentKey = { key -> "VirtualAccountList-${key.categoryId}" }
    ) { key ->
        VirtualAccountListRoute(
            categoryId = key.categoryId,
            categoryName = key.categoryName,
            onNavigateBack = { backStack.back() },
            onNavigateToService = { service, typedNumber ->
                backStack.goToVirtualAccountInput(service, typedNumber)
            },
        )
    }

    entry<VirtualAccountInputDestination> { key ->
        VirtualAccountInputRoute(
            service = VirtualAccountInputService(
                serviceCode = key.serviceCode,
                serviceName = key.serviceName,
                logoUrl = key.logoUrl,
                categoryIconUrl = key.categoryIconUrl,
                prefixCode = key.prefixCode,
                subscriberNumberMinLength = key.subscriberNumberMinLength,
                subscriberNumberMaxLength = key.subscriberNumberMaxLength,
            ),
            initialSubscriberNumber = key.subscriberNumber,
            savedRecipientId = key.savedRecipientId,
            onNavigateBack = {
                backStack.back()
            },
            onChangeService = { number ->
                backStack.backWithVaDraft(number)
            },
            onNavigateToPaymentConfirmation = { inquiry, alias ->
                backStack.goTo(
                    inquiry.toPaymentDetailDestination(
                        logoUrl = key.logoUrl,
                        categoryIconUrl = key.categoryIconUrl,
                        alias = alias,
                    )
                )
            },
        )
    }


    entry<VirtualAccountPaymentDetailDestination> { key ->
        VirtualAccountPaymentDetailRoute(
            destination = key,
            onNavigateBack = {
                backStack.back()
            },
            onNavigateToPaymentConfirmation = { effect ->
                backStack.goTo(key.toMpinDestination(quoteId = effect.quoteId))
            },
        )
    }


    entry<VirtualAccountRecentTransactionsDestination> {
        VirtualAccountRecentTransactionsRoute(
            onNavigateBack = {
                backStack.back()
            },
            onNavigateToNewPayment = {
                backStack.goTo(VirtualAccountListDestination())
            },
            onNavigateToReceipt = { transaction ->
                backStack.goTo(transaction.toVirtualAccountAckDestination())
            },
        )
    }

    entry<VirtualAccountSavedListDestination> {
        VirtualAccountSavedListRoute(
            onNavigateBack = {
                backStack.back()
            },
            onNavigateToNewPayment = {
                backStack.goTo(VirtualAccountListDestination())
            },
            onNavigateToPay = { item ->
                backStack.goTo(item.toVirtualAccountInputDestination())
            },
        )
    }

    entry<VirtualAccountAckDestination> { key ->
        val resultBus = LocalResultEventBus.current
        val goHome = {
            resultBus.sendResult(VirtualAccountAckDestination.RESULT_KEY, true)
            backStack.clearAndGoTo(HomeDashboardDestination)
        }
        val payAgain = key.payAgain
        AckRoute(
            id = key.transactionId,
            viewModel = hiltViewModel<VirtualAccountAckViewModel>(),
            isCloseButtonVisible = !key.isFromMpin,
            onNavigateToHome = goHome,
            onNavigateBack = {
                if (key.isFromMpin) goHome() else backStack.back()
            },
            onNavigateToPayAgain = {
                payAgain?.let { backStack.goTo(it.toVirtualAccountInputDestination()) }
            },
            // The pay again design has no Bagikan and Kembali ke Beranda
            footerOptions = if (payAgain != null) {
                AckFooterOptions(
                    isShareVisible = false,
                    isPayAgainVisible = true,
                    isBackToHomeVisible = false,
                )
            } else {
                AckFooterOptions()
            },
        )
    }
}

private fun MutableList<AppNavKey>.backWithVaDraft(subscriberNumber: String) {
    val draft = subscriberNumber.ifEmpty { null }
    back()
    when (val current = lastOrNull()) {
        is VirtualAccountListDestination -> replaceLast(current.copy(draftSubscriberNumber = draft))
        else -> goTo(VirtualAccountListDestination(draftSubscriberNumber = draft))
    }
}

private fun MutableList<AppNavKey>.goToVirtualAccountInput(
    service: VirtualAccountService,
    typedNumber: String,
    ) {
    val listIndex = indexOfLast { it is VirtualAccountListDestination }
    val list = getOrNull(listIndex) as? VirtualAccountListDestination
    val draft = list?.draftSubscriberNumber.orEmpty()
    if (list != null && draft.isNotEmpty()) {
        this[listIndex] = list.copy(draftSubscriberNumber = null)
    }
    goTo(
        VirtualAccountInputDestination(
            serviceCode = service.serviceCode,
            serviceName = service.name,
            logoUrl = service.logoUrl,
            categoryIconUrl = service.categoryIconUrl,
            prefixCode = service.format.prefixCode,
            subscriberNumberMinLength = service.format.subscriberNumberMinLength,
            subscriberNumberMaxLength = service.format.subscriberNumberMaxLength,
            subscriberNumber = typedNumber.ifEmpty { draft },
        )
    )
}

internal fun VirtualAccountSavedItem.toVirtualAccountInputDestination(): VirtualAccountInputDestination {
    val resolvedPrefix = prefixCode.ifEmpty { format.prefixCode }
    val resolvedSubscriber = subscriberNumber.ifEmpty { vaNumber.removePrefix(resolvedPrefix) }
    return VirtualAccountInputDestination(
        serviceCode = serviceCode,
        serviceName = serviceName.ifBlank { alias },
        logoUrl = logoUrl,
        categoryIconUrl = categoryIconUrl,
        prefixCode = resolvedPrefix,
        subscriberNumberMinLength = format.subscriberNumberMinLength,
        subscriberNumberMaxLength = format.subscriberNumberMaxLength,
        subscriberNumber = resolvedSubscriber,
        savedRecipientId = savedRecipientId,
    )
}

internal fun VirtualAccountTransaction.toVirtualAccountAckDestination() = VirtualAccountAckDestination(
    transactionId = transactionId,
    payAgain = VirtualAccountPayAgain(
        serviceCode = serviceCode,
        serviceName = serviceName,
        logoUrl = logoUrl,
        prefixCode = prefixCode,
        subscriberNumber = subscriberNumber,
    ).takeIf { canPayAgain },
)

internal fun VirtualAccountPayAgain.toVirtualAccountInputDestination() = VirtualAccountInputDestination(
    serviceCode = serviceCode,
    serviceName = serviceName,
    logoUrl = logoUrl,
    prefixCode = prefixCode,
    subscriberNumber = subscriberNumber,
)

// VirtualAccountMpinStrategy confirms the payment with these, then opens the ACK
internal fun VirtualAccountPaymentDetailDestination.toMpinDestination(quoteId: String) = MpinDestination(
    purpose = MpinPurpose.VIRTUAL_ACCOUNT,
    quoteId = quoteId,
    alias = alias,
    inquiryId = inquiryId,
)

private fun VirtualAccountInquiry.toPaymentDetailDestination(
    logoUrl: String,
    categoryIconUrl: String,
    alias: String?,
) = VirtualAccountPaymentDetailDestination(
    additionalInfo = additionalInfo.map { VirtualAccountInfoItem(it.label, it.value) },
    inquiryId = inquiryId,
    serviceCode = serviceCode,
    serviceName = serviceName,
    logoUrl = logoUrl,
    categoryIconUrl = categoryIconUrl,
    customerName = customerName,
    fullVaNumber = fullVaNumber,
    billingType = billingType,
    billAmount = billAmount,
    adminFee = adminFee,
    minAmount = minAmount,
    maxAmount = maxAmount,
    additionalNote = additionalNote,
    alias = alias,
)