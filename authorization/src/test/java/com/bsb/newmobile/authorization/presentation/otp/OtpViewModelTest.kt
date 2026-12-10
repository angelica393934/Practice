package com.bsb.newmobile.authorization.presentation.otp

import app.cash.turbine.test
import com.bsb.newmobile.authorization.MainCoroutineRule
import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.authorization.domain.usecase.ResendOtpUseCase
import com.bsb.newmobile.authorization.domain.usecase.VerifyActivationOtpUseCase
import com.bsb.newmobile.authorization.presentation.otp.strategy.ActivationOtpStrategy
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import com.bsb.newmobile.shared.domain.strategy.OtpFailureResult
import com.bsb.newmobile.shared.domain.strategy.OtpFeedbackState
import com.bsb.newmobile.shared.domain.strategy.OtpNavEffect
import com.bsb.newmobile.shared.domain.strategy.OtpParam
import com.bsb.newmobile.shared.domain.strategy.OtpScreenConfig
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.shared.domain.strategy.OtpSheet
import com.bsb.newmobile.shared.domain.strategy.OtpSheetAction
import com.bsb.newmobile.shared.domain.strategy.OtpStrategy
import com.bsb.newmobile.shared.domain.strategy.OtpStrategyProvider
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
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class OtpViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val verifyActivationOtpUseCase: VerifyActivationOtpUseCase = mockk()
    private val resendOtpUseCase: ResendOtpUseCase = mockk()
    private lateinit var viewModel: OtpViewModel

    private val initIntent = OtpIntent.Init(
        purpose = OtpPurpose.ACTIVATION,
        phoneNumber = "081288782331",
        otpRef = "otp_ref_1",
        maskedPhone = "0812 **** 2331",
        expiresIn = 180,
        resendIn = 60
    )

    @Before
    fun setUp() {
        viewModel = OtpViewModel(
            OtpStrategyProvider(setOf(ActivationOtpStrategy(verifyActivationOtpUseCase, resendOtpUseCase)))
        )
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
            advanceTimeBy(60.seconds)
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
        advanceTimeBy(180.seconds)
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
        advanceTimeBy(180.seconds)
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
            viewModel.onIntent(OtpIntent.OnOtpChange("123456"))

            // Then
            assertEquals(
                OtpNavEffect.NavigateToCreatePassword(userId = "robet01"),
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
        viewModel.onIntent(OtpIntent.OnOtpChange("123"))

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
        viewModel.onIntent(OtpIntent.OnOtpChange("000000"))

        // Then
        assertEquals(OtpFeedbackState.INVALID, viewModel.state.value.feedback)
        assertTrue(viewModel.state.value.isInputEnabled)

        // When - user edits otp
        viewModel.onIntent(OtpIntent.OnOtpChange("00000"))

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
        viewModel.onIntent(OtpIntent.OnOtpChange("123456"))

        // Then
        assertEquals(OtpFeedbackState.EXPIRED, viewModel.state.value.feedback)
    }

    @Test
    fun `given unknown error when full otp entered then feedback is ERROR with message`() = runTest {
        // Given
        coEvery { verifyActivationOtpUseCase("otp_ref_1", "123456") } throws RuntimeException("Network error")
        viewModel.onIntent(initIntent)

        // When
        viewModel.onIntent(OtpIntent.OnOtpChange("123456"))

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
        advanceTimeBy(180.seconds)
        runCurrent()

        viewModel.effect.test {
            // When
            viewModel.onIntent(OtpIntent.OnResendClick)

            // Then
            assertEquals(OtpNavEffect.RequestOtpFocus, awaitItem())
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
        viewModel.onIntent(OtpIntent.OnResendClick)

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
        advanceTimeBy(180.seconds)
        runCurrent()

        // When
        viewModel.onIntent(OtpIntent.OnResendClick)

        // Then
        assertEquals(OtpFeedbackState.SEND_FAILED, viewModel.state.value.feedback)
        assertEquals("otp_ref_1", viewModel.state.value.otpRef)
    }

    @Test
    fun `when back clicked then emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            // When
            viewModel.onIntent(OtpIntent.OnBackClick)

            // Then
            assertEquals(OtpNavEffect.NavigateBack, awaitItem())
        }
    }

    private val sheet = OtpSheet(
        titleRes = 1,
        messageRes = 2,
        messageArgs = listOf(3, 5),
        confirmLabelRes = 3,
        action = OtpSheetAction.DISMISS
    )

    private fun sheetViewModel(result: OtpFailureResult): OtpViewModel {
        val strategy = object : OtpStrategy {
            override val purposes = setOf(OtpPurpose.TRANSFER)
            override val config = OtpScreenConfig(1, 2, false, 3, 4, 5, false)
            override suspend fun onVerify(otp: String, param: OtpParam): Any = throw RuntimeException("wrong")
            override suspend fun onResend(param: OtpParam): OtpSession = OtpSession("", "", 0, 0)
            override fun onSuccess(result: Any, param: OtpParam): OtpNavEffect =
                OtpNavEffect.NavigateToMpin(MpinPurpose.TRANSFER, param.quoteId, param.alias)
            override fun onFailed(throwable: Throwable, param: OtpParam): OtpFailureResult = result
        }
        return OtpViewModel(OtpStrategyProvider(setOf(strategy))).apply {
            onIntent(initIntent.copy(purpose = OtpPurpose.TRANSFER, quoteId = "quote_1"))
        }
    }

    @Test
    fun `given strategy returns sheet with cooldown when verify fails then shows sheet and restarts resend countdown`() =
        runTest {
            // Given
            val viewModel = sheetViewModel(OtpFailureResult.ShowSheet(sheet, resendCooldownSeconds = 300))

            // When
            viewModel.onIntent(OtpIntent.OnOtpChange("123456"))

            // Then
            val state = viewModel.state.value
            assertEquals(sheet, state.sheet)
            assertEquals("", state.otp)
            assertEquals(300, state.resendSecondsRemaining)
            assertEquals(null, state.feedback)
            assertFalse(state.isResendEnabled)
        }

    @Test
    fun `given dismiss sheet shown when sheet confirmed then hides sheet and focuses otp`() = runTest {
        // Given
        val viewModel = sheetViewModel(OtpFailureResult.ShowSheet(sheet))
        viewModel.onIntent(OtpIntent.OnOtpChange("123456"))

        viewModel.effect.test {
            // When
            viewModel.onIntent(OtpIntent.OnSheetConfirm)

            // Then
            assertEquals(OtpNavEffect.RequestOtpFocus, awaitItem())
        }
        assertEquals(null, viewModel.state.value.sheet)
    }

    @Test
    fun `given home sheet shown when sheet confirmed then navigates home`() = runTest {
        // Given
        val viewModel = sheetViewModel(
            OtpFailureResult.ShowSheet(sheet.copy(action = OtpSheetAction.NAVIGATE_HOME))
        )
        viewModel.onIntent(OtpIntent.OnOtpChange("123456"))

        viewModel.effect.test {
            // When
            viewModel.onIntent(OtpIntent.OnSheetConfirm)

            // Then
            assertEquals(OtpNavEffect.NavigateToHome, awaitItem())
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `given UNSPECIFIED purpose when Init intent sent then throws IllegalArgumentException`() = runTest {
        val uninitializedIntent = initIntent.copy(purpose = OtpPurpose.UNSPECIFIED)
        viewModel.onIntent(uninitializedIntent)
    }

    @Test
    fun `given uninitialized state when back intent sent then emits NavigateBack without crashing`() = runTest {
        val freshViewModel = OtpViewModel(
            OtpStrategyProvider(setOf(ActivationOtpStrategy(verifyActivationOtpUseCase, resendOtpUseCase)))
        )
        freshViewModel.effect.test {
            freshViewModel.onIntent(OtpIntent.OnBackClick)
            assertEquals(OtpNavEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `given uninitialized state when otp change intent sent then ignores change without crashing`() = runTest {
        val freshViewModel = OtpViewModel(
            OtpStrategyProvider(setOf(ActivationOtpStrategy(verifyActivationOtpUseCase, resendOtpUseCase)))
        )
        freshViewModel.onIntent(OtpIntent.OnOtpChange("123456"))
        assertEquals("", freshViewModel.state.value.otp)
    }
}
