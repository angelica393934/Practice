package com.bsb.newmobile.shared.domain.strategy

import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import kotlinx.coroutines.flow.Flow

enum class MpinStep {
    CREATE,
    CONFIRM,
    SINGLE
}

data class MpinParam(
    val quoteId: String = "",
    val alias: String? = null,
    val inquiryId: String = ""
)

sealed interface MpinNavEffect {
    data class ShowSnackbar(val message: String) : MpinNavEffect
    data class ShowToast(val message: String) : MpinNavEffect
    data object OnCreateMpinSuccess : MpinNavEffect
    data class NavigateToAck(val reference: String) : MpinNavEffect
    data class NavigateToVirtualAccountAck(val transactionId: String) : MpinNavEffect
    data object NavigateToInputPhoneNumber : MpinNavEffect
    data object NavigateBack : MpinNavEffect
}

sealed interface MpinFailureResult {
    data object Default : MpinFailureResult
    data class CustomError(
        val isError: Boolean,
        val errorMessage: String?,
        val returnToCreateStep: Boolean = false,
        val autoClearErrorMs: Long? = null
    ) : MpinFailureResult
}

sealed interface MpinBackResult {
    data object NavigateBack : MpinBackResult
    data object ReturnToCreateStep : MpinBackResult
    data object ShowCancelActivationSheet : MpinBackResult
}

interface MpinStrategy {
    val purposes: Set<MpinPurpose>
    val isTwoStep: Boolean get() = false
    val showTopBackgroundHeader: Boolean get() = false

    fun getTopBarTitle(step: MpinStep): Int
    fun getTitleText(step: MpinStep): Int? = null
    fun getBannerTitle(step: MpinStep): Int? = null
    fun getBannerMessage(step: MpinStep): Int? = null

    fun onNextAction(mpin: String, param: MpinParam): Flow<Any>

    suspend fun onSuccess(
        result: Any,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit
    )

    suspend fun onFailed(
        throwable: Throwable,
        param: MpinParam,
        emitEffect: suspend (MpinNavEffect) -> Unit
    ): MpinFailureResult = MpinFailureResult.Default

    fun onBackPressed(
        step: MpinStep,
        emitEffect: (MpinNavEffect) -> Unit
    ): MpinBackResult = MpinBackResult.NavigateBack
}
