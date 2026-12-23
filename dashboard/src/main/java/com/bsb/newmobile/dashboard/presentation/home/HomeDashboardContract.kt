package com.bsb.newmobile.dashboard.presentation.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.domain.model.Promo
import com.bsb.newmobile.shared.domain.model.Profile
import com.bsb.newmobile.shared.domain.model.UserAccount

enum class HomeDashboardTab {
    BERANDA,
    AKTIFITAS,
    PESAN,
    PENGATURAN
}

enum class HomeDashboardMenuItem(
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int
) {
    TRANSFER(R.string.menu_transfer, R.drawable.ic_menu_transfer),
    TOP_UP(R.string.menu_top_up, R.drawable.ic_menu_topup),
    VIRTUAL_ACCOUNT(R.string.menu_virtual_account, R.drawable.ic_menu_virtual_account),
    BSB_CASH(R.string.menu_bsb_cash, R.drawable.ic_menu_bsb_cash),
    PAJAK_DAN_PENDIDIKAN(R.string.menu_tax_and_education, R.drawable.ic_menu_tax_education),
    TAGIHAN(R.string.menu_bills, R.drawable.ic_menu_bill),
    TRANSAKSI_TANPA_KARTU(R.string.menu_cardless_transaction, R.drawable.ic_menu_cardless),
    LAINNYA(R.string.menu_other, R.drawable.ic_menu_other)
}

