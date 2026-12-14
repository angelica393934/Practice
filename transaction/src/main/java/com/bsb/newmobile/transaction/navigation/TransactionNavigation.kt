package com.bsb.newmobile.transaction.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.result.LocalResultEventBus
import com.bsb.newmobile.coreui.screen.ack.AckRoute
import com.bsb.newmobile.navigation.back
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountCategoryDestination
import com.bsb.newmobile.navigation.goTo
import com.bsb.newmobile.navigation.replaceLast
import com.bsb.newmobile.transaction.domain.model.VirtualAccountInquiry
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.presentation.virtualaccount.ack.VirtualAccountAckViewModel
import com.bsb.newmobile.transaction.presentation.virtualaccount.category.VirtualAccountCategoryRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.input.VirtualAccountInputRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.input.VirtualAccountInputService
import com.bsb.newmobile.transaction.presentation.virtualaccount.list.VirtualAccountListRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.payment.VirtualAccountPaymentDetailRoute
import com.bsb.newmobile.transaction.presentation.virtualaccount.recent.VirtualAccountRecentTransactionsRoute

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
            // TODO(va-saved-list): navigate once the VA saved list screen exists
            onNavigateToSavedList = {},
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
            onNavigateToService = { service -> backStack.goToVirtualAccountInput(service) },
        )
    }

    entry<VirtualAccountInputDestination> { key ->
        VirtualAccountInputRoute(
            service = VirtualAccountInputService(
                serviceCode = key.serviceCode,
                serviceName = key.serviceName,
                logoUrl = key.logoUrl,
                prefixCode = key.prefixCode,
                subscriberNumberMinLength = key.subscriberNumberMinLength,
                subscriberNumberMaxLength = key.subscriberNumberMaxLength,
            ),
            initialSubscriberNumber = key.subscriberNumber,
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
            // TODO(va-payment-confirmation): buka konfirmasi / OTP / MPIN setelah screen-nya ada
            onNavigateToPaymentConfirmation = { },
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
            // TODO(va-input): open the VA number input prefilled with the transaction's VA number
            onNavigateToPayAgain = {},
        )
    }

    entry<VirtualAccountAckDestination> { key ->
        val resultBus = LocalResultEventBus.current
        val goHome = {
            resultBus.sendResult(VirtualAccountAckDestination.RESULT_KEY, true)
            backStack.clearAndGoTo(HomeDashboardDestination)
        }
        AckRoute(
            id = key.transactionId,
            viewModel = hiltViewModel<VirtualAccountAckViewModel>(),
            isCloseButtonVisible = !key.isFromMpin,
            onNavigateToHome = goHome,
            onNavigateBack = {
                if (key.isFromMpin) goHome() else backStack.back()
            },
        )
    }
}
// Kembali ke daftar layanan sambil menitipkan nomor yang sudah diketik
private fun MutableList<AppNavKey>.backWithVaDraft(subscriberNumber: String) {
    val draft = subscriberNumber.ifEmpty { null }
    back()
    when (val current = lastOrNull()) {
        is VirtualAccountListDestination -> replaceLast(current.copy(draftSubscriberNumber = draft))
        // Halaman input dibuka tanpa daftar di bawahnya (mis. "Bayar Lagi"), buka daftar pencarian
        else -> goTo(VirtualAccountListDestination(draftSubscriberNumber = draft))
    }
}

// Draft dipakai sekali: dibawa ke halaman input baru lalu dihapus dari daftar
private fun MutableList<AppNavKey>.goToVirtualAccountInput(service: VirtualAccountService) {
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
            prefixCode = service.format.prefixCode,
            subscriberNumberMinLength = service.format.subscriberNumberMinLength,
            subscriberNumberMaxLength = service.format.subscriberNumberMaxLength,
            subscriberNumber = draft,
        )
    )
}

private fun VirtualAccountInquiry.toPaymentDetailDestination(
    logoUrl: String,
    alias: String?,
) = VirtualAccountPaymentDetailDestination(
    inquiryId = inquiryId,
    serviceCode = serviceCode,
    serviceName = serviceName,
    logoUrl = logoUrl,
    customerName = customerName,
    fullVaNumber = fullVaNumber,
    billingType = billingType,
    billAmount = billAmount,
    adminFee = adminFee,
    minAmount = minAmount,
    maxAmount = maxAmount,
    alias = alias,
)