package com.bsb.newmobile.membership.presentation.login

import app.cash.turbine.test
import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.authorization.storage.LoginSecurityStorageCleaner
import com.bsb.newmobile.authorization.storage.RememberedUser
import com.bsb.newmobile.authorization.storage.RememberedUserStorage
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.membership.MainCoroutineRule
import com.bsb.newmobile.membership.domain.model.Customer
import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.usecase.LoginWithBiometricUseCase
import com.bsb.newmobile.membership.domain.usecase.LoginWithPasswordUseCase
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val loginWithPasswordUseCase: LoginWithPasswordUseCase = mockk()
    private val loginWithBiometricUseCase: LoginWithBiometricUseCase = mockk()
    private val proof = BiometricLoginProof("time", "nonce", "sig")
    private val isBiometricActive = MutableStateFlow(false)
    private val biometricStorage: BiometricStorage = mockk {
        every { isBiometricActive } returns this@LoginViewModelTest.isBiometricActive
    }
    private val isLoginPinActive = MutableStateFlow(false)
    private val loginPinStorage: LoginPinStorage = mockk {
        every { isLoginPinActive } returns this@LoginViewModelTest.isLoginPinActive
    }
    private val rememberedUser = MutableStateFlow<RememberedUser?>(null)
    private val rememberedUserStorage: RememberedUserStorage = mockk(relaxed = true) {
        every { rememberedUser } returns this@LoginViewModelTest.rememberedUser
    }
    private val loginSecurityStorageCleaner: LoginSecurityStorageCleaner = mockk(relaxed = true)
    private val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase = mockk(relaxed = true)
    private lateinit var viewModel: LoginViewModel

    private val loginData = LoginData(
        accessToken = "acc",
        refreshToken = "ref",
        expiresIn = 900,
        customer = Customer("Robet", "0813 **** 5566"),
        biometricEnabled = false,
        loginPinEnabled = false
    )

    @Before
    fun setUp() {
        viewModel = LoginViewModel(
            loginWithPasswordUseCase,
            loginWithBiometricUseCase,
            biometricStorage,
            loginPinStorage,
            rememberedUserStorage,
            loginSecurityStorageCleaner,
            syncPushFcmTokenUseCase
        )
    }

    @Test
    fun `when inputs changed then state is updated`() = runTest {
        // When
        viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))
        viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))
        viewModel.onIntent(LoginIntent.OnRememberUserIdChange(true))

        // Then
        val state = viewModel.state.value
        assertEquals("robet01", state.userId)
        assertEquals("Secret123", state.password)
        assertTrue(state.rememberUserId)
        assertTrue(state.isLoginEnabled)
    }

    @Test
    fun `given empty inputs then login button stays enabled`() {
        assertTrue(viewModel.state.value.isLoginEnabled)
    }

    @Test
    fun `given empty password when login clicked then shows password error without calling use case`() =
        runTest {
            // Given
            viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))

            // When
            viewModel.onIntent(LoginIntent.OnLoginClick)

            // Then
            val state = viewModel.state.value
            assertFalse(state.isUserIdEmptyError)
            assertTrue(state.isPasswordEmptyError)
            coVerify(exactly = 0) { loginWithPasswordUseCase(any(), any()) }
        }

    @Test
    fun `given both inputs empty when login clicked then shows both field errors`() = runTest {
        // Given
        viewModel.onIntent(LoginIntent.OnUserIdChange("  "))

        // When
        viewModel.onIntent(LoginIntent.OnLoginClick)

        // Then
        val state = viewModel.state.value
        assertTrue(state.isUserIdEmptyError)
        assertTrue(state.isPasswordEmptyError)
        coVerify(exactly = 0) { loginWithPasswordUseCase(any(), any()) }
    }

    @Test
    fun `given empty field error when that field is typed in then its error is cleared`() =
        runTest {
            // Given
            viewModel.onIntent(LoginIntent.OnLoginClick)

            // When
            viewModel.onIntent(LoginIntent.OnUserIdChange("r"))

            // Then
            val state = viewModel.state.value
            assertFalse(state.isUserIdEmptyError)
            assertTrue(state.isPasswordEmptyError)
        }

    @Test
    fun `given valid credentials when login clicked then logs in and navigates to home`() = runTest {
        // Given
        coEvery { loginWithPasswordUseCase("robet01", "Secret123") } returns loginData
        viewModel.onIntent(LoginIntent.OnUserIdChange("robet01 "))
        viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))

        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginIntent.OnLoginClick)

            // Then
            assertEquals(LoginEffect.NavigateToHome, awaitItem())
        }
        assertEquals(ScreenState.success(loginData), viewModel.state.value.loginState)
        coVerify(exactly = 1) { loginWithPasswordUseCase("robet01", "Secret123") }
    }

    @Test
    fun `given use case fails when login clicked then shows generic credential error`() = runTest {
        // Given
        coEvery { loginWithPasswordUseCase("robet01", "wrong") } throws ApiException(
            httpStatusCode = 401,
            code = "E_AUTH_1",
            message = "ID Pengguna atau kata sandi tidak sesuai"
        )
        viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))
        viewModel.onIntent(LoginIntent.OnPasswordChange("wrong"))

        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginIntent.OnLoginClick)

            // Then
            expectNoEvents()
        }
        assertTrue(viewModel.state.value.loginState is ScreenState.Error)
        assertTrue(viewModel.state.value.isCredentialError)
        assertTrue(viewModel.state.value.isLoginEnabled)
    }

    @Test
    fun `given credential error when input changed then error is cleared`() = runTest {
        // Given
        coEvery { loginWithPasswordUseCase(any(), any()) } throws RuntimeException("timeout")
        viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))
        viewModel.onIntent(LoginIntent.OnPasswordChange("wrong"))
        viewModel.onIntent(LoginIntent.OnLoginClick)
        assertTrue(viewModel.state.value.isCredentialError)

        // When
        viewModel.onIntent(LoginIntent.OnPasswordChange("wrong1"))

        // Then
        assertFalse(viewModel.state.value.isCredentialError)
    }

    @Test
    fun `given biometric is inactive when initialized then biometric button is hidden`() {
        assertFalse(viewModel.state.value.isBiometricActive)
    }

    @Test
    fun `given biometric becomes active then biometric button is shown`() {
        isBiometricActive.value = true
        assertTrue(viewModel.state.value.isBiometricActive)
    }

    @Test
    fun `given login PIN is inactive when initialized then PIN access link is hidden`() {
        assertFalse(viewModel.state.value.isLoginPinActive)
    }

    @Test
    fun `given login PIN becomes active then PIN access link is shown`() {
        isLoginPinActive.value = true
        assertTrue(viewModel.state.value.isLoginPinActive)
    }

    @Test
    fun `when biometric auth succeeds then logs in and emits NavigateToHome`() = runTest {
        coEvery { loginWithBiometricUseCase("time", "nonce", "sig") } returns loginData

        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginIntent.OnBiometricAuthSuccess(proof))

            // Then
            assertEquals(LoginEffect.NavigateToHome, awaitItem())
        }
        coVerify(exactly = 1) { loginWithBiometricUseCase("time", "nonce", "sig") }
    }

    @Test
    fun `when biometric login fails then shows general error without credential error`() = runTest {
        coEvery { loginWithBiometricUseCase(any(), any(), any()) } throws ApiException(
            httpStatusCode = 401,
            message = "Signature invalid"
        )

        // When
        viewModel.onIntent(LoginIntent.OnBiometricAuthSuccess(proof))

        // Then
        assertEquals(Unit, viewModel.state.value.generalError?.retry)
        assertFalse(viewModel.state.value.isCredentialError)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `when dev reset clicked then clears login security storage and emits NavigateToSplash`() =
        runTest {
            viewModel.effect.test {
                // When
                viewModel.onIntent(LoginIntent.OnDevResetClick)

                // Then
                assertEquals(LoginEffect.NavigateToSplash, awaitItem())
                coVerify(exactly = 1) { loginSecurityStorageCleaner.clear() }
            }
        }

    @Test
    fun `given remembered user stored then state shows it with remember checked`() {
        // When
        rememberedUser.value = RememberedUser("robet01", "Robet Davis")

        // Then
        val state = viewModel.state.value
        assertEquals(RememberedUser("robet01", "Robet Davis"), state.rememberedUser)
        assertEquals("robet01", state.userId)
        assertTrue(state.rememberUserId)
    }

    @Test
    fun `given no remembered user then typed user id is kept`() {
        // Given
        rememberedUser.value = RememberedUser("robet01", "Robet Davis")
        viewModel.onIntent(LoginIntent.OnUserIdChange("other01"))

        // When
        rememberedUser.value = null

        // Then
        assertNull(viewModel.state.value.rememberedUser)
        assertEquals("other01", viewModel.state.value.userId)
    }

    @Test
    fun `given remember checked when login succeeds then saves user with trimmed id`() = runTest {
        coEvery { loginWithPasswordUseCase("robet01", "Secret123") } returns loginData
        viewModel.onIntent(LoginIntent.OnUserIdChange(" robet01 "))
        viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))
        viewModel.onIntent(LoginIntent.OnRememberUserIdChange(true))

        // When
        viewModel.onIntent(LoginIntent.OnLoginClick)

        // Then
        coVerify(exactly = 1) { rememberedUserStorage.save(RememberedUser("robet01", "Robet")) }
        coVerify(exactly = 0) { rememberedUserStorage.clear() }
    }

    @Test
    fun `given remember unchecked when login succeeds then clears saved user`() = runTest {
        coEvery { loginWithPasswordUseCase("robet01", "Secret123") } returns loginData
        rememberedUser.value = RememberedUser("robet01", "Robet")
        viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))
        viewModel.onIntent(LoginIntent.OnRememberUserIdChange(false))

        // When
        viewModel.onIntent(LoginIntent.OnLoginClick)

        // Then
        coVerify(exactly = 1) { rememberedUserStorage.clear() }
        coVerify(exactly = 0) { rememberedUserStorage.save(any()) }
    }

    @Test
    fun `when login fails then remembered user is untouched`() = runTest {
        coEvery { loginWithPasswordUseCase(any(), any()) } throws RuntimeException("timeout")
        viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))
        viewModel.onIntent(LoginIntent.OnPasswordChange("wrong"))
        viewModel.onIntent(LoginIntent.OnRememberUserIdChange(true))

        // When
        viewModel.onIntent(LoginIntent.OnLoginClick)

        // Then
        coVerify(exactly = 0) { rememberedUserStorage.save(any()) }
        coVerify(exactly = 0) { rememberedUserStorage.clear() }
    }

    @Test
    fun `given saving user fails when login succeeds then still navigates to home`() = runTest {
        coEvery { loginWithPasswordUseCase("robet01", "Secret123") } returns loginData
        coEvery { rememberedUserStorage.save(any()) } throws RuntimeException("disk full")
        viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))
        viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))
        viewModel.onIntent(LoginIntent.OnRememberUserIdChange(true))

        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginIntent.OnLoginClick)

            // Then
            assertEquals(LoginEffect.NavigateToHome, awaitItem())
        }
        assertFalse(viewModel.state.value.isCredentialError)
    }

    @Test
    fun `when remembered user cleared then storage and inputs are reset`() = runTest {
        rememberedUser.value = RememberedUser("robet01", "Robet")
        viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))

        // When
        viewModel.onIntent(LoginIntent.OnClearRememberedUser)

        // Then
        val state = viewModel.state.value
        assertNull(state.rememberedUser)
        assertEquals("", state.userId)
        assertEquals("", state.password)
        assertFalse(state.rememberUserId)
        coVerify(exactly = 1) { rememberedUserStorage.clear() }
    }

    @Test
    fun `when biometric login succeeds then remembered user is untouched`() = runTest {
        coEvery { loginWithBiometricUseCase(any(), any(), any()) } returns loginData

        // When
        viewModel.onIntent(LoginIntent.OnBiometricAuthSuccess(proof))

        // Then
        coVerify(exactly = 0) { rememberedUserStorage.save(any()) }
        coVerify(exactly = 0) { rememberedUserStorage.clear() }
    }

    @Test
    fun `when password login succeeds then syncPushFcmTokenUseCase is called`() = runTest {
        // Given
        coEvery { loginWithPasswordUseCase(any(), any()) } returns loginData
        viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))
        viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))

        // When
        viewModel.effect.test {
            viewModel.onIntent(LoginIntent.OnLoginClick)
            assertEquals(LoginEffect.NavigateToHome, awaitItem())
        }

        // Then
        coVerify(exactly = 1) { syncPushFcmTokenUseCase() }
    }

    @Test
    fun `when biometric login succeeds then syncPushFcmTokenUseCase is called`() = runTest {
        // Given
        coEvery { loginWithBiometricUseCase(any(), any(), any()) } returns loginData

        // When
        viewModel.effect.test {
            viewModel.onIntent(LoginIntent.OnBiometricAuthSuccess(proof))
            assertEquals(LoginEffect.NavigateToHome, awaitItem())
        }

        // Then
        coVerify(exactly = 1) { syncPushFcmTokenUseCase() }
    }

    @Test
    fun `given syncPushFcmTokenUseCase throws when password login succeeds then still navigates to home`() =
        runTest {
            // Given
            coEvery { loginWithPasswordUseCase(any(), any()) } returns loginData
            coEvery { syncPushFcmTokenUseCase() } throws RuntimeException("Network error")
            viewModel.onIntent(LoginIntent.OnUserIdChange("robet01"))
            viewModel.onIntent(LoginIntent.OnPasswordChange("Secret123"))

            // When
            viewModel.effect.test {
                viewModel.onIntent(LoginIntent.OnLoginClick)
                assertEquals(LoginEffect.NavigateToHome, awaitItem())
            }

            // Then
            coVerify(exactly = 1) { syncPushFcmTokenUseCase() }
        }
}
