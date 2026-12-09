package com.bsb.newmobile.membership.presentation.welcome

import app.cash.turbine.test
import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.storage.ActivationStorage
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.storage.LoginSecurityStorageCleaner
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.membership.MainCoroutineRule
import com.bsb.newmobile.membership.domain.usecase.LoginWithBiometricUseCase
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
class WelcomeViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val isActivated = MutableStateFlow(false)
    private val activationStorage: ActivationStorage = mockk {
        every { isActivated } returns this@WelcomeViewModelTest.isActivated
    }
    private val isBiometricActive = MutableStateFlow(false)
    private val biometricStorage: BiometricStorage = mockk {
        every { isBiometricActive } returns this@WelcomeViewModelTest.isBiometricActive
    }
    private val loginSecurityStorageCleaner: LoginSecurityStorageCleaner = mockk(relaxed = true)
    private val loginWithBiometricUseCase: LoginWithBiometricUseCase = mockk(relaxed = true)
    private val proof = BiometricLoginProof("time", "nonce", "sig")

    @Before
    fun setUp() {
        coEvery { activationStorage.setWelcomeReached(any()) } returns Unit
    }

    private fun createViewModel() =
        WelcomeViewModel(
            activationStorage,
            biometricStorage,
            loginSecurityStorageCleaner,
            loginWithBiometricUseCase
        )

    @Test
    fun `when WelcomeViewModel initialized then marks welcome as reached`() = runTest {
        // When
        val viewModel = createViewModel()

        // Then
        assertTrue(viewModel.state.value.isWelcomeReached)
        coVerify(exactly = 1) { activationStorage.setWelcomeReached(true) }
    }

    @Test
    fun `when storages change then state is updated`() = runTest {
        // Given
        val viewModel = createViewModel()

        // When
        isActivated.value = true
        isBiometricActive.value = true

        // Then
        assertTrue(viewModel.state.value.isActivated)
        assertTrue(viewModel.state.value.isBiometricActive)
    }

    @Test
    fun `given not activated when start clicked then emits NavigateToActivation effect`() =
        runTest {
        // Given
        val viewModel = createViewModel()

        viewModel.effect.test {
            // When
            viewModel.onIntent(WelcomeIntent.OnStartClick)

            // Then
            assertEquals(WelcomeEffect.NavigateToActivation, awaitItem())
        }
    }

    @Test
    fun `given activated when start clicked then emits NavigateToLogin effect`() = runTest {
        // Given
        isActivated.value = true
        val viewModel = createViewModel()

        viewModel.effect.test {
            // When
            viewModel.onIntent(WelcomeIntent.OnStartClick)

            // Then
            assertEquals(WelcomeEffect.NavigateToLogin, awaitItem())
        }
    }

    @Test
    fun `when biometric auth succeeds then emits NavigateToHome effect`() = runTest {
        // Given
        val viewModel = createViewModel()

        viewModel.effect.test {
            // When
            viewModel.onIntent(WelcomeIntent.OnBiometricAuthSuccess(proof))

            // Then
            assertEquals(WelcomeEffect.NavigateToHome, awaitItem())
        }
        coVerify(exactly = 1) { loginWithBiometricUseCase("time", "nonce", "sig") }
        assertFalse(viewModel.state.value.isBiometricLoginLoading)
    }

    @Test
    fun `when biometric login fails then shows general error and stays on welcome`() = runTest {
        // Given
        coEvery { loginWithBiometricUseCase(any(), any(), any()) } throws ApiException(
            httpStatusCode = 401,
            message = "Signature invalid"
        )
        val viewModel = createViewModel()

        viewModel.effect.test {
            // When
            viewModel.onIntent(WelcomeIntent.OnBiometricAuthSuccess(proof))

            // Then
            expectNoEvents()
        }
        assertEquals(Unit, viewModel.state.value.generalError?.retry)
        assertFalse(viewModel.state.value.isBiometricLoginLoading)

        viewModel.onIntent(WelcomeIntent.DismissGeneralError)
        assertNull(viewModel.state.value.generalError)
    }

    @Test
    fun `given biometric not activated when biometric login fails then navigates to login`() =
        runTest {
            // Given
            coEvery { loginWithBiometricUseCase(any(), any(), any()) } throws ApiException(
                httpStatusCode = 400,
                code = "E_AUTH_10",
                message = "Biometrik belum aktif"
            )
            val viewModel = createViewModel()

            viewModel.effect.test {
                // When
                viewModel.onIntent(WelcomeIntent.OnBiometricAuthSuccess(proof))

                // Then
                assertEquals(WelcomeEffect.ShowToast("Biometrik belum aktif"), awaitItem())
                assertEquals(WelcomeEffect.NavigateToLogin, awaitItem())
            }
            assertNull(viewModel.state.value.generalError)
            assertFalse(viewModel.state.value.isBiometricLoginLoading)
        }

    @Test
    fun `when dev reset clicked then clears login security storage and emits NavigateToSplash effect`() =
        runTest {
            // Given
            val viewModel = createViewModel()

            viewModel.effect.test {
                // When
                viewModel.onIntent(WelcomeIntent.OnDevResetClick)

                // Then
                assertEquals(WelcomeEffect.NavigateToSplash, awaitItem())
                coVerify(exactly = 1) { loginSecurityStorageCleaner.clear() }
            }
        }
}
