package com.bsb.newmobile.authorization.presentation.phonenumber

import app.cash.turbine.test
import com.bsb.newmobile.authorization.MainCoroutineRule
import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.usecase.RequestActivationOtpUseCase
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.ScreenState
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
class ActivationInputPhoneNumberViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val requestActivationOtpUseCase: RequestActivationOtpUseCase = mockk()
    private lateinit var viewModel: ActivationInputPhoneNumberViewModel

    private val otpData = OtpData(
        otpRef = "otp_ref_1",
        maskedPhone = "0812 **** 2331",
        expiresIn = 180,
        resendIn = 60
    )

    @Before
    fun setUp() {
        viewModel = ActivationInputPhoneNumberViewModel(requestActivationOtpUseCase)
    }

    @Test
    fun `when phone number changed then state keeps digits only`() = runTest {
        // When
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("0812-8878 2331"))

        // Then
        assertEquals("081288782331", viewModel.state.value.phoneNumber)
        assertTrue(viewModel.state.value.isContinueEnabled)
    }

    @Test
    fun `given blank phone number when continue clicked then does not request otp`() = runTest {
        // When
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnContinueClick)

        // Then
        assertFalse(viewModel.state.value.isContinueEnabled)
        coVerify(exactly = 0) { requestActivationOtpUseCase(any()) }
    }

    @Test
    fun `given valid phone number when continue clicked then requests otp and navigates to otp`() = runTest {
        // Given
        coEvery { requestActivationOtpUseCase("081288782331") } returns otpData
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("081288782331"))

        viewModel.effect.test {
            // When
            viewModel.onIntent(ActivationInputPhoneNumberIntent.OnContinueClick)

            // Then
            assertEquals(
                ActivationInputPhoneNumberEffect.NavigateToOtp("081288782331", otpData),
                awaitItem()
            )
        }
        assertEquals(ScreenState.success(otpData), viewModel.state.value.requestOtpState)
        coVerify(exactly = 1) { requestActivationOtpUseCase("081288782331") }
    }

    @Test
    fun `given use case fails when continue clicked then shows api error inline`() = runTest {
        // Given
        coEvery { requestActivationOtpUseCase("081288782331") } throws ApiException(
            httpStatusCode = 404,
            code = "E_AUTH_7",
            message = "Nomor HP tidak terdaftar"
        )
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("081288782331"))

        // When
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnContinueClick)

        // Then
        assertTrue(viewModel.state.value.requestOtpState is ScreenState.Error)
        assertTrue(viewModel.state.value.isError)
        assertEquals("Nomor HP tidak terdaftar", viewModel.state.value.errorMessage)
        assertTrue(viewModel.state.value.isContinueEnabled)
    }

    @Test
    fun `given api error when phone number edited then error is cleared`() = runTest {
        // Given
        coEvery { requestActivationOtpUseCase("081288782331") } throws ApiException(
            httpStatusCode = 404,
            code = "E_AUTH_7",
            message = "Nomor HP tidak terdaftar"
        )
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("081288782331"))
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnContinueClick)

        // When
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("08128878233"))

        // Then
        assertFalse(viewModel.state.value.isError)
        assertEquals(null, viewModel.state.value.errorMessage)
    }

    @Test
    fun `when back clicked then emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            // When
            viewModel.onIntent(ActivationInputPhoneNumberIntent.OnBackClick)

            // Then
            assertEquals(ActivationInputPhoneNumberEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given phone number starting with invalid prefix when continue clicked then shows validation error`() = runTest {
        // Given
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("181288782331"))
        assertFalse(viewModel.state.value.isError)

        // When
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnContinueClick)

        // Then
        assertTrue(viewModel.state.value.isError)
        assertEquals("Nomor handphone tidak sesuai", viewModel.state.value.errorMessage)
        coVerify(exactly = 0) { requestActivationOtpUseCase(any()) }
    }

    @Test
    fun `given validation error when completely cleared then error is removed`() = runTest {
        // Given
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("181288782331"))
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnContinueClick)
        assertTrue(viewModel.state.value.isError)

        // When partially edited
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("18128878233"))
        assertTrue(viewModel.state.value.isError)

        // When completely cleared
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange(""))
        assertFalse(viewModel.state.value.isError)
        assertEquals(null, viewModel.state.value.errorMessage)
    }

    @Test
    fun `given phone number starting with 62 when continue clicked then requests otp successfully`() = runTest {
        // Given
        coEvery { requestActivationOtpUseCase("6281288782331") } returns otpData
        viewModel.onIntent(ActivationInputPhoneNumberIntent.OnPhoneNumberChange("6281288782331"))

        // Then
        assertFalse(viewModel.state.value.isError)
        assertEquals(null, viewModel.state.value.errorMessage)

        viewModel.effect.test {
            // When
            viewModel.onIntent(ActivationInputPhoneNumberIntent.OnContinueClick)

            // Then
            assertEquals(
                ActivationInputPhoneNumberEffect.NavigateToOtp("6281288782331", otpData),
                awaitItem()
            )
        }
        coVerify(exactly = 1) { requestActivationOtpUseCase("6281288782331") }
    }
}
