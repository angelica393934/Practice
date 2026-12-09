package com.bsb.newmobile.membership.presentation.createpassword

import app.cash.turbine.test
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.membership.MainCoroutineRule
import com.bsb.newmobile.membership.domain.model.CreateCredentialsData
import com.bsb.newmobile.membership.domain.usecase.CreateCredentialsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreatePasswordViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val createCredentialsUseCase: CreateCredentialsUseCase = mockk()
    private lateinit var viewModel: CreatePasswordViewModel

    @Before
    fun setUp() {
        viewModel = CreatePasswordViewModel(createCredentialsUseCase)
    }

    private fun fillValidForm(password: String = "Pass123") {
        viewModel.onIntent(CreatePasswordIntent.Init("robet01"))
        viewModel.onIntent(CreatePasswordIntent.OnPasswordChange(password))
        viewModel.onIntent(CreatePasswordIntent.OnConfirmPasswordChange(password))
        viewModel.onIntent(CreatePasswordIntent.OnRulesValidityChange(true))
    }

    @Test
    fun `when Init intent sent then state holds userId`() = runTest {
        // When
        viewModel.onIntent(CreatePasswordIntent.Init("robet01"))

        // Then
        assertEquals("robet01", viewModel.state.value.userId)
    }

    @Test
    fun `given passwords do not match when continue clicked then shows confirm error`() =
        runTest {
            // Given
            fillValidForm()
            viewModel.onIntent(CreatePasswordIntent.OnConfirmPasswordChange("Pass124"))
            assertFalse(viewModel.state.value.isConfirmPasswordError)

            // When
            viewModel.onIntent(CreatePasswordIntent.OnContinueClick)

            // Then
            assertTrue(viewModel.state.value.isConfirmPasswordError)
            assertTrue(viewModel.state.value.isConfirmPasswordMismatch)
            assertFalse(viewModel.state.value.isPasswordError)
            coVerify(exactly = 0) { createCredentialsUseCase(any(), any()) }
        }

    @Test
    fun `given empty form when continue clicked then shows both password errors`() = runTest {
        // Given
        viewModel.onIntent(CreatePasswordIntent.Init("robet01"))

        // When
        viewModel.onIntent(CreatePasswordIntent.OnContinueClick)

        // Then
        assertTrue(viewModel.state.value.isPasswordError)
        assertTrue(viewModel.state.value.isConfirmPasswordError)
        assertFalse(viewModel.state.value.isConfirmPasswordMismatch)
    }

    @Test
    fun `given errors shown when password cleared then validation errors are reset`() = runTest {
        // Given
        viewModel.onIntent(CreatePasswordIntent.Init("robet01"))
        viewModel.onIntent(CreatePasswordIntent.OnPasswordChange("abc"))
        viewModel.onIntent(CreatePasswordIntent.OnContinueClick)
        assertTrue(viewModel.state.value.isPasswordError)

        // When
        viewModel.onIntent(CreatePasswordIntent.OnPasswordChange(""))

        // Then
        assertFalse(viewModel.state.value.isSubmitAttempted)
        assertFalse(viewModel.state.value.isPasswordError)
        assertFalse(viewModel.state.value.isConfirmPasswordError)
    }

    @Test
    fun `given rules invalid when continue clicked then does not create credentials`() = runTest {
        // Given
        fillValidForm()
        viewModel.onIntent(CreatePasswordIntent.OnRulesValidityChange(false))

        // When
        viewModel.onIntent(CreatePasswordIntent.OnContinueClick)

        // Then
        coVerify(exactly = 0) { createCredentialsUseCase(any(), any()) }
    }

    @Test
    fun `given valid form when continue clicked then creates credentials and navigates to create mpin`() =
        runTest {
            // Given
            val data = CreateCredentialsData(userId = "robet01")
            coEvery { createCredentialsUseCase("robet01", "Pass123") } returns data
            fillValidForm()

            viewModel.effect.test {
                // When
                viewModel.onIntent(CreatePasswordIntent.OnContinueClick)

                // Then
                assertEquals(CreatePasswordEffect.NavigateToCreateMpin, awaitItem())
            }
            assertEquals(ScreenState.success(data), viewModel.state.value.createCredentialsState)
            coVerify(exactly = 1) { createCredentialsUseCase("robet01", "Pass123") }
        }

    @Test
    fun `given use case fails when continue clicked then emits error state and snackbar`() = runTest {
        // Given
        coEvery { createCredentialsUseCase("robet01", "Pass123") } throws ApiException(
            httpStatusCode = 400,
            code = "E_AUTH_9",
            message = "Kata sandi tidak memenuhi aturan"
        )
        fillValidForm()

        viewModel.effect.test {
            // When
            viewModel.onIntent(CreatePasswordIntent.OnContinueClick)

            // Then
            val effect = awaitItem() as CreatePasswordEffect.ShowSnackbar
            assertEquals("Kata sandi tidak memenuhi aturan", effect.message)
        }
        assertTrue(viewModel.state.value.createCredentialsState is ScreenState.Error)
        assertTrue(viewModel.state.value.isContinueEnabled)
    }

    @Test
    fun `when back clicked then shows cancel activation sheet`() = runTest {
        // When
        viewModel.onIntent(CreatePasswordIntent.OnBackClick)

        // Then
        assertTrue(viewModel.state.value.isCancelActivationSheetVisible)
    }

    @Test
    fun `when cancel activation dismissed then hides sheet without navigating`() = runTest {
        viewModel.effect.test {
            // Given
            viewModel.onIntent(CreatePasswordIntent.OnBackClick)

            // When
            viewModel.onIntent(CreatePasswordIntent.OnCancelActivationDismiss)

            // Then
            assertFalse(viewModel.state.value.isCancelActivationSheetVisible)
            expectNoEvents()
        }
    }

    @Test
    fun `when cancel activation confirmed then hides sheet and navigates to input phone number`() =
        runTest {
            viewModel.effect.test {
                // Given
            viewModel.onIntent(CreatePasswordIntent.OnBackClick)

                // When
                viewModel.onIntent(CreatePasswordIntent.OnCancelActivationConfirm)

            // Then
                assertEquals(CreatePasswordEffect.NavigateToInputPhoneNumber, awaitItem())
                assertFalse(viewModel.state.value.isCancelActivationSheetVisible)
        }
    }
}
