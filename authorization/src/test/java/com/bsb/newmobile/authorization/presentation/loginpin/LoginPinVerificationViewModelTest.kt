package com.bsb.newmobile.authorization.presentation.loginpin

import app.cash.turbine.test
import com.bsb.newmobile.authorization.MainCoroutineRule
import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.shared.domain.usecase.LoginWithBiometricProofUseCase
import com.bsb.newmobile.shared.domain.usecase.VerifyLoginPinUseCase
import com.bsb.newmobile.core.exceptions.ApiException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginPinVerificationViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val isBiometricActive = MutableStateFlow(false)
    private val biometricStorage: BiometricStorage = mockk {
        every { isBiometricActive } returns this@LoginPinVerificationViewModelTest.isBiometricActive
    }
    private val loginWithBiometricProofUseCase: LoginWithBiometricProofUseCase =
        mockk(relaxed = true)
    private val verifyLoginPinUseCase: VerifyLoginPinUseCase = mockk(relaxed = true)
    private val proof = BiometricLoginProof("time", "nonce", "sig")
    private lateinit var viewModel: LoginPinVerificationViewModel

    @Before
    fun setUp() {
        viewModel = LoginPinVerificationViewModel(
            biometricStorage,
            loginWithBiometricProofUseCase,
            verifyLoginPinUseCase
        )
    }

    private fun enterPin(pin: String) {
        pin.forEach { viewModel.onIntent(LoginPinVerificationIntent.OnNumberClick(it.toString())) }
    }

    @Test
    fun `when number clicked then currentPin is updated`() = runTest {
        // When
        enterPin("12")

        // Then
        assertEquals("12", viewModel.state.value.currentPin)
        assertEquals(2, viewModel.state.value.pinLength)
    }

    @Test
    fun `when delete clicked then last digit is removed`() = runTest {
        // Given
        enterPin("12")

        // When
        viewModel.onIntent(LoginPinVerificationIntent.OnDeleteClick)

        // Then
        assertEquals("1", viewModel.state.value.currentPin)
    }

    @Test
    fun `when 6 digits entered then emits NavigateToHome`() = runTest {
        viewModel.effect.test {
            // When
            enterPin("123456")

            // Then
            assertEquals(LoginPinVerificationEffect.NavigateToHome, awaitItem())
            assertTrue(viewModel.state.value.isSuccess)
        }
        coVerify(exactly = 1) { verifyLoginPinUseCase("123456") }
    }

    @Test
    fun `when PIN login fails then shows pin error with api message`() = runTest {
        // Given
        coEvery { verifyLoginPinUseCase(any()) } throws ApiException(
            httpStatusCode = 401,
            message = "PIN akses salah"
        )

        // When
        enterPin("123456")

        // Then
        assertTrue(viewModel.state.value.isError)
        assertEquals("PIN akses salah", viewModel.state.value.errorMessage)
        assertEquals(6, viewModel.state.value.pinLength)
        assertFalse(viewModel.state.value.isSuccess)
        assertFalse(viewModel.state.value.isLoginLoading)
    }

    @Test
    fun `given login pin not activated when PIN login fails then navigates to login`() = runTest {
        // Given
        coEvery { verifyLoginPinUseCase(any()) } throws ApiException(
            httpStatusCode = 400,
            code = "E_AUTH_9",
            message = "PIN belum aktif"
        )

        viewModel.effect.test {
            // When
            enterPin("123456")

            // Then
            assertEquals(LoginPinVerificationEffect.NavigateToLogin, awaitItem())
        }
        assertEquals("", viewModel.state.value.currentPin)
        assertFalse(viewModel.state.value.isError)
        assertFalse(viewModel.state.value.isLoginLoading)
    }

    @Test
    fun `when digits entered after success then pin is not changed`() = runTest {
        // Given
        enterPin("123456")

        // When
        enterPin("7")
        viewModel.onIntent(LoginPinVerificationIntent.OnDeleteClick)

        // Then
        assertEquals("123456", viewModel.state.value.currentPin)
    }

    @Test
    fun `when login with password clicked then emits NavigateToLoginWithPassword`() = runTest {
        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginPinVerificationIntent.OnLoginWithPasswordClick)

            // Then
            assertEquals(LoginPinVerificationEffect.NavigateToLoginWithPassword, awaitItem())
        }
    }

    @Test
    fun `when biometric storage changes then isBiometricActive is updated`() = runTest {
        // Given
        assertFalse(viewModel.state.value.isBiometricActive)

        // When
        isBiometricActive.value = true

        // Then
        assertTrue(viewModel.state.value.isBiometricActive)
    }

    @Test
    fun `given biometric active when biometric clicked then emits ShowBiometricPrompt`() = runTest {
        // Given
        isBiometricActive.value = true

        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginPinVerificationIntent.OnBiometricClick)

            // Then
            assertEquals(LoginPinVerificationEffect.ShowBiometricPrompt, awaitItem())
        }
    }

    @Test
    fun `given biometric inactive when biometric clicked then emits nothing`() = runTest {
        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginPinVerificationIntent.OnBiometricClick)

            // Then
            expectNoEvents()
        }
    }

    @Test
    fun `when biometric auth succeeds then emits NavigateToHome`() = runTest {
        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginPinVerificationIntent.OnBiometricAuthSuccess(proof))

            // Then
            assertEquals(LoginPinVerificationEffect.NavigateToHome, awaitItem())
            assertTrue(viewModel.state.value.isSuccess)
        }
        coVerify(exactly = 1) { loginWithBiometricProofUseCase(proof) }
    }

    @Test
    fun `given biometric not activated when biometric login fails then navigates to login`() =
        runTest {
            // Given
            coEvery { loginWithBiometricProofUseCase(any()) } throws ApiException(
                httpStatusCode = 400,
                code = "E_AUTH_10",
                message = "Biometrik belum aktif"
            )

            viewModel.effect.test {
                // When
                viewModel.onIntent(LoginPinVerificationIntent.OnBiometricAuthSuccess(proof))

                // Then
                assertEquals(LoginPinVerificationEffect.NavigateToLogin, awaitItem())
            }
            assertFalse(viewModel.state.value.isLoginLoading)
        }

    @Test
    fun `when biometric login fails then shows pin error with api message`() = runTest {
        // Given
        coEvery { loginWithBiometricProofUseCase(any()) } throws ApiException(
            httpStatusCode = 401,
            message = "Signature invalid"
        )

        // When
        viewModel.onIntent(LoginPinVerificationIntent.OnBiometricAuthSuccess(proof))

        // Then
        assertTrue(viewModel.state.value.isError)
        assertEquals("Signature invalid", viewModel.state.value.errorMessage)
        assertFalse(viewModel.state.value.isSuccess)
        assertFalse(viewModel.state.value.isLoginLoading)
    }
}
