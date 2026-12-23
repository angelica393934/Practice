package com.bsb.newmobile.transaction.presentation.virtualaccount.mpin

import com.bsb.newmobile.coreui.R as coreUiR
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinBackResult
import com.bsb.newmobile.shared.domain.strategy.MpinFailureResult
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinParam
import com.bsb.newmobile.shared.domain.strategy.MpinStep
import com.bsb.newmobile.shared.domain.strategy.MpinStrategy
import com.bsb.newmobile.transaction.domain.model.VirtualAccountConfirmReceipt
import com.bsb.newmobile.transaction.domain.usecase.ConfirmVirtualAccountUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class VirtualAccountMpinStrategy @Inject constructor(
    private val confirmVirtualAccountUseCase: ConfirmVirtualAccountUseCase,
) : MpinStrategy {

    override val purposes: Set<MpinPurpose> = setOf(MpinPurpose.VIRTUAL_ACCOUNT)
    override val isTwoStep: Boolean = false
    override val showTopBackgroundHeader: Boolean = true

    override fun getTopBarTitle(step: MpinStep): Int = coreUiR.string.title_enter_mpin

    override fun getBannerTitle(step: MpinStep): Int = coreUiR.string.title_tip_privacy

    override fun getBannerMessage(step: MpinStep): Int = coreUiR.string.message_tip_privacy

    override fun onNextAction(mpin: String, param: MpinParam): Flow<Any> = flow {
        emit(
            confirmVirtualAccountUseCase(
                inquiryId = param.inquiryId,
                quoteId = param.quoteId,
                mpin = mpin,
                saveRecipientAlias = param.alias,
            )
        )
    }

    override suspend fun onSuccess(
        result: Any,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit,
    ) {
        val receipt = result as? VirtualAccountConfirmReceipt ?: return
        emitEffect(MpinNavEffect.NavigateToVirtualAccountAck(receipt.detail.transactionId))
    }

    override suspend fun onFailed(
        throwable: Throwable,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit,
    ): MpinFailureResult = MpinFailureResult.CustomError(
        isError = true,
        errorMessage = throwable.message ?: DEFAULT_ERROR_MESSAGE,
        autoClearErrorMs = AUTO_CLEAR_ERROR_MS,
    )

    override fun onBackPressed(
        step: MpinStep,
        emitEffect: (MpinNavEffect) -> Unit,
    ): MpinBackResult {
        emitEffect(MpinNavEffect.NavigateBack)
        return MpinBackResult.NavigateBack
    }

    private companion object {
        const val AUTO_CLEAR_ERROR_MS = 1500L
        const val DEFAULT_ERROR_MESSAGE = "Gagal memproses pembayaran Virtual Account"
    }
}
