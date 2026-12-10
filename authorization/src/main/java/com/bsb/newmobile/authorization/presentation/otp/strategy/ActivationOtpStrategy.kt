package com.bsb.newmobile.authorization.presentation.otp.strategy

import com.bsb.newmobile.authorization.domain.usecase.ResendOtpUseCase
import com.bsb.newmobile.authorization.domain.usecase.VerifyActivationOtpUseCase
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.coreui.R as coreUiR
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import com.bsb.newmobile.shared.domain.strategy.OtpNavEffect
import com.bsb.newmobile.shared.domain.strategy.OtpParam
import com.bsb.newmobile.shared.domain.strategy.OtpScreenConfig
import com.bsb.newmobile.shared.domain.strategy.OtpScreenLayout
import com.bsb.newmobile.shared.domain.strategy.OtpSession
import com.bsb.newmobile.shared.domain.strategy.OtpStrategy
import javax.inject.Inject

class ActivationOtpStrategy @Inject constructor(
    private val verifyActivationOtpUseCase: VerifyActivationOtpUseCase,
    private val resendOtpUseCase: ResendOtpUseCase
) : OtpStrategy {

    override val purposes: Set<OtpPurpose> = setOf(OtpPurpose.ACTIVATION)

    override val config: OtpScreenConfig = OtpScreenConfig(
        topBarTitleRes = coreUiR.string.title_login_otp,
        instructionRes = coreUiR.string.otp_description,
        highlightPhone = true,
        invalidMessageRes = coreUiR.string.otp_invalid,
        expiredMessageRes = coreUiR.string.otp_expired,
        sendFailedMessageRes = coreUiR.string.otp_send_failed,
        preferApiErrorMessage = true,
        layout = OtpScreenLayout.LEGACY,
    )

    override suspend fun onVerify(otp: String, param: OtpParam): Any =
        verifyActivationOtpUseCase(param.otpRef, otp)

    override suspend fun onResend(param: OtpParam): OtpSession {
        val otpData = resendOtpUseCase(param.otpRef)
        return OtpSession(
            otpRef = otpData.otpRef,
            maskedPhone = otpData.maskedPhone,
            expiresIn = otpData.expiresIn,
            resendIn = otpData.resendIn
        )
    }

    override fun onSuccess(result: Any, param: OtpParam): OtpNavEffect =
        OtpNavEffect.NavigateToCreatePassword((result as? VerifyOtpData)?.userId.orEmpty())
}
