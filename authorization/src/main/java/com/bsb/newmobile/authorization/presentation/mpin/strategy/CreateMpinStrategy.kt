package com.bsb.newmobile.authorization.presentation.mpin.strategy

import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.authorization.domain.usecase.CreateMpinUseCase
import com.bsb.newmobile.authorization.storage.ActivationStorage
import com.bsb.newmobile.authorization.util.WEAK_PIN_ERROR_MESSAGE
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.coreui.R as coreUiR
import com.bsb.newmobile.corenetwork.model.AuthErrorCode
import com.bsb.newmobile.corenetwork.model.authErrorCode
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinBackResult
import com.bsb.newmobile.shared.domain.strategy.MpinFailureResult
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinParam
import com.bsb.newmobile.shared.domain.strategy.MpinStep
import com.bsb.newmobile.shared.domain.strategy.MpinStrategy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CreateMpinStrategy @Inject constructor(
    private val createMpinUseCase: CreateMpinUseCase,
    private val activationStorage: ActivationStorage
) : MpinStrategy {

    override val purposes: Set<MpinPurpose> = setOf(MpinPurpose.CREATE_MPIN)
    override val isTwoStep: Boolean = true
    override val showTopBackgroundHeader: Boolean = false

    override fun getTopBarTitle(step: MpinStep): Int = when (step) {
        MpinStep.CREATE -> R.string.title_topbar_create_mpin
        MpinStep.CONFIRM -> R.string.title_topbar_confirm_mpin
        else -> R.string.title_topbar_create_mpin
    }

    override fun getTitleText(step: MpinStep): Int? = when (step) {
        MpinStep.CREATE -> R.string.title_create_mpin
        MpinStep.CONFIRM -> R.string.title_confirm_mpin
        else -> null
    }

    override fun getBannerTitle(step: MpinStep): Int? = when (step) {
        MpinStep.CREATE -> null
        MpinStep.CONFIRM -> coreUiR.string.title_tip_privacy
        else -> null
    }

    override fun getBannerMessage(step: MpinStep): Int? = when (step) {
        MpinStep.CREATE -> R.string.message_tip_create_mpin
        MpinStep.CONFIRM -> coreUiR.string.message_tip_privacy
        else -> null
    }

    override fun onNextAction(mpin: String, param: MpinParam): Flow<Any> = flow {
        val result = createMpinUseCase(mpin)
        activationStorage.setActivated(true)
        emit(result)
    }

    override suspend fun onSuccess(
        result: Any,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit
    ) {
        emitEffect(MpinNavEffect.OnCreateMpinSuccess)
    }

    override suspend fun onFailed(
        throwable: Throwable,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit
    ): MpinFailureResult {
        val isWeakPinError = (throwable as? ApiException)?.authErrorCode == AuthErrorCode.WEAK_PIN_PATTERN ||
                (throwable as? ApiException)?.code == "E_PIN_3" ||
                throwable.message?.contains("lemah", ignoreCase = true) == true

        emitEffect(MpinNavEffect.ShowSnackbar(throwable.message.orEmpty()))

        return MpinFailureResult.CustomError(
            isError = isWeakPinError,
            errorMessage = if (isWeakPinError) WEAK_PIN_ERROR_MESSAGE else null,
            returnToCreateStep = true
        )
    }

    override fun onBackPressed(
        step: MpinStep,
        emitEffect: (MpinNavEffect) -> Unit
    ): MpinBackResult = when (step) {
        MpinStep.CONFIRM -> MpinBackResult.ReturnToCreateStep
        else -> MpinBackResult.ShowCancelActivationSheet
    }
}
