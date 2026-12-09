package com.bsb.newmobile.authorization.presentation.otp

import app.cash.turbine.test
import com.bsb.newmobile.authorization.MainCoroutineRule
import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.authorization.domain.usecase.ResendOtpUseCase
import com.bsb.newmobile.authorization.domain.usecase.VerifyActivationOtpUseCase
import com.bsb.newmobile.core.exceptions.ApiException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ActivationOtpViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val verifyActivationOtpUseCase: VerifyActivationOtpUseCase = mockk()
    private val resendOtpUseCase: ResendOtpUseCase = mockk()
    private lateinit var viewModel: ActivationOtpViewModel

    private val initIntent = ActivationOtpIntent.Init(
        phoneNumber = "081288782331",
        otpRef = "otp_ref_1",
        maskedPhone = "0812 **** 2331",
        expiresIn = 180,
        resendIn = 60
    )

    @Before
    fun setUp() {
        viewModel = ActivationOtpViewModel(verifyActivationOtpUseCase, resendOtpUseCase)
    }

    @Test
    fun `when Init intent sent then state holds otp reference and timers`() = runTest {
        // When
        viewModel.onIntent(initIntent)

        // Then
        val state = viewModel.state.value
        assertEquals("otp_ref_1", state.otpRef)
        assertEquals("0812 **** 2331", state.maskedPhone)
        assertEquals(180, state.expirySecondsRemaining)
        assertEquals(60, state.resendSecondsRemaining)
        assertFalse(state.isResendEnabled)
    }

    @Test
    fun `given initialized when resend countdown ends before expiry then enables resend`() =
        runTest {
            // Given
            viewModel.onIntent(initIntent)

            // When
            advanceTimeBy(60_000)
            runCurrent()

            // Then
            assertEquals(120, viewModel.state.value.expirySecondsRemaining)
            assertEquals(0, viewModel.state.value.resendSecondsRemaining)
            assertTrue(viewModel.state.value.isResendEnabled)
        }

    @Test
    fun `given initialized when timer ends then enables resend`() = runTest {
        // Given
        viewModel.onIntent(initIntent)

        // When
        advanceTimeBy(180_000)
        runCurrent()

        // Then
        assertEquals(0, viewModel.state.value.expirySecondsRemaining)
        assertTrue(viewModel.state.value.isResendEnabled)
    }

    @Test
    fun `given initialized when expiry reached then feedback is EXPIRED`() = runTest {
        // Given
        viewModel.onIntent(initIntent)

        // When
        advanceTimeBy(180_000)
        runCurrent()

        // Then
        assertEquals(0, viewModel.state.value.expirySecondsRemaining)
        assertEquals(OtpFeedbackState.EXPIRED, viewModel.state.value.feedback)
    }

    @Test
    fun `when full otp entered then verifies otp and navigates to create password`() = runTest {
        // Given
        coEvery { verifyActivationOtpUseCase("otp_ref_1", "123456") } returns
                VerifyOtpData(activationToken = "act_token", expiresIn = 600, userId = "robet01")
        viewModel.onIntent(initIntent)

        viewModel.effect.test {
            // When
            viewModel.onIntent(ActivationOtpIntent.OnOtpChange("123456"))

            // Then
            assertEquals(
                ActivationOtpEffect.NavigateToCreatePassword(userId = "robet01"),
                awaitItem()
            )
        }
        assertEquals(OtpFeedbackState.VERIFIED, viewModel.state.value.feedback)
        assertFalse(viewModel.state.value.isInputEnabled)
        coVerify(exactly = 1) { verifyActivationOtpUseCase("otp_ref_1", "123456") }
    }

    @Test
    fun `given partial otp when otp changed then does not verify`() = runTest {
        // Given
        viewModel.onIntent(initIntent)

        // When
        viewModel.onIntent(ActivationOtpIntent.OnOtpChange("123"))

        // Then
        assertEquals("123", viewModel.state.value.otp)
        coVerify(exactly = 0) { verifyActivationOtpUseCase(any(), any()) }
    }

    @Test
    fun `given invalid otp error when full otp entered then feedback is INVALID`() = runTest {
        // Given
        coEvery { verifyActivationOtpUseCase("otp_ref_1", "000000") } throws ApiException(
            httpStatusCode = 400,
            code = "E_OTP_1",
            message = "Kode OTP tidak sesuai"
        )
        viewModel.onIntent(initIntent)

        // When
        viewModel.onIntent(ActivationOtpIntent.OnOtpChange("000000"))

        // Then
        assertEquals(OtpFeedbackState.INVALID, viewModel.state.value.feedback)
        assertTrue(viewModel.state.value.isInputEnabled)

        // When - user edits otp
        viewModel.onIntent(ActivationOtpIntent.OnOtpChange("00000"))

        // Then - feedback is cleared
        assertEquals(null, viewModel.state.value.feedback)
    }

    @Test
    fun `given expired otp error when full otp entered then feedback is EXPIRED`() = runTest {
        // Given
        coEvery { verifyActivationOtpUseCase("otp_ref_1", "123456") } throws ApiException(
            httpStatusCode = 400,
            code = "E_OTP_2",
            message = "Kode OTP telah kedaluwarsa"
        )
        viewModel.onIntent(initIntent)

        // When
        viewModel.onIntent(ActivationOtpIntent.OnOtpChange("123456"))

        // Then
        assertEquals(OtpFeedbackState.EXPIRED, viewModel.state.value.feedback)
    }

    @Test
    fun `given unknown error when full otp entered then feedback is ERROR with message`() = runTest {
        // Given
        coEvery { verifyActivationOtpUseCase("otp_ref_1", "123456") } throws RuntimeException("Network error")
        viewModel.onIntent(initIntent)

        // When
        viewModel.onIntent(ActivationOtpIntent.OnOtpChange("123456"))

        // Then
        assertEquals(OtpFeedbackState.ERROR, viewModel.state.value.feedback)
        assertEquals("Network error", viewModel.state.value.errorMessage)
    }

    @Test
    fun `given resend available when resend clicked then refreshes otp reference and timers`() = runTest {
        // Given
        val newOtpData = OtpData(
            otpRef = "otp_ref_2",
            maskedPhone = "0812 **** 2331",
            expiresIn = 180,
            resendIn = 60
        )
        coEvery { resendOtpUseCase("otp_ref_1") } returns newOtpData
        viewModel.onIntent(initIntent)
        advanceTimeBy(180_000)
        runCurrent()

        viewModel.effect.test {
            // When
            viewModel.onIntent(ActivationOtpIntent.OnResendClick)

            // Then
            assertEquals(ActivationOtpEffect.RequestOtpFocus, awaitItem())
        }
        val state = viewModel.state.value
        assertEquals("otp_ref_2", state.otpRef)
        assertEquals(180, state.expirySecondsRemaining)
        assertEquals(60, state.resendSecondsRemaining)
        assertEquals(OtpFeedbackState.SENT, state.feedback)
        coVerify(exactly = 1) { resendOtpUseCase("otp_ref_1") }
    }

    @Test
    fun `given resend countdown running when resend clicked then does not resend`() = runTest {
        // Given
        viewModel.onIntent(initIntent)

        // When
        viewModel.onIntent(ActivationOtpIntent.OnResendClick)

        // Then
        coVerify(exactly = 0) { resendOtpUseCase(any()) }
    }

    @Test
    fun `given resend fails when resend clicked then feedback is SEND_FAILED`() = runTest {
        // Given
        coEvery { resendOtpUseCase("otp_ref_1") } throws ApiException(
            httpStatusCode = 429,
            code = "E_OTP_4",
            message = "Permintaan OTP dibatasi"
        )
        viewModel.onIntent(initIntent)
        advanceTimeBy(180_000)
        runCurrent()

        // When
        viewModel.onIntent(ActivationOtpIntent.OnResendClick)

        // Then
        assertEquals(OtpFeedbackState.SEND_FAILED, viewModel.state.value.feedback)
        assertEquals("otp_ref_1", viewModel.state.value.otpRef)
    }

    @Test
    fun `when back clicked then emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            // When
            viewModel.onIntent(ActivationOtpIntent.OnBackClick)

            // Then
            assertEquals(ActivationOtpEffect.NavigateBack, awaitItem())
        }
    }
}
