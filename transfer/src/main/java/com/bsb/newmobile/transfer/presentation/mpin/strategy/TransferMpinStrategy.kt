package com.bsb.newmobile.transfer.presentation.mpin.strategy

import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinBackResult
import com.bsb.newmobile.shared.domain.strategy.MpinFailureResult
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinParam
import com.bsb.newmobile.shared.domain.strategy.MpinStep
import com.bsb.newmobile.shared.domain.strategy.MpinStrategy
import com.bsb.newmobile.coreui.R as coreUiR
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.usecase.ExecuteTransferUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TransferMpinStrategy @Inject constructor(
    private val executeTransferUseCase: ExecuteTransferUseCase
) : MpinStrategy {

    override val purposes: Set<MpinPurpose> = setOf(MpinPurpose.TRANSFER)
    override val isTwoStep: Boolean = false
    override val showTopBackgroundHeader: Boolean = true

    override fun getTopBarTitle(step: MpinStep): Int = coreUiR.string.title_enter_mpin

    override fun getBannerTitle(step: MpinStep): Int = coreUiR.string.title_tip_privacy

    override fun getBannerMessage(step: MpinStep): Int = coreUiR.string.message_tip_privacy

    override fun onNextAction(mpin: String, param: MpinParam): Flow<Any> = flow {
        val receipt = executeTransferUseCase(
            quoteId = param.quoteId,
            mpin = mpin,
            alias = param.alias
        )
        emit(receipt)
    }

    override suspend fun onSuccess(
        result: Any,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit
    ) {
        if (result is TransferReceipt) {
            emitEffect(MpinNavEffect.NavigateToAck(result.reference))
        }
    }

    override suspend fun onFailed(
        throwable: Throwable,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit
    ): MpinFailureResult {
        val errorMsg = throwable.message ?: "Gagal memproses transaksi transfer"
        return MpinFailureResult.CustomError(
            isError = true,
            errorMessage = errorMsg,
            autoClearErrorMs = 1500L
        )
    }

    override fun onBackPressed(
        step: MpinStep,
        emitEffect: (MpinNavEffect) -> Unit
    ): MpinBackResult {
        emitEffect(MpinNavEffect.NavigateBack)
        return MpinBackResult.NavigateBack
    }
}
