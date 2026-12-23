package com.bsb.newmobile.dashboard.presentation.home

import app.cash.turbine.test
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.shared.domain.usecase.ActivateBiometricUseCase
import com.bsb.newmobile.core.error.ErrorCode
import com.bsb.newmobile.core.error.GeneralError
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.dashboard.MainCoroutineRule
import com.bsb.newmobile.dashboard.domain.usecase.GetMessageUnreadCountUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetPromosUseCase
import com.bsb.newmobile.dashboard.domain.usecase.GetUnreadNotificationCountUseCase
import com.bsb.newmobile.shared.domain.model.Profile
import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.usecase.GetAccountsUseCase
import com.bsb.newmobile.shared.domain.usecase.GetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.GetPrimaryUserAccountUseCase
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCase
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCase
import com.bsb.newmobile.shared.domain.usecase.SetBalanceVisibilityUseCase
import com.bsb.newmobile.shared.domain.usecase.SetPrimaryAccountUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class HomeDashboardViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val biometricStorage: BiometricStorage = mockk(relaxed = true)
    private val activateBiometricUseCase: ActivateBiometricUseCase = mockk(relaxed = true)
    private val logoutUseCase: LogoutUseCase = mockk()
    private val getProfileUseCase: GetProfileUseCase = mockk()
    private val getPrimaryUserAccountUseCase: GetPrimaryUserAccountUseCase = mockk()
    private val getAccountsUseCase: GetAccountsUseCase = mockk()
    private val setPrimaryAccountUseCase: SetPrimaryAccountUseCase = mockk()
    private val getPromosUseCase: GetPromosUseCase = mockk()
    private val getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase = mockk()
    private val setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase = mockk()
    private val getUnreadNotificationCountUseCase: GetUnreadNotificationCountUseCase = mockk()
    private val getMessageUnreadCountUseCase: GetMessageUnreadCountUseCase = mockk()
    private val balanceVisibilityFlow = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val timeSource = TestTimeSource()
    private lateinit var viewModel: HomeDashboardViewModel

    private val profile = Profile(
        name = "Robet Davis Chaniago",
        maskedPhone = "0813****5566",
        photoUrl = "https://cdn.example.com/avatar.png",
        biometricEnabled = false,
        loginPinEnabled = false
    )
    private val dummyAccounts = listOf(
        com.bsb.newmobile.shared.domain.model.UserAccount(
            accountNumber = "198887777",
            ownerName = "Robet Davis Chaniago",
            accountType = "SAVINGS",
            productName = "Simpeda",
            currency = "IDR",
            balance = 1245000.0,
            formattedBalance = "Rp1.245.000,00",
            isPrimary = true,
        )
    )

    @Before
    fun setUp() {
        balanceVisibilityFlow.value = false
        every { getBalanceVisibilityUseCase() } returns balanceVisibilityFlow
        every { setBalanceVisibilityUseCase(any()) } answers {
            balanceVisibilityFlow.value = firstArg()
        }
        coEvery { getProfileUseCase() } returns profile
        coEvery { getPromosUseCase() } returns emptyList()
        coEvery { getUnreadNotificationCountUseCase() } returns Result.success(2)
        coEvery { getMessageUnreadCountUseCase() } returns Result.success(12)
        every { biometricStorage.isSetupSheetShown } returns flowOf(false)
        coEvery { getPrimaryUserAccountUseCase() } returns Result.success(dummyAccounts.first())
        coEvery { getAccountsUseCase() } returns Result.success(dummyAccounts)
        coEvery { setPrimaryAccountUseCase(any()) } answers {
            Result.success(SetPrimaryAccountResult(accountNumber = firstArg(), isPrimary = true))
        }
    }

    private fun createViewModel() = HomeDashboardViewModel(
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
        timeSource = timeSource,
    ).also { viewModel = it }

    @Test
    fun `when initialized then loads unread counts into state`() = runTest {
        createViewModel()

        assertEquals(2, viewModel.state.value.unreadNotificationCount)
        assertEquals(12, viewModel.state.value.messageUnreadCount)
    }

    @Test
    fun `when OpenNotifications sent then navigates to notifications`() = runTest {
        createViewModel()

        viewModel.effect.test {
            viewModel.onIntent(HomeDashboardIntent.OpenNotifications)

            assertEquals(HomeDashboardEffect.NavigateToNotifications, awaitItem())
        }
    }

    @Test
    fun `when initialized then loads profile and primary account into state`() = runTest {
        // When
        createViewModel()

        // Then
        val state = viewModel.state.value
        assertEquals(ScreenState.success(Unit), state.profileState)
        assertEquals("Robet Davis Chaniago", state.userName)
        assertEquals("https://cdn.example.com/avatar.png", state.photoUrl)
        assertEquals(ScreenState.success(Unit), state.accountState)
        assertEquals("198887777", state.accountNumber)
        assertEquals("Rp1.245.000,00", state.balance)
        assertEquals(HomeAccountType.SAVINGS, state.accountType)
        assertEquals("Simpeda", state.productName)
    }

    @Test
    fun `given profile fails when initialized then still loads primary account`() = runTest {
        // Given
        coEvery { getProfileUseCase() } throws ApiException(
            httpStatusCode = 500,
            message = "Server error"
        )

        // When
        createViewModel()

        // Then
        val state = viewModel.state.value
        assertTrue(state.profileState is ScreenState.Error)
        assertEquals("", state.userName)
        assertEquals("198887777", state.accountNumber)
        assertEquals(HomeDashboardIntent.ReloadProfile, state.generalError?.retry)
    }

    @Test
    fun `given profile error when retried then reloads profile`() = runTest {
        coEvery { getProfileUseCase() } throws RuntimeException("Server error") andThen profile
        createViewModel()

        viewModel.onIntent(HomeDashboardIntent.DismissGeneralError)
        viewModel.onIntent(HomeDashboardIntent.ReloadProfile)

        assertNull(viewModel.state.value.generalError)
        assertTrue(viewModel.state.value.profileState is ScreenState.Success)
    }

    @Test
    fun `given primary account fails when initialized then leaves it to the balance card`() =
        runTest {
            coEvery { getPrimaryUserAccountUseCase() } returns Result.failure(RuntimeException("timeout"))

            createViewModel()

            assertTrue(viewModel.state.value.accountState is ScreenState.Error)
            assertNull(viewModel.state.value.generalError)
    }

    @Test
    fun `when SelectTab messages sent then messages tab is selected`() = runTest {
        // Given
        createViewModel()

        // When
        viewModel.onIntent(HomeDashboardIntent.SelectTab(HomeDashboardTab.PESAN))

        // Then
        assertEquals(HomeDashboardTab.PESAN, viewModel.state.value.selectedTab)
    }

    @Test
    fun `when Logout intent sent then calls LogoutUseCase and navigates to logout`() = runTest {
        createViewModel()
        // Given
        coEvery { logoutUseCase() } returns Unit

        viewModel.effect.test {
            // When
            viewModel.onIntent(HomeDashboardIntent.Logout)

            // Then
            assertEquals(HomeDashboardEffect.NavigateToLogout, awaitItem())
        }
        assertEquals(ScreenState.success(Unit), viewModel.state.value.logoutState)
        coVerify(exactly = 1) { logoutUseCase() }
    }

    @Test
    fun `given LogoutUseCase fails when Logout intent sent then still navigates to logout`() =
        runTest {
            createViewModel()
            // Given
            coEvery { logoutUseCase() } throws ApiException(
                httpStatusCode = 500,
                message = "Server error"
            )

            viewModel.effect.test {
                // When
                viewModel.onIntent(HomeDashboardIntent.Logout)

                // Then
                assertEquals(HomeDashboardEffect.NavigateToLogout, awaitItem())
            }
        }

    @Test
    fun `given logout in progress when Logout intent sent again then calls LogoutUseCase once`() =
        runTest {
            createViewModel()
            // Given
            val pendingLogout = CompletableDeferred<Unit>()
            coEvery { logoutUseCase() } coAnswers { pendingLogout.await() }

            // When
            viewModel.onIntent(HomeDashboardIntent.Logout)
            viewModel.onIntent(HomeDashboardIntent.Logout)

            // Then
            assertTrue(viewModel.state.value.isLoggingOut)
            coVerify(exactly = 1) { logoutUseCase() }
            pendingLogout.complete(Unit)
        }

    @Test
    fun `given unknown account type when initialized then keeps product name as fallback`() =
        runTest {
            // Given
            coEvery { getPrimaryUserAccountUseCase() } returns Result.success(
                dummyAccounts.first().copy(accountType = "DEPOSIT")
            )

            // When
            createViewModel()

            // Then
            assertEquals(null, viewModel.state.value.accountType)
            assertEquals("Simpeda", viewModel.state.value.productName)
        }

    @Test
    fun `given account fetched within debounce when Refresh then refetches profile only`() =
        runTest {
            createViewModel()

            // When
            timeSource += 10.seconds
            viewModel.onIntent(HomeDashboardIntent.Refresh)

            // Then
            coVerify(exactly = 2) { getProfileUseCase() }
            coVerify(exactly = 1) { getPrimaryUserAccountUseCase() }
            assertEquals(false, viewModel.state.value.isRefreshing)
        }

    @Test
    fun `given debounce elapsed when Refresh then refetches profile and account`() =
        runTest {
            createViewModel()

            // When
            timeSource += HomeDashboardViewModel.ACCOUNT_FETCH_DEBOUNCE
            viewModel.onIntent(HomeDashboardIntent.Refresh)

            // Then
            coVerify(exactly = 2) { getProfileUseCase() }
            coVerify(exactly = 2) { getPrimaryUserAccountUseCase() }
            assertEquals(false, viewModel.state.value.isRefreshing)
        }

    @Test
    fun `given account fetch failed when Refresh then retries account without waiting for debounce`() =
        runTest {
            // Given
            coEvery { getPrimaryUserAccountUseCase() } returns Result.failure(RuntimeException("timeout"))
            createViewModel()
            coEvery { getPrimaryUserAccountUseCase() } returns Result.success(dummyAccounts.first())

            // When
            viewModel.onIntent(HomeDashboardIntent.Refresh)

            // Then
            coVerify(exactly = 2) { getPrimaryUserAccountUseCase() }
            assertEquals("198887777", viewModel.state.value.accountNumber)
        }

    @Test
    fun `given profile fetched within debounce when LoadData on resume then reuses it`() = runTest {
        createViewModel()

        timeSource += 10.seconds
        viewModel.onIntent(HomeDashboardIntent.LoadData)

        coVerify(exactly = 1) { getProfileUseCase() }
        assertEquals(profile, viewModel.state.value.profile)
    }

    @Test
    fun `given profile debounce passed when LoadData on resume then refetches profile`() = runTest {
        createViewModel()

        timeSource += 31.seconds
        viewModel.onIntent(HomeDashboardIntent.LoadData)

        coVerify(exactly = 2) { getProfileUseCase() }
    }

    @Test
    fun `given profile failed when LoadData on resume then refetches profile`() = runTest {
        coEvery { getProfileUseCase() } throws RuntimeException("Server error") andThen profile
        createViewModel()

        viewModel.onIntent(HomeDashboardIntent.LoadData)

        coVerify(exactly = 2) { getProfileUseCase() }
        assertEquals(profile, viewModel.state.value.profile)
    }

    @Test
    fun `when initialized then does not hit account list API`() = runTest {
        createViewModel()

        coVerify(exactly = 0) { getAccountsUseCase() }
    }

    @Test
    fun `given sheet reopened within debounce when ViewOtherAccounts then hits account list once`() =
        runTest {
            createViewModel()

            // When
            viewModel.onIntent(HomeDashboardIntent.ViewOtherAccounts)
            timeSource += 10.seconds
            viewModel.onIntent(HomeDashboardIntent.ViewOtherAccounts)

            // Then
            coVerify(exactly = 1) { getAccountsUseCase() }
            assertEquals(dummyAccounts, viewModel.state.value.accounts)
        }

    @Test
    fun `when ReloadAccount within debounce then refetches primary account`() = runTest {
        createViewModel()

        // When
        viewModel.onIntent(HomeDashboardIntent.ReloadAccount)

        // Then
        coVerify(exactly = 2) { getPrimaryUserAccountUseCase() }
    }

    @Test
    fun `given refresh in progress when Refresh then state is refreshing until requests finish`() =
        runTest {
            createViewModel()
            // Given
            val pendingProfile = CompletableDeferred<Profile>()
            coEvery { getProfileUseCase() } coAnswers { pendingProfile.await() }

            // When
            viewModel.onIntent(HomeDashboardIntent.Refresh)
            viewModel.onIntent(HomeDashboardIntent.Refresh)

            // Then
            assertTrue(viewModel.state.value.isRefreshing)
            pendingProfile.complete(profile)
            assertEquals(false, viewModel.state.value.isRefreshing)
            coVerify(exactly = 2) { getProfileUseCase() }
        }

    @Test
    fun `when fromCode called then maps account type codes case insensitively`() {
        assertEquals(HomeAccountType.SAVINGS, HomeAccountType.fromCode("SAVINGS"))
        assertEquals(HomeAccountType.CURRENT, HomeAccountType.fromCode("current"))
        assertEquals(null, HomeAccountType.fromCode(""))
    }

    @Test
    fun `given setup sheet never shown when initialized then shows sheet and persists shown flag`() =
        runTest {
            // When
            createViewModel()

            // Then
            assertTrue(viewModel.state.value.isBiometricSheetVisible)
            coVerify(exactly = 1) { biometricStorage.setSetupSheetShown(true) }
        }

    @Test
    fun `given setup sheet already shown when initialized then sheet stays hidden`() = runTest {
        // Given
        every { biometricStorage.isSetupSheetShown } returns flowOf(true)

        // When
        createViewModel()

        // Then
        assertFalse(viewModel.state.value.isBiometricSheetVisible)
        coVerify(exactly = 0) { biometricStorage.setSetupSheetShown(any()) }
    }

    @Test
    fun `when biometric sheet dismissed then sheet is hidden`() = runTest {
        // Given
        createViewModel()

        // When
        viewModel.onIntent(HomeDashboardIntent.DismissBiometricSheet)

        // Then
        assertFalse(viewModel.state.value.isBiometricSheetVisible)
    }

    @Test
    fun `when activate biometric succeeds then shows success sheet`() = runTest {
        // Given
        createViewModel()

        // When
        viewModel.onIntent(HomeDashboardIntent.ActivateBiometric)

        // Then
        coVerify(exactly = 1) { activateBiometricUseCase() }
        assertFalse(viewModel.state.value.isActivatingBiometric)
        assertTrue(viewModel.state.value.isBiometricSuccessSheetVisible)

        // When
        viewModel.onIntent(HomeDashboardIntent.DismissBiometricSuccessSheet)

        // Then
        assertFalse(viewModel.state.value.isBiometricSuccessSheetVisible)
    }

    @Test
    fun `when activate biometric fails then shows error snackbar without success sheet`() =
        runTest {
        // Given
        coEvery { activateBiometricUseCase() } throws ApiException(
            httpStatusCode = 500,
            message = "Server error"
        )
        createViewModel()

        viewModel.effect.test {
            // When
            viewModel.onIntent(HomeDashboardIntent.ActivateBiometric)

            // Then
            assertEquals(HomeDashboardEffect.ShowBiometricActivationFailed, awaitItem())
        }
        assertFalse(viewModel.state.value.isActivatingBiometric)
        assertFalse(viewModel.state.value.isBiometricSuccessSheetVisible)
    }

    @Test
    fun `when SelectPrimaryAccount succeeds then updates state and shows snackbar`() = runTest {
        // Given
        createViewModel()

        viewModel.effect.test {
            // When
            viewModel.onIntent(HomeDashboardIntent.SelectPrimaryAccount("198887777"))

            // Then
            val effect = awaitItem()
            assertTrue(effect is HomeDashboardEffect.ShowSnackBar)
            assertTrue((effect as HomeDashboardEffect.ShowSnackBar).message.contains("198887777".takeLast(4)))
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals("198887777", viewModel.state.value.accountNumber)
        assertFalse(viewModel.state.value.isAccountsBottomSheetVisible)
    }

    @Test
    fun `when SelectPrimaryAccount fails then shows general error that retries the selection`() =
        runTest {
        // Given
        coEvery { setPrimaryAccountUseCase(any()) } returns Result.failure(RuntimeException("Gagal update"))
        createViewModel()

            // When
            viewModel.onIntent(HomeDashboardIntent.SelectPrimaryAccount("198887777"))

            // Then
            assertEquals(
                GeneralError(
                    ErrorCode.INTERNAL_EXCEPTION,
                    HomeDashboardIntent.SelectPrimaryAccount("198887777")
                ),
                viewModel.state.value.generalError,
            )
    }

    @Test
    fun `when SeeAllPromo intent sent then emits NavigateToPromo effect`() = runTest {
        createViewModel()

        viewModel.effect.test {
            viewModel.onIntent(HomeDashboardIntent.SeeAllPromo)
            assertEquals(HomeDashboardEffect.NavigateToPromo, awaitItem())
        }
    }

    @Test
    fun `when ClickPromo intent sent then emits NavigateToPromoDetail effect`() = runTest {
        createViewModel()
        val promo = com.bsb.newmobile.dashboard.domain.model.Promo(
            id = "promo_1",
            title = "Promo Test",
            date = "22 Mei 2026",
        )

        viewModel.effect.test {
            viewModel.onIntent(HomeDashboardIntent.ClickPromo(promo))
            assertEquals(HomeDashboardEffect.NavigateToPromoDetail("promo_1"), awaitItem())
        }
    }

    @Test
    fun `when ToggleBalanceVisibility then updates visibility state`() = runTest {
        createViewModel()
        assertFalse(viewModel.state.value.isBalanceVisible)

        viewModel.onIntent(HomeDashboardIntent.ToggleBalanceVisibility)
        assertTrue(viewModel.state.value.isBalanceVisible)

        viewModel.onIntent(HomeDashboardIntent.ToggleBalanceVisibility)
        assertFalse(viewModel.state.value.isBalanceVisible)
    }
}
