package com.bsb.newmobile.membership.presentation.profile

import app.cash.turbine.test
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.shared.domain.usecase.ActivateBiometricUseCase
import com.bsb.newmobile.shared.domain.usecase.DeactivateBiometricUseCase
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.membership.MainCoroutineRule
import com.bsb.newmobile.shared.domain.model.Profile
import com.bsb.newmobile.shared.domain.usecase.GetProfileUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val getProfileUseCase: GetProfileUseCase = mockk()
    private val isBiometricActive = MutableStateFlow(false)
    private val biometricStorage: BiometricStorage = mockk {
        every { isBiometricActive } returns this@ProfileViewModelTest.isBiometricActive
        coEvery { setBiometricActive(any()) } coAnswers {
            this@ProfileViewModelTest.isBiometricActive.value = firstArg()
        }
    }
    private val activateBiometricUseCase: ActivateBiometricUseCase = mockk()
    private val deactivateBiometricUseCase: DeactivateBiometricUseCase = mockk()
    private lateinit var viewModel: ProfileViewModel

    private val profile = Profile(
        name = "Robet Davis Chaniago",
        maskedPhone = "0813****5566",
        photoUrl = "https://cdn.example.com/avatar.png",
        biometricEnabled = false,
        loginPinEnabled = false
    )

    @Before
    fun setUp() {
        coEvery { getProfileUseCase() } returns profile
        coEvery { activateBiometricUseCase() } coAnswers { isBiometricActive.value = true }
        coEvery { deactivateBiometricUseCase() } coAnswers { isBiometricActive.value = false }
        viewModel = ProfileViewModel(
            getProfileUseCase,
            biometricStorage,
            activateBiometricUseCase,
            deactivateBiometricUseCase
        )
    }

    @Test
    fun `when initialized then state contains all menu sections in order`() {
        val state = viewModel.state.value

        assertEquals(ProfileMenuType.getAccountList(), state.accountMenus)
        assertEquals(ProfileMenuType.getSecurityList(), state.securityMenus)
        assertEquals(ProfileMenuType.getInfoAndHelpList(), state.infoAndHelpMenus)
        assertFalse(state.isBiometricEnabled)
    }

    @Test
    fun `when initialized then does not hit the profile API`() {
        coVerify(exactly = 0) { getProfileUseCase() }
    }

    @Test
    fun `when LoadData then profile data is loaded from GetProfileUseCase`() {
        viewModel.onIntent(ProfileIntent.LoadData)
        val state = viewModel.state.value

        assertEquals(ScreenState.success(Unit), state.profileState)
        assertEquals("Robet Davis Chaniago", state.name)
        assertEquals("0813****5566", state.phoneNumber)
        assertEquals("https://cdn.example.com/avatar.png", state.photoUrl)
        coVerify(exactly = 1) { getProfileUseCase() }
    }

    @Test
    fun `given biometric is active in storage when initialized then biometric switch is on`() {
        isBiometricActive.value = true

        viewModel = ProfileViewModel(
            getProfileUseCase,
            biometricStorage,
            activateBiometricUseCase,
            deactivateBiometricUseCase
        )

        assertTrue(viewModel.state.value.isBiometricEnabled)
    }

    @Test
    fun `given GetProfileUseCase fails when LoadData then state is error and profile is empty`() {
        coEvery { getProfileUseCase() } throws ApiException(
            httpStatusCode = 500,
            message = "Server error"
        )

        viewModel.onIntent(ProfileIntent.LoadData)

        val state = viewModel.state.value
        assertTrue(state.profileState is ScreenState.Error)
        assertEquals("", state.name)
    }

    @Test
    fun `when SyncProfile from host then shows its profile without hitting the API`() {
        viewModel.onIntent(ProfileIntent.SyncProfile(ProfileSource(profile)))

        val state = viewModel.state.value
        assertEquals(ScreenState.success(Unit), state.profileState)
        assertEquals("Robet Davis Chaniago", state.name)
        assertEquals("0813****5566", state.phoneNumber)
        coVerify(exactly = 0) { getProfileUseCase() }
    }

    @Test
    fun `given host has no profile yet when SyncProfile then keeps current state`() {
        viewModel.onIntent(ProfileIntent.SyncProfile(ProfileSource(null)))

        assertEquals(ScreenState.default<Unit>(), viewModel.state.value.profileState)
    }

    @Test
    fun `when toggle biometric on then emits navigate to biometric tnc without enabling`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(ProfileIntent.ToggleBiometric(true))
            assertEquals(ProfileEffect.NavigateToBiometricTnc, awaitItem())
        }
        assertFalse(viewModel.state.value.isBiometricEnabled)
    }

    @Test
    fun `when activate biometric succeeds then biometric switch is on and success sheet is visible`() {
        viewModel.onIntent(ProfileIntent.ActivateBiometric)
        assertTrue(viewModel.state.value.isBiometricEnabled)
        assertTrue(viewModel.state.value.isBiometricSuccessSheetVisible)
        assertFalse(viewModel.state.value.isUpdatingBiometric)
        coVerify(exactly = 1) { activateBiometricUseCase() }
    }

    @Test
    fun `when dismiss biometric success sheet then sheet is hidden`() {
        viewModel.onIntent(ProfileIntent.ActivateBiometric)
        assertTrue(viewModel.state.value.isBiometricSuccessSheetVisible)

        viewModel.onIntent(ProfileIntent.DismissBiometricSuccessSheet)
        assertFalse(viewModel.state.value.isBiometricSuccessSheetVisible)
    }

    @Test
    fun `when activate biometric fails then shows error snackbar and switch stays off`() = runTest {
        coEvery { activateBiometricUseCase() } throws ApiException(
            httpStatusCode = 500,
            message = "Server error"
        )

        viewModel.effect.test {
            viewModel.onIntent(ProfileIntent.ActivateBiometric)
            assertEquals(ProfileEffect.ShowBiometricActivationFailed, awaitItem())
        }
        assertFalse(viewModel.state.value.isBiometricEnabled)
        assertFalse(viewModel.state.value.isUpdatingBiometric)
    }

    @Test
    fun `when toggle biometric off then biometric is disabled`() {
        viewModel.onIntent(ProfileIntent.ActivateBiometric)
        viewModel.onIntent(ProfileIntent.ToggleBiometric(false))
        assertFalse(viewModel.state.value.isBiometricEnabled)
        assertFalse(viewModel.state.value.isUpdatingBiometric)
        coVerify(exactly = 1) { deactivateBiometricUseCase() }
    }

    @Test
    fun `when deactivate biometric fails then shows general error without retry and switch stays on`() =
        runTest {
        coEvery { deactivateBiometricUseCase() } throws ApiException(
            httpStatusCode = 500,
            message = "Server error"
        )
        viewModel.onIntent(ProfileIntent.ActivateBiometric)

            viewModel.onIntent(ProfileIntent.ToggleBiometric(false))

            val error = viewModel.state.value.generalError
            assertNotNull(error)
            assertNull(error?.retry)
        assertTrue(viewModel.state.value.isBiometricEnabled)
        assertFalse(viewModel.state.value.isUpdatingBiometric)
    }

    @Test
    fun `when profile fails to load then shows general error that reloads it`() = runTest {
        coEvery { getProfileUseCase() } throws RuntimeException("Server error")

        viewModel.onIntent(ProfileIntent.LoadData)

        assertEquals(ProfileIntent.LoadData, viewModel.state.value.generalError?.retry)

        viewModel.onIntent(ProfileIntent.DismissGeneralError)
        assertNull(viewModel.state.value.generalError)
    }

    @Test
    fun `when edit profile clicked then emits navigate to edit profile`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(ProfileIntent.EditProfile)
            assertEquals(ProfileEffect.NavigateToEditProfile, awaitItem())
        }
    }

    @Test
    fun `when menu item clicked then emits navigate to menu`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(ProfileIntent.ClickMenuItem(ProfileMenuType.Faq))
            assertEquals(ProfileEffect.NavigateToMenu(ProfileMenuType.Faq), awaitItem())
        }
    }

    @Test
    fun `when logout clicked then emits navigate to logout`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(ProfileIntent.Logout)
            assertEquals(ProfileEffect.NavigateToLogout, awaitItem())
        }
    }
}