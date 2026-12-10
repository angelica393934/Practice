package com.bsb.newmobile.transfer.presentation.otp

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import com.bsb.newmobile.shared.domain.strategy.OtpFailureResult
import com.bsb.newmobile.shared.domain.strategy.OtpNavEffect
import com.bsb.newmobile.shared.domain.strategy.OtpParam
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.usecase.ResendTransferOtpUseCase
import com.bsb.newmobile.transfer.domain.usecase.VerifyTransferOtpUseCase
import com.bsb.newmobile.transfer.presentation.otp.strategy.TransferOtpStrategy
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TransferOtpStrategyTest {

    private val verifyTransferOtpUseCase: VerifyTransferOtpUseCase = mockk()
    private val resendTransferOtpUseCase: ResendTransferOtpUseCase = mockk()
    private val strategy = TransferOtpStrategy(verifyTransferOtpUseCase, resendTransferOtpUseCase)

    private val param = OtpParam(otpRef = "otp_ref_1", quoteId = "qt_01", alias = "Yahya")

    @Test
    fun `strategy handles transfer purpose with transfer copy`() {
        assertEquals(setOf(OtpPurpose.TRANSFER), strategy.purposes)
        assertEquals(R.string.title_transfer_otp, strategy.config.topBarTitleRes)
        assertEquals(R.string.message_transfer_otp_instruction, strategy.config.instructionRes)
        assertEquals(R.string.error_transfer_otp_invalid, strategy.config.invalidMessageRes)
        assertEquals(R.string.error_transfer_otp_expired, strategy.config.expiredMessageRes)
        assertFalse(strategy.config.highlightPhone)
    }

    @Test
    fun `when verify then delegates with quote id and otp reference`() = runTest {
        coEvery { verifyTransferOtpUseCase("qt_01", "otp_ref_1", "123456") } returns Unit

        strategy.onVerify("123456", param)

        coVerify(exactly = 1) { verifyTransferOtpUseCase("qt_01", "otp_ref_1", "123456") }
    }

    @Test
    fun `when resend then returns new session`() = runTest {
        val session = OtpSession("otp_ref_2", "**** 2331", 180, 170)
        coEvery { resendTransferOtpUseCase("qt_01", "otp_ref_1") } returns session

        assertEquals(session, strategy.onResend(param))
    }

    @Test
    fun `when success then navigates to transfer mpin with quote and alias`() {
        assertEquals(
            OtpNavEffect.NavigateToMpin(MpinPurpose.TRANSFER, "qt_01", "Yahya"),
            strategy.onSuccess(Unit, param)
        )
    }

    @Test
    fun `when invalid otp then uses default feedback`() {
        val error = ApiException(httpStatusCode = 400, code = "E_OTP_1", message = "Kode OTP tidak sesuai")

        assertEquals(OtpFailureResult.Default, strategy.onFailed(error, param))
    }

    @Test
    fun `when back pressed then pops one screen`() {
        assertEquals(OtpNavEffect.NavigateBack, strategy.onBackPressed(param))
    }
}
