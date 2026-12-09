package com.bsb.newmobile.authorization.presentation.loginpin

import app.cash.turbine.test
import com.bsb.newmobile.authorization.MainCoroutineRule
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.shared.domain.usecase.CreateLoginPinUseCase
import com.bsb.newmobile.core.exceptions.ApiException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginPinViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val loginPinStorage: LoginPinStorage = mockk(relaxed = true)
    private val createLoginPinUseCase: CreateLoginPinUseCase = mockk(relaxed = true)
    private lateinit var viewModel: LoginPinViewModel

    @Before
    fun setUp() {
        viewModel = LoginPinViewModel(loginPinStorage, createLoginPinUseCase)
    }

    private fun enterPin(pin: String) {
        pin.forEach { viewModel.onIntent(LoginPinIntent.OnNumberClick(it.toString())) }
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
    fun `when more than 6 digits entered then extra digits are ignored`() = runTest {
        // When
        enterPin("8391527")

        // Then
        assertEquals("839152", viewModel.state.value.currentPin)
    }

    @Test
    fun `when delete clicked then last digit is removed`() = runTest {
        // Given
        enterPin("12")

        // When
        viewModel.onIntent(LoginPinIntent.OnDeleteClick)

        // Then
        assertEquals("1", viewModel.state.value.currentPin)
    }

    @Test
    fun `when 6 valid digits entered in CREATE step then advances to CONFIRM step`() = runTest {
        // When
        enterPin("839152")
        advanceTimeBy(300)

        // Then
        assertEquals(LoginPinStep.CONFIRM, viewModel.state.value.step)
        assertEquals("", viewModel.state.value.currentPin)
        assertEquals("839152", viewModel.state.value.createdPin)
    }

    @Test
    fun `when weak PIN entered in CREATE step then stays in CREATE step and shows weak pin error`() = runTest {
        // When
        enterPin("123456")

        // Then
        assertEquals(LoginPinStep.CREATE, viewModel.state.value.step)
        assertTrue(viewModel.state.value.isError)
        assertEquals(
            "PIN tidak boleh berupa angka berurutan, angka yang sama, nomor telepon atau tanggal lahir. Silakan buat PIN yang lebih aman.",
            viewModel.state.value.errorMessage
        )
    }

    @Test
    fun `when matching 6 digits entered in CONFIRM step then emits OnLoginPinCreated`() = runTest {
        // Given
        enterPin("839152")
        advanceTimeBy(300)

        viewModel.effect.test {
            // When
            enterPin("839152")

            // Then
            assertEquals(LoginPinEffect.OnLoginPinCreated, awaitItem())
            assertTrue(viewModel.state.value.isSuccess)
            assertFalse(viewModel.state.value.isSubmitting)
            coVerify(exactly = 1) { createLoginPinUseCase("839152") }
            coVerify(exactly = 1) { loginPinStorage.setLoginPinActive(true) }
        }
    }

    @Test
    fun `when create login PIN fails then resets to CREATE step and shows pin error with mapped message`() = runTest {
        // Given
        coEvery { createLoginPinUseCase(any()) } throws ApiException(
            httpStatusCode = 400,
            message = "Pola PIN lemah"
        )
        enterPin("839152")
        advanceTimeBy(300)
        assertEquals(LoginPinStep.CONFIRM, viewModel.state.value.step)

        // When
        enterPin("839152")

        // Then
        assertTrue(viewModel.state.value.isError)
        assertEquals(
            "PIN tidak boleh berupa angka berurutan, angka yang sama, nomor telepon atau tanggal lahir. Silakan buat PIN yang lebih aman.",
            viewModel.state.value.errorMessage
        )
        assertEquals(LoginPinStep.CREATE, viewModel.state.value.step)
        assertEquals("", viewModel.state.value.currentPin)
        assertEquals("", viewModel.state.value.createdPin)
        assertFalse(viewModel.state.value.isSuccess)
        assertFalse(viewModel.state.value.isSubmitting)
        coVerify(exactly = 0) { loginPinStorage.setLoginPinActive(any()) }
    }

    @Test
    fun `when mismatching 6 digits entered in CONFIRM step then shows pin error`() = runTest {
        // Given
        enterPin("839152")
        advanceTimeBy(300)

        // When
        enterPin("592741")

        // Then
        assertTrue(viewModel.state.value.isError)
        assertEquals(6, viewModel.state.value.pinLength)
        assertEquals(LoginPinStep.CONFIRM, viewModel.state.value.step)
        coVerify(exactly = 0) { loginPinStorage.setLoginPinActive(any()) }
    }

    @Test
    fun `given pin mismatch when next number clicked then starts a fresh entry`() = runTest {
        // Given
        enterPin("839152")
        advanceTimeBy(300)
        enterPin("592741")

        // When
        viewModel.onIntent(LoginPinIntent.OnNumberClick("1"))

        // Then
        assertFalse(viewModel.state.value.isError)
        assertEquals("1", viewModel.state.value.currentPin)
    }

    @Test
    fun `when back clicked in CONFIRM step then returns to CREATE step`() = runTest {
        // Given
        enterPin("839152")
        advanceTimeBy(300)

        // When
        viewModel.onIntent(LoginPinIntent.OnBackClick)

        // Then
        assertEquals(LoginPinStep.CREATE, viewModel.state.value.step)
        assertEquals("", viewModel.state.value.currentPin)
        assertEquals("", viewModel.state.value.createdPin)
    }

    @Test
    fun `when back clicked in CREATE step then shows cancel sheet`() = runTest {
        // When
        viewModel.onIntent(LoginPinIntent.OnBackClick)

        // Then
        assertTrue(viewModel.state.value.isCancelCreatePinSheetVisible)
    }

    @Test
    fun `when cancel sheet dismissed then sheet is hidden and stays on screen`() = runTest {
        // Given
        viewModel.onIntent(LoginPinIntent.OnBackClick)

        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginPinIntent.OnCancelCreatePinDismiss)

            // Then
            assertFalse(viewModel.state.value.isCancelCreatePinSheetVisible)
            expectNoEvents()
        }
    }

    @Test
    fun `when cancel sheet confirmed then emits NavigateBack effect`() = runTest {
        // Given
        viewModel.onIntent(LoginPinIntent.OnBackClick)

        viewModel.effect.test {
            // When
            viewModel.onIntent(LoginPinIntent.OnCancelCreatePinConfirm)

            // Then
            assertEquals(LoginPinEffect.NavigateBack, awaitItem())
            assertFalse(viewModel.state.value.isCancelCreatePinSheetVisible)
        }
    }
}