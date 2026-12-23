package com.bsb.newmobile.dashboard.presentation.home

import androidx.lifecycle.viewModelScope
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.dashboard.domain.usecase.GetMessageUnreadCountUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetPromosUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetUnreadNotificationCountUseCase
import com.bsb.newmobile.shared.domain.usecase.ActivateBiometricUseCase
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCase
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCase
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCase
import com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@HiltViewModel
class HomeDashboardViewModel internal constructor(
    private val biometricStorage: BiometricStorage,
    private val activateBiometricUseCase: ActivateBiometricUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getProfileUseCase: GetProfileUseCase,
    private val getPrimaryUserAccountUseCase: GetPrimaryUserAccountUseCase,
    private val getAccountsUseCase: GetAccountsUseCase,
    private val setPrimaryAccountUseCase: SetPrimaryAccountUseCase,
    private val getPromosUseCase: GetPromosUseCase,
    private val getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase,
    private val setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase,
    private val getUnreadNotificationCountUseCase: GetUnreadNotificationCountUseCase,
    private val getMessageUnreadCountUseCase: GetMessageUnreadCountUseCase,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) :
    BaseMviViewModel<HomeDashboardIntent, HomeDashboardEvent, HomeDashboardState, HomeDashboardEffect>(
        HomeDashboardState()
    ) {

    @Inject
    constructor(
        biometricStorage: BiometricStorage,
        activateBiometricUseCase: ActivateBiometricUseCase,
        logoutUseCase: LogoutUseCase,
        getProfileUseCase: GetProfileUseCase,
        getPrimaryUserAccountUseCase: GetPrimaryUserAccountUseCase,
        getAccountsUseCase: GetAccountsUseCase,
        setPrimaryAccountUseCase: SetPrimaryAccountUseCase,
        getPromosUseCase: GetPromosUseCase,
        getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase,
        setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase,
        getUnreadNotificationCountUseCase: GetUnreadNotificationCountUseCase,
        getMessageUnreadCountUseCase: GetMessageUnreadCountUseCase,
    ) : this(
        biometricStorage = biometricStorage,
        activateBiometricUseCase = activateBiometricUseCase,
        logoutUseCase = logoutUseCase,
        getProfileUseCase = getProfileUseCase,
        getPrimaryUserAccountUseCase = getPrimaryUserAccountUseCase,
        getAccountsUseCase = getAccountsUseCase,
        setPrimaryAccountUseCase = setPrimaryAccountUseCase,
        getPromosUseCase = getPromosUseCase,
        getBalanceVisibilityUseCase = getBalanceVisibilityUseCase,
        setBalanceVisibilityUseCase = setBalanceVisibilityUseCase,
        getUnreadNotificationCountUseCase = getUnreadNotificationCountUseCase,
        getMessageUnreadCountUseCase = getMessageUnreadCountUseCase,
        timeSource = TimeSource.Monotonic,
    )

    companion object {
        val ACCOUNT_FETCH_DEBOUNCE = 30.seconds
        val PROFILE_FETCH_DEBOUNCE = 30.seconds
    }

    private var accountJob: Job? = null
    private var accountListJob: Job? = null
    private var lastAccountFetchedAt: TimeMark? = null
    private var lastAccountListFetchedAt: TimeMark? = null
    private var lastProfileFetchedAt: TimeMark? = null

    init {
        viewModelScope.launch {
            getBalanceVisibilityUseCase().collect { isVisible ->
                sendEvent(HomeDashboardEvent.BalanceVisibilityToggled(isVisible))
            }
        }
        onIntent(HomeDashboardIntent.LoadData)
        showBiometricSetupSheetOnce()
    }

    override fun onIntent(intent: HomeDashboardIntent) {
        when (intent) {
            HomeDashboardIntent.LoadData -> loadDashboardData()

            HomeDashboardIntent.Refresh -> refresh()
            // Balances changed (e.g. after a transfer), so the debounce must not apply
            HomeDashboardIntent.ReloadAccount -> {
                lastAccountListFetchedAt = null
                loadAccountsJob(force = true)
            }
            HomeDashboardIntent.ReloadProfile -> loadProfile(force = true)
            HomeDashboardIntent.DismissGeneralError -> {
                sendEvent(HomeDashboardEvent.GeneralErrorChanged(null))
            }

            is HomeDashboardIntent.PrimaryAccountUpdated -> {
                sendEvent(HomeDashboardEvent.AccountLoaded(intent.account.copy(isPrimary = true)))
            }
            HomeDashboardIntent.ToggleBalanceVisibility -> {
                setBalanceVisibilityUseCase(!state.value.isBalanceVisible)
            }
            HomeDashboardIntent.DismissSecurityBanner -> {
                sendEvent(HomeDashboardEvent.SecurityBannerDismissed)
            }
            is HomeDashboardIntent.SelectTab -> {
                sendEvent(HomeDashboardEvent.TabSelected(intent.tab))
            }
            is HomeDashboardIntent.ClickMenuItem -> {
                when (intent.item) {
                    HomeDashboardMenuItem.TRANSFER -> {
                        sendEffect(HomeDashboardEffect.NavigateToTransfer)
                    }

                    HomeDashboardMenuItem.VIRTUAL_ACCOUNT -> {
                        sendEffect(HomeDashboardEffect.NavigateToVirtualAccount)
                    }

                    HomeDashboardMenuItem.LAINNYA -> {
                        sendEffect(HomeDashboardEffect.NavigateToOtherMenus)
                    }

                    else -> {
                        sendEffect(HomeDashboardEffect.ShowComingSoon)
                    }
                }
            }
            HomeDashboardIntent.TransferFunds -> {
                sendEffect(HomeDashboardEffect.NavigateToTransfer)
            }
            is HomeDashboardIntent.CopyAccountNumber -> {
                sendEffect(HomeDashboardEffect.ShowSnackBar("Rekening Berhasil di Salin"))
            }
            HomeDashboardIntent.ViewOtherAccounts -> {
                loadAccountList()
                sendEvent(HomeDashboardEvent.AccountsBottomSheetVisibilityChanged(true))
            }
            HomeDashboardIntent.DismissAccountsBottomSheet -> {
                sendEvent(HomeDashboardEvent.AccountsBottomSheetVisibilityChanged(false))
            }
            is HomeDashboardIntent.SelectPrimaryAccount -> {
                selectPrimaryAccount(intent.accountNumber)
            }
            HomeDashboardIntent.OpenNotifications -> {
                sendEffect(HomeDashboardEffect.NavigateToNotifications)
            }
            HomeDashboardIntent.Logout -> logout()
            HomeDashboardIntent.OpenQris -> {
                sendEffect(HomeDashboardEffect.ShowComingSoon)
            }
            is HomeDashboardIntent.ClickPromo -> {
                sendEffect(HomeDashboardEffect.NavigateToPromoDetail(intent.promo.id))
            }
            HomeDashboardIntent.SeeAllPromo -> {
                sendEffect(HomeDashboardEffect.NavigateToPromo)
            }
            HomeDashboardIntent.ActivateBiometric -> activateBiometric()
            HomeDashboardIntent.DismissBiometricSheet -> {
                sendEvent(HomeDashboardEvent.BiometricSheetDismissed)
            }
            HomeDashboardIntent.DismissBiometricSuccessSheet -> {
                sendEvent(HomeDashboardEvent.BiometricSuccessSheetDismissed)
            }
        }
    }

    override fun reduce(
        currentState: HomeDashboardState,
        event: HomeDashboardEvent
    ): HomeDashboardState =
        when (event) {
            HomeDashboardEvent.ProfileLoading -> currentState.copy(profileState = ScreenState.loading())
            is HomeDashboardEvent.ProfileLoaded -> currentState.copy(
                profileState = ScreenState.success(Unit),
                profile = event.profile,
                userName = event.profile.name,
                photoUrl = event.profile.photoUrl
            )

            is HomeDashboardEvent.ProfileFailed -> currentState.copy(
                profileState = ScreenState.error(event.throwable, event.throwable.message.orEmpty())
            )

            HomeDashboardEvent.AccountLoading -> currentState.copy(accountState = ScreenState.loading())
            is HomeDashboardEvent.AccountLoaded -> currentState.copy(
                accountState = ScreenState.success(Unit),
                accounts = currentState.accounts.map {
                    it.copy(isPrimary = it.accountNumber == event.account.accountNumber)
                },
                selectedAccount = event.account,
                accountNumber = event.account.accountNumber,
                balance = event.account.formattedBalance,
                productName = event.account.productName,
                accountType = HomeAccountType.fromCode(event.account.accountType),
            )

            is HomeDashboardEvent.AccountFailed -> currentState.copy(
                accountState = ScreenState.error(event.throwable, event.throwable.message.orEmpty()),
            )

            HomeDashboardEvent.AccountListLoading -> currentState.copy(isAccountsLoading = true)

            is HomeDashboardEvent.AccountListLoaded -> currentState.copy(
                accounts = event.accounts,
                isAccountsLoading = false,
            )

            HomeDashboardEvent.AccountListFailed -> currentState.copy(isAccountsLoading = false)

            is HomeDashboardEvent.AccountsBottomSheetVisibilityChanged -> currentState.copy(
                isAccountsBottomSheetVisible = event.isVisible,
            )

            is HomeDashboardEvent.PrimaryAccountChanged -> {
                val updatedAccounts = currentState.accounts.map { account ->
                    account.copy(isPrimary = account.accountNumber == event.selectedAccountNumber)
                }
                val newlySelectedAccount = updatedAccounts.firstOrNull { it.accountNumber == event.selectedAccountNumber }
                currentState.copy(
                    accounts = updatedAccounts,
                    selectedAccount = newlySelectedAccount ?: currentState.selectedAccount,
                    accountNumber = newlySelectedAccount?.accountNumber ?: currentState.accountNumber,
                    balance = newlySelectedAccount?.formattedBalance ?: currentState.balance,
                    productName = newlySelectedAccount?.productName ?: currentState.productName,
                    accountType = HomeAccountType.fromCode(newlySelectedAccount?.accountType.orEmpty()) ?: currentState.accountType,
                )
            }

            is HomeDashboardEvent.BalanceVisibilityToggled -> currentState.copy(
                isBalanceVisible = event.isVisible
            )
            HomeDashboardEvent.SecurityBannerDismissed -> currentState.copy(
                isSecurityBannerVisible = false
            )
            is HomeDashboardEvent.TabSelected -> currentState.copy(
                selectedTab = event.tab
            )
            is HomeDashboardEvent.UnreadNotificationCountUpdated -> currentState.copy(
                unreadNotificationCount = event.count
            )
            is HomeDashboardEvent.MessageUnreadCountUpdated -> currentState.copy(
                messageUnreadCount = event.count
            )
            HomeDashboardEvent.BiometricSheetShown -> currentState.copy(
                isBiometricSheetVisible = true
            )
            HomeDashboardEvent.BiometricSheetDismissed -> currentState.copy(
                isBiometricSheetVisible = false
            )
            HomeDashboardEvent.BiometricActivating -> currentState.copy(
                biometricActivationState = ScreenState.loading()
            )

            HomeDashboardEvent.BiometricActivated -> currentState.copy(
                biometricActivationState = ScreenState.success(Unit),
                isBiometricSuccessSheetVisible = true
            )

            is HomeDashboardEvent.BiometricActivationFailed -> currentState.copy(
                biometricActivationState = ScreenState.error(
                    event.throwable,
                    event.throwable.message.orEmpty()
                )
            )

            HomeDashboardEvent.BiometricSuccessSheetDismissed -> currentState.copy(
                isBiometricSuccessSheetVisible = false
            )
            HomeDashboardEvent.LoggingOut -> currentState.copy(logoutState = ScreenState.loading())
            HomeDashboardEvent.LoggedOut -> currentState.copy(logoutState = ScreenState.success(Unit))
            HomeDashboardEvent.RefreshStarted -> currentState.copy(isRefreshing = true)
            HomeDashboardEvent.RefreshFinished -> currentState.copy(isRefreshing = false)
            is HomeDashboardEvent.PromosLoaded -> currentState.copy(promos = event.promos)
            is HomeDashboardEvent.GeneralErrorChanged -> currentState.copy(generalError = event.error)
        }

    private fun showBiometricSetupSheetOnce() {
        viewModelScope.launch {
            if (biometricStorage.isSetupSheetShown.first()) return@launch
            biometricStorage.setSetupSheetShown(true)
            sendEvent(HomeDashboardEvent.BiometricSheetShown)
        }
    }

    private fun activateBiometric() {
        if (state.value.isActivatingBiometric) return

        viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(HomeDashboardEvent.BiometricActivating) },
                onError = { throwable ->
                    sendEvent(HomeDashboardEvent.BiometricActivationFailed(throwable))
                    sendEffect(HomeDashboardEffect.ShowBiometricActivationFailed)
                },
                onSuccess = { sendEvent(HomeDashboardEvent.BiometricActivated) }
            ) {
                activateBiometricUseCase()
            }
        }
    }

    private fun logout() {
        if (state.value.isLoggingOut) return

        viewModelScope.launch {
            // Tokens are cleared locally even when the logout API fails, so always leave the session
            startMviSuspend(
                onLoading = { sendEvent(HomeDashboardEvent.LoggingOut) },
                onError = { sendEvent(HomeDashboardEvent.LoggedOut) },
                onSuccess = { sendEvent(HomeDashboardEvent.LoggedOut) }
            ) {
                logoutUseCase()
            }
            sendEffect(HomeDashboardEffect.NavigateToLogout)
        }
    }

    // Profile and account load independently so one failing does not block the other
    private fun loadDashboardData() {
        loadProfile()
        loadAccounts()
        loadPromos()
        loadUnreadCounts()
    }

    // Profile is always refetched; the account API is skipped while still within its debounce window
    private fun refresh() {
        if (state.value.isRefreshing) return

        viewModelScope.launch {
            sendEvent(HomeDashboardEvent.RefreshStarted)
            listOfNotNull(
                loadProfile(force = true),
                loadAccountsJob(force = false),
                loadPromos(),
                loadUnreadCounts()
            ).joinAll()
            sendEvent(HomeDashboardEvent.RefreshFinished)
        }
    }

    private var unreadCountsJob: Job? = null

    // Not debounced, so badges are current after coming back. A failure keeps the last value
    private fun loadUnreadCounts(): Job? {
        if (unreadCountsJob?.isActive == true) return unreadCountsJob

        return viewModelScope.launch {
            launch {
                getUnreadNotificationCountUseCase().onSuccess {
                    sendEvent(HomeDashboardEvent.UnreadNotificationCountUpdated(it))
                }
            }
            launch {
                getMessageUnreadCountUseCase().onSuccess {
                    sendEvent(HomeDashboardEvent.MessageUnreadCountUpdated(it))
                }
            }
        }.also { unreadCountsJob = it }
    }

    private var profileJob: Job? = null

    // Every resume asks for it again, so a recent profile is reused unless [force] is set
    private fun loadProfile(force: Boolean = false): Job? {
        if (profileJob?.isActive == true) return profileJob
        val lastFetched = lastProfileFetchedAt
        if (!force && lastFetched != null && lastFetched.elapsedNow() < PROFILE_FETCH_DEBOUNCE &&
            state.value.profileState is ScreenState.Success
        ) {
            return null
        }

        return viewModelScope.launch {
            startMviSuspend(
                onLoading = { sendEvent(HomeDashboardEvent.ProfileLoading) },
                onError = { throwable ->
                    sendEvent(HomeDashboardEvent.ProfileFailed(throwable))
                    showGeneralError(throwable, retry = HomeDashboardIntent.ReloadProfile)
                },
                onSuccess = { profile ->
                    lastProfileFetchedAt = timeSource.markNow()
                    sendEvent(HomeDashboardEvent.ProfileLoaded(profile))
                }
            ) {
                getProfileUseCase()
            }
        }.also { profileJob = it }
    }

    private fun loadAccountsJob(force: Boolean = false): Job? {
        val lastFetched = lastAccountFetchedAt
        if (!force && lastFetched != null && lastFetched.elapsedNow() < ACCOUNT_FETCH_DEBOUNCE && state.value.accountState is ScreenState.Success) {
            return null
        }

        if (!force && accountJob?.isActive == true) {
            return accountJob
        }

        accountJob?.cancel()
        return viewModelScope.launch {
            sendEvent(HomeDashboardEvent.AccountLoading)
            getPrimaryUserAccountUseCase().onSuccess { account ->
                lastAccountFetchedAt = timeSource.markNow()
                sendEvent(HomeDashboardEvent.AccountLoaded(account))
            }.onFailure { throwable ->
                // The balance card shows the failure with its own retry
                sendEvent(HomeDashboardEvent.AccountFailed(throwable))
            }
        }.also { accountJob = it }
    }

    private fun loadAccounts() {
        loadAccountsJob()
    }

    private fun loadPromos(): Job = viewModelScope.launch {
        runCatching { getPromosUseCase() }
            .onSuccess { sendEvent(HomeDashboardEvent.PromosLoaded(it)) }
    }
    private fun loadAccountList() {
        if (accountListJob?.isActive == true) return
        val lastFetched = lastAccountListFetchedAt
        val isFresh = lastFetched != null && lastFetched.elapsedNow() < ACCOUNT_FETCH_DEBOUNCE
        if (isFresh && state.value.accounts.isNotEmpty()) return

        accountListJob = viewModelScope.launch {
            sendEvent(HomeDashboardEvent.AccountListLoading)
            getAccountsUseCase().onSuccess { accounts ->
                lastAccountListFetchedAt = timeSource.markNow()
                sendEvent(HomeDashboardEvent.AccountListLoaded(accounts))
            }.onFailure { throwable ->
                sendEvent(HomeDashboardEvent.AccountListFailed)
                showGeneralError(throwable, retry = HomeDashboardIntent.ViewOtherAccounts)
            }
        }
    }

    private fun selectPrimaryAccount(accountNumber: String) {
        viewModelScope.launch {
            val result = setPrimaryAccountUseCase(accountNumber)
            result.onSuccess {
                val account = state.value.accounts.firstOrNull { it.accountNumber == accountNumber }
                val accountTypeStr = when (account?.accountType) {
                    "SAVINGS" -> "Tabungan"
                    "CURRENT" -> "Giro"
                    else -> account?.productName?.ifBlank { "Tabungan" } ?: "Tabungan"
                }
                val last4 = accountNumber.takeLast(4)
                val snackbarMessage = "Berhasil beralih ke rekening $accountTypeStr •••$last4"

                sendEvent(HomeDashboardEvent.PrimaryAccountChanged(accountNumber))
                sendEvent(HomeDashboardEvent.AccountsBottomSheetVisibilityChanged(false))
                sendEffect(HomeDashboardEffect.ShowSnackBar(snackbarMessage))
            }.onFailure { throwable ->
                showGeneralError(
                    throwable,
                    retry = HomeDashboardIntent.SelectPrimaryAccount(accountNumber),
                )
            }
        }
    }

    private fun showGeneralError(throwable: Throwable, retry: HomeDashboardIntent) {
        throwable.toGeneralError(retry)
            ?.let { sendEvent(HomeDashboardEvent.GeneralErrorChanged(it)) }
    }
}