// Unknown codes fall back to the product name from the API
enum class HomeAccountType(
    val code: String,
    @StringRes val titleRes: Int
) {
    SAVINGS("SAVINGS", R.string.label_account_type_savings),
    CURRENT("CURRENT", R.string.label_account_type_current);

    companion object {
        fun fromCode(code: String): HomeAccountType? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

data class HomeNewsItem(
    val id: String,
    val title: String,
    @DrawableRes val imageRes: Int
)

sealed interface HomeDashboardIntent {
    data object LoadData : HomeDashboardIntent
    data object Refresh : HomeDashboardIntent
    data object ReloadAccount : HomeDashboardIntent
    data object ReloadProfile : HomeDashboardIntent
    data object DismissGeneralError : HomeDashboardIntent
    data class PrimaryAccountUpdated(val account: UserAccount) : HomeDashboardIntent
    data object ToggleBalanceVisibility : HomeDashboardIntent
    data object DismissSecurityBanner : HomeDashboardIntent
    data class SelectTab(val tab: HomeDashboardTab) : HomeDashboardIntent
    data class ClickMenuItem(val item: HomeDashboardMenuItem) : HomeDashboardIntent
    data object TransferFunds : HomeDashboardIntent
    data class CopyAccountNumber(val accountNumber: String = "") : HomeDashboardIntent
    data object ViewOtherAccounts : HomeDashboardIntent
    data object DismissAccountsBottomSheet : HomeDashboardIntent
    data class SelectPrimaryAccount(val accountNumber: String) : HomeDashboardIntent
    data object OpenNotifications : HomeDashboardIntent
    data object Logout : HomeDashboardIntent
    data object OpenQris : HomeDashboardIntent

    data object SeeAllPromo : HomeDashboardIntent
    data class ClickPromo(val promo: Promo) : HomeDashboardIntent
    data object ActivateBiometric : HomeDashboardIntent
    data object DismissBiometricSheet : HomeDashboardIntent
    data object DismissBiometricSuccessSheet : HomeDashboardIntent
}

sealed interface HomeDashboardEvent {
    data class PromosLoaded(val promos: List<Promo>) : HomeDashboardEvent
    data object ProfileLoading : HomeDashboardEvent
    data class ProfileLoaded(val profile: Profile) : HomeDashboardEvent
    data class ProfileFailed(val throwable: Throwable) : HomeDashboardEvent
    data object AccountLoading : HomeDashboardEvent
    data class AccountLoaded(val account: UserAccount) : HomeDashboardEvent
    data class AccountFailed(val throwable: Throwable) : HomeDashboardEvent
    data object AccountListLoading : HomeDashboardEvent
    data class AccountListLoaded(val accounts: List<UserAccount>) : HomeDashboardEvent
    data object AccountListFailed : HomeDashboardEvent
    data class AccountsBottomSheetVisibilityChanged(val isVisible: Boolean) : HomeDashboardEvent
    data class PrimaryAccountChanged(val selectedAccountNumber: String) : HomeDashboardEvent
    data class BalanceVisibilityToggled(val isVisible: Boolean) : HomeDashboardEvent
    data object SecurityBannerDismissed : HomeDashboardEvent
    data class TabSelected(val tab: HomeDashboardTab) : HomeDashboardEvent
    data class UnreadNotificationCountUpdated(val count: Int) : HomeDashboardEvent
    data class MessageUnreadCountUpdated(val count: Int) : HomeDashboardEvent
    data object BiometricSheetShown : HomeDashboardEvent
    data object BiometricSheetDismissed : HomeDashboardEvent
    data object BiometricActivating : HomeDashboardEvent
    data object BiometricActivated : HomeDashboardEvent
    data class BiometricActivationFailed(val throwable: Throwable) : HomeDashboardEvent
    data object BiometricSuccessSheetDismissed : HomeDashboardEvent
    data object LoggingOut : HomeDashboardEvent
    data object LoggedOut : HomeDashboardEvent
    data object RefreshStarted : HomeDashboardEvent
    data object RefreshFinished : HomeDashboardEvent
    data class GeneralErrorChanged(val error: GeneralError<HomeDashboardIntent>?) :
        HomeDashboardEvent
}

data class HomeDashboardState(
    val profileState: ScreenState<Unit> = ScreenState.default(),
    val accountState: ScreenState<Unit> = ScreenState.default(),
    val promos: List<Promo> = emptyList(),
    val greeting: String = "Halo,",
    val profile: Profile? = null,
    val userName: String = "",
    val photoUrl: String = "",
    val accounts: List<UserAccount> = emptyList(),
    val selectedAccount: UserAccount? = null,
    val isAccountsLoading: Boolean = false,
    val isAccountsBottomSheetVisible: Boolean = false,
    val accountNumber: String = "",
    val balance: String = "",
    val accountType: HomeAccountType? = null,
    val productName: String = "",
    val isBalanceVisible: Boolean = false,
    val isSecurityBannerVisible: Boolean = true,
    val selectedTab: HomeDashboardTab = HomeDashboardTab.BERANDA,
    val unreadNotificationCount: Int = 0,
    val messageUnreadCount: Int = 0,
    val newsList: List<HomeNewsItem> = listOf(
        HomeNewsItem(
            id = "news_1",
            title = "Perjanjian Kerjasama\nBank Sumsel Babel",
            imageRes = R.drawable.sample_news_banner
        )
    ),
    val menuItems: List<HomeDashboardMenuItem> = HomeDashboardMenuItem.entries,
    val isBiometricSheetVisible: Boolean = false,
    val isBiometricSuccessSheetVisible: Boolean = false,
    val biometricActivationState: ScreenState<Unit> = ScreenState.default(),
    val logoutState: ScreenState<Unit> = ScreenState.default(),
    val isRefreshing: Boolean = false,
    val generalError: GeneralError<HomeDashboardIntent>? = null,
) {
    val isLoggingOut: Boolean get() = logoutState is ScreenState.Loading
    val isActivatingBiometric: Boolean get() = biometricActivationState is ScreenState.Loading

    // The full list is only fetched on demand, the primary account stands in until it arrives
    val displayedAccounts: List<UserAccount>
        get() = accounts.ifEmpty { listOfNotNull(selectedAccount) }

    // Refreshes keep showing the current account, only the first load has nothing to display
    val isBalanceLoading: Boolean
        get() = accountNumber.isBlank() &&
                (accountState is ScreenState.Loading || accountState is ScreenState.Default)
}

sealed interface HomeDashboardEffect {
    data class ShowSnackBar(val message: String) : HomeDashboardEffect
    data object ShowBiometricActivationFailed : HomeDashboardEffect
    data object NavigateToNotifications : HomeDashboardEffect
    data object NavigateToLogout : HomeDashboardEffect
    data object NavigateToQris : HomeDashboardEffect
    data object NavigateToTransfer : HomeDashboardEffect
    data object NavigateToVirtualAccount : HomeDashboardEffect
    data object NavigateToOtherMenus : HomeDashboardEffect
    data object NavigateToPromo : HomeDashboardEffect
    data class NavigateToPromoDetail(val promoId: String) : HomeDashboardEffect
    data object ShowComingSoon : HomeDashboardEffect
    data class NavigateToFeature(val featureName: String) : HomeDashboardEffect
}

