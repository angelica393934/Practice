package com.bsb.newmobile.accountsummary.presentation.transactionhistory

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import com.bsb.newmobile.accountsummary.domain.model.TransactionFilterState
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import com.bsb.newmobile.core.base.BaseMviViewModel
import com.bsb.newmobile.core.error.toGeneralError
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCase
import com.bsb.newmobile.shared.domain.usecase.GetTransferQuoteUseCase
import com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@HiltViewModel
class TransactionHistoryViewModel internal constructor(
    private val getTransactionHistoryUseCase: GetTransactionHistoryUseCase,
    private val getAccountsUseCase: GetAccountsUseCase,
    private val getPrimaryUserAccountUseCase: GetPrimaryUserAccountUseCase,
    private val setPrimaryAccountUseCase: SetPrimaryAccountUseCase,
    private val getTransferQuoteUseCase: GetTransferQuoteUseCase,
    private val getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase,
    private val setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : BaseMviViewModel<TransactionHistoryIntent, TransactionHistoryEvent, TransactionHistoryState, TransactionHistoryEffect>(
    TransactionHistoryState()
) {

    @Inject
    constructor(
        getTransactionHistoryUseCase: GetTransactionHistoryUseCase,
        getAccountsUseCase: GetAccountsUseCase,
        getPrimaryUserAccountUseCase: GetPrimaryUserAccountUseCase,
        setPrimaryAccountUseCase: SetPrimaryAccountUseCase,
        getTransferQuoteUseCase: GetTransferQuoteUseCase,
        getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase,
        setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase,
    ) : this(
        getTransactionHistoryUseCase = getTransactionHistoryUseCase,
        getAccountsUseCase = getAccountsUseCase,
        getPrimaryUserAccountUseCase = getPrimaryUserAccountUseCase,
        setPrimaryAccountUseCase = setPrimaryAccountUseCase,
        getTransferQuoteUseCase = getTransferQuoteUseCase,
        getBalanceVisibilityUseCase = getBalanceVisibilityUseCase,
        setBalanceVisibilityUseCase = setBalanceVisibilityUseCase,
        timeSource = TimeSource.Monotonic,
    )

    init {
        viewModelScope.launch {
            getBalanceVisibilityUseCase().collect { isVisible ->
                sendEvent(TransactionHistoryEvent.BalanceVisibilityToggled(isVisible))
            }
        }
    }

    companion object {
        val ACCOUNT_FETCH_DEBOUNCE = 30.seconds
    }

    private var primaryAccountJob: Job? = null
    private var accountListJob: Job? = null
    private var lastPrimaryFetchedAt: TimeMark? = null
    private var lastAccountListFetchedAt: TimeMark? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactions: Flow<PagingData<TransactionHistoryUiItem>> = combine(
        state.map { it.activeFilter }.distinctUntilChanged(),
        state.map { it.accountNumber }.distinctUntilChanged(),
        state.map { it.reloadSignal }.distinctUntilChanged(),
    ) { filter, accountNumber, _ ->
        filter to accountNumber
    }.flatMapLatest { (filter, accountNumber) ->
        if (accountNumber.isBlank() || accountNumber == "-") {
            flowOf(PagingData.empty())
        } else {
            getTransactionHistoryUseCase(
                startDate = filter.startDate,
                endDate = filter.endDate,
                category = null,
                direction = filter.categoryFilter.apiDirection,
                status = filter.categoryFilter.apiStatus,
                accountNumber = accountNumber,
            )
        }
    }.map { pagingData ->
        pagingData
            .map { TransactionHistoryUiItem.Row(it) }
            .insertSeparators { before, after ->
                when {
                    after == null -> null
                    before == null || before.item.dateGroupKey != after.item.dateGroupKey -> {
                        TransactionHistoryUiItem.Header(after.item.formattedDateHeader)
                    }

                    else -> null
                }
            }
    }.cachedIn(viewModelScope)

    override fun onIntent(intent: TransactionHistoryIntent) {
        when (intent) {
            TransactionHistoryIntent.LoadData,
            TransactionHistoryIntent.LoadAccounts -> {
                loadPrimaryAccount()
            }

            TransactionHistoryIntent.RefreshAccount -> refreshPrimaryAccount()

            TransactionHistoryIntent.InvalidateAccountList -> {
                lastAccountListFetchedAt = null
            }

            is TransactionHistoryIntent.Reload -> {
                sendEvent(TransactionHistoryEvent.ReloadRequested(intent.signal))
            }

            is TransactionHistoryIntent.SyncPrimaryAccount -> {
                sendEvent(TransactionHistoryEvent.PrimaryAccountSynced(intent.source))
            }

            TransactionHistoryIntent.ToggleBalanceVisibility -> {
                setBalanceVisibilityUseCase(!state.value.isBalanceVisible)
            }

            is TransactionHistoryIntent.CopyAccountNumber -> {
                sendEffect(TransactionHistoryEffect.ShowSnackBar("Rekening Berhasil di Salin"))
            }

            TransactionHistoryIntent.TransferFunds -> {
                sendEffect(TransactionHistoryEffect.NavigateToTransfer)
            }

            TransactionHistoryIntent.ViewOtherAccounts -> {
                loadAccountList()
                sendEvent(TransactionHistoryEvent.AccountsBottomSheetVisibilityChanged(true))
            }

            TransactionHistoryIntent.DismissAccountsBottomSheet -> {
                sendEvent(TransactionHistoryEvent.AccountsBottomSheetVisibilityChanged(false))
            }

            is TransactionHistoryIntent.SelectPrimaryAccount -> {
                selectPrimaryAccount(intent.accountNumber)
            }

            TransactionHistoryIntent.DismissGeneralError -> {
                sendEvent(TransactionHistoryEvent.GeneralErrorChanged(null))
            }

            TransactionHistoryIntent.OpenFilterBottomSheet -> {
                sendEvent(TransactionHistoryEvent.FilterBottomSheetVisibilityChanged(true))
            }

            TransactionHistoryIntent.DismissFilterBottomSheet -> {
                sendEvent(TransactionHistoryEvent.FilterBottomSheetVisibilityChanged(false))
            }

            TransactionHistoryIntent.OpenDatePickerBottomSheet -> {
                sendEvent(TransactionHistoryEvent.DatePickerBottomSheetVisibilityChanged(true))
            }

            TransactionHistoryIntent.DismissDatePickerBottomSheet -> {
                sendEvent(TransactionHistoryEvent.DatePickerBottomSheetVisibilityChanged(false))
            }

            is TransactionHistoryIntent.ApplyFilter -> {
                sendEvent(TransactionHistoryEvent.FilterApplied(intent.filterState))
                sendEvent(TransactionHistoryEvent.FilterBottomSheetVisibilityChanged(false))
            }

            is TransactionHistoryIntent.SelectDateRange -> {
                val updatedFilter = state.value.activeFilter.copy(
                    startDate = intent.startDate,
                    endDate = intent.endDate,
                )
                sendEvent(TransactionHistoryEvent.FilterApplied(updatedFilter))
                sendEvent(TransactionHistoryEvent.DatePickerBottomSheetVisibilityChanged(false))
            }

            TransactionHistoryIntent.ResetFilter -> {
                sendEvent(TransactionHistoryEvent.FilterApplied(TransactionFilterState.DEFAULT))
            }

            is TransactionHistoryIntent.ClickTransaction -> {
                sendEffect(TransactionHistoryEffect.NavigateToDetail(intent.item))
            }

            TransactionHistoryIntent.OpenMoveBalanceAccountSelection -> {
                loadAccountList()
                sendEvent(TransactionHistoryEvent.MoveBalanceAccountSheetVisibilityChanged(true))
            }

            TransactionHistoryIntent.DismissMoveBalanceAccountSelection -> {
                sendEvent(TransactionHistoryEvent.MoveBalanceAccountSheetVisibilityChanged(false))
            }

            is TransactionHistoryIntent.SelectMoveBalanceAccount -> {
                val selectedAcc =
                    state.value.accounts.firstOrNull { it.accountNumber == intent.accountNumber }
                sendEvent(TransactionHistoryEvent.MoveBalanceAccountSheetVisibilityChanged(false))
                sendEvent(
                    TransactionHistoryEvent.MoveBalanceAmountSheetVisibilityChanged(
                        isVisible = true,
                        selectedAccount = selectedAcc,
                    )
                )
            }

            TransactionHistoryIntent.DismissMoveBalanceAmountSheet -> {
                sendEvent(
                    TransactionHistoryEvent.MoveBalanceAmountSheetVisibilityChanged(
                        isVisible = false,
                        selectedAccount = null,
                    )
                )
            }

            is TransactionHistoryIntent.SubmitMoveBalanceTransfer -> {
                submitMoveBalanceTransfer(intent.amount)
            }
        }
    }

    override fun reduce(
        currentState: TransactionHistoryState,
        event: TransactionHistoryEvent,
    ): TransactionHistoryState =
        when (event) {
            is TransactionHistoryEvent.BalanceVisibilityToggled -> currentState.copy(
                isBalanceVisible = event.isVisible
            )

            is TransactionHistoryEvent.FilterBottomSheetVisibilityChanged -> currentState.copy(
                isFilterBottomSheetVisible = event.isVisible
            )

            is TransactionHistoryEvent.DatePickerBottomSheetVisibilityChanged -> currentState.copy(
                isDatePickerBottomSheetVisible = event.isVisible
            )

            is TransactionHistoryEvent.FilterApplied -> currentState.copy(
                activeFilter = event.filterState
            )

            is TransactionHistoryEvent.ReloadRequested -> currentState.copy(
                reloadSignal = event.signal
            )

            TransactionHistoryEvent.AccountsLoading -> currentState.copy(
                isAccountsLoading = true,
                isAccountsError = false,
                accountsErrorMessage = "",
            )

            is TransactionHistoryEvent.PrimaryAccountSynced -> {
                val account = event.source.account
                val hasNoAccount = account == null
                currentState.copy(
                    accounts = currentState.accounts.map {
                        it.copy(isPrimary = it.accountNumber == account?.accountNumber)
                    },
                    isAccountsLoading = event.source.isLoading && hasNoAccount,
                    isAccountsError = event.source.isError && hasNoAccount,
                    selectedAccount = account ?: currentState.selectedAccount,
                    accountNumber = account?.accountNumber ?: currentState.accountNumber,
                    balance = account?.formattedBalance ?: currentState.balance,
                    accountType = account?.productName ?: currentState.accountType,
                )
            }

            TransactionHistoryEvent.AccountListLoading -> currentState.copy(
                isAccountListLoading = true
            )

            is TransactionHistoryEvent.AccountListLoaded -> {
                val selectedAcc =
                    event.accounts.firstOrNull { it.accountNumber == currentState.accountNumber }
                        ?: currentState.selectedAccount
                currentState.copy(
                    accounts = event.accounts,
                    isAccountListLoading = false,
                    selectedAccount = selectedAcc,
                    balance = selectedAcc?.formattedBalance ?: currentState.balance,
                    accountType = selectedAcc?.productName ?: currentState.accountType,
                )
            }

            TransactionHistoryEvent.AccountListFailed -> currentState.copy(
                isAccountListLoading = false
            )

            is TransactionHistoryEvent.AccountsError -> currentState.copy(
                isAccountsLoading = false,
                isAccountsError = true,
                accountsErrorMessage = event.message,
                balance = "Rp -",
            )

            is TransactionHistoryEvent.AccountsBottomSheetVisibilityChanged -> currentState.copy(
                isAccountsBottomSheetVisible = event.isVisible
            )

            is TransactionHistoryEvent.PrimaryAccountChanged -> {
                val updatedAccounts = currentState.accounts.map { account ->
                    account.copy(isPrimary = account.accountNumber == event.selectedAccountNumber)
                }
                val newlySelectedAccount =
                    updatedAccounts.firstOrNull { it.accountNumber == event.selectedAccountNumber }
                currentState.copy(
                    accounts = updatedAccounts,
                    selectedAccount = newlySelectedAccount ?: currentState.selectedAccount,
                    accountNumber = newlySelectedAccount?.accountNumber
                        ?: currentState.accountNumber,
                    balance = newlySelectedAccount?.formattedBalance ?: currentState.balance,
                    accountType = newlySelectedAccount?.productName ?: currentState.accountType,
                )
            }

            is TransactionHistoryEvent.MoveBalanceAccountSheetVisibilityChanged -> currentState.copy(
                isMoveBalanceAccountSheetVisible = event.isVisible
            )

            is TransactionHistoryEvent.MoveBalanceAmountSheetVisibilityChanged -> currentState.copy(
                isMoveBalanceAmountSheetVisible = event.isVisible,
                moveBalanceSelectedAccount = if (event.isVisible) event.selectedAccount else null,
            )

            is TransactionHistoryEvent.MoveBalanceLoadingChanged -> currentState.copy(
                isMoveBalanceLoading = event.isLoading
            )

            is TransactionHistoryEvent.GeneralErrorChanged -> currentState.copy(
                generalError = event.error
            )
        }

    // Only used without a host screen; inside the dashboard the primary account comes from Home
    private fun loadPrimaryAccount() {
        primaryAccountJob?.cancel()
        primaryAccountJob = viewModelScope.launch {
            sendEvent(TransactionHistoryEvent.AccountsLoading)
            getPrimaryUserAccountUseCase().onSuccess { account ->
                lastPrimaryFetchedAt = timeSource.markNow()
                sendEvent(
                    TransactionHistoryEvent.PrimaryAccountSynced(
                        TransactionHistoryAccountSource(account = account)
                    )
                )
            }.onFailure { throwable ->
                sendEvent(TransactionHistoryEvent.AccountsError(throwable.message.orEmpty()))
            }
        }
    }

    private fun refreshPrimaryAccount() {
        val lastFetched = lastPrimaryFetchedAt
        val isFresh = lastFetched != null && lastFetched.elapsedNow() < ACCOUNT_FETCH_DEBOUNCE
        if (isFresh && !state.value.isAccountsError) return
        loadPrimaryAccount()
    }

    private fun loadAccountList() {
        if (accountListJob?.isActive == true) return
        val lastFetched = lastAccountListFetchedAt
        val isFresh = lastFetched != null && lastFetched.elapsedNow() < ACCOUNT_FETCH_DEBOUNCE
        if (isFresh && state.value.accounts.isNotEmpty()) return

        accountListJob = viewModelScope.launch {
            sendEvent(TransactionHistoryEvent.AccountListLoading)
            getAccountsUseCase().onSuccess { accounts ->
                lastAccountListFetchedAt = timeSource.markNow()
                sendEvent(TransactionHistoryEvent.AccountListLoaded(accounts))
            }.onFailure { throwable ->
                sendEvent(TransactionHistoryEvent.AccountListFailed)
                showGeneralError(throwable, retry = TransactionHistoryIntent.ViewOtherAccounts)
            }
        }
    }

    private fun selectPrimaryAccount(accountNumber: String) {
        viewModelScope.launch {
            val result = setPrimaryAccountUseCase(accountNumber)
            result.onSuccess {
                val account = state.value.accounts.firstOrNull { it.accountNumber == accountNumber }
                val accountType = when (account?.accountType) {
                    "SAVINGS" -> "Tabungan"
                    "CURRENT" -> "Giro"
                    else -> "-"
                }
                val last4 = accountNumber.takeLast(4)
                val snackbarMessage = "Berhasil beralih ke rekening $accountType •••$last4"

                sendEvent(TransactionHistoryEvent.PrimaryAccountChanged(accountNumber))
                sendEvent(TransactionHistoryEvent.AccountsBottomSheetVisibilityChanged(false))
                sendEffect(TransactionHistoryEffect.ShowSnackBar(snackbarMessage))
                account?.let { sendEffect(TransactionHistoryEffect.PrimaryAccountChanged(it)) }
            }.onFailure { throwable ->
                showGeneralError(
                    throwable,
                    retry = TransactionHistoryIntent.SelectPrimaryAccount(accountNumber),
                )
            }
        }
    }

    private fun submitMoveBalanceTransfer(amount: String) {
        val destinationAcc = state.value.moveBalanceSelectedAccount ?: return
        val sourceAccNumber = state.value.accountNumber.ifBlank {
            state.value.selectedAccount?.accountNumber.orEmpty()
        }

        viewModelScope.launch {
            sendEvent(TransactionHistoryEvent.MoveBalanceLoadingChanged(true))
            try {
                val quote = getTransferQuoteUseCase(
                    transferType = "OWN_ACCOUNT",
                    sourceAccountNumber = sourceAccNumber,
                    destinationAccountNumber = destinationAcc.accountNumber,
                    amount = amount,
                    note = "-",
                )
                sendEvent(TransactionHistoryEvent.MoveBalanceLoadingChanged(false))
                sendEvent(
                    TransactionHistoryEvent.MoveBalanceAmountSheetVisibilityChanged(
                        isVisible = false,
                        selectedAccount = null,
                    )
                )
                sendEffect(TransactionHistoryEffect.NavigateToTransferMpin(quote.quoteId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                sendEvent(TransactionHistoryEvent.MoveBalanceLoadingChanged(false))
                showGeneralError(
                    e,
                    retry = TransactionHistoryIntent.SubmitMoveBalanceTransfer(amount)
                )
            }
        }
    }

    private fun showGeneralError(throwable: Throwable, retry: TransactionHistoryIntent) {
        throwable.toGeneralError(retry)?.let {
            sendEvent(TransactionHistoryEvent.GeneralErrorChanged(it))
        }
    }
}
