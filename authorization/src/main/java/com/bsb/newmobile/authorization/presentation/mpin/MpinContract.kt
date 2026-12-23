package com.bsb.newmobile.authorization.presentation.mpin

import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinStep

typealias MpinEffect = MpinNavEffect

sealed interface MpinIntent {
    data class Init(
        val purpose: MpinPurpose,
        val quoteId: String = "",
        val alias: String? = null,
        val inquiryId: String = ""
    ) : MpinIntent
    data class OnNumberClick(val number: String) : MpinIntent
    data object OnDeleteClick : MpinIntent
    data object OnBackClick : MpinIntent
    data object OnDismissBanner : MpinIntent
    data object ClearError : MpinIntent
    data object OnCancelActivationConfirm : MpinIntent
    data object OnCancelActivationDismiss : MpinIntent
    data class SubmitMpin(val pin: String) : MpinIntent
}

sealed interface MpinEvent {
    data class SetQuoteId(val quoteId: String) : MpinEvent
    data class SetAlias(val alias: String?) : MpinEvent
    data class SetStrategyConfig(
        val topBarTitleRes: Int,
        val titleTextRes: Int?,
        val bannerTitleRes: Int?,
        val bannerMessageRes: Int?,
        val isTwoStep: Boolean,
        val showTopBackgroundHeader: Boolean
    ) : MpinEvent
    data class SetPurposeConfig(
        val purpose: MpinPurpose,
        val quoteId: String,
        val alias: String?,
        val inquiryId: String,
        val step: MpinStep
    ) : MpinEvent
    data class UpdateStepTitles(
        val topBarTitleRes: Int,
        val titleTextRes: Int?,
        val bannerTitleRes: Int?,
        val bannerMessageRes: Int?
    ) : MpinEvent
    data class UpdatePin(val pin: String) : MpinEvent
    data class AdvanceToConfirm(val createdPin: String) : MpinEvent
    data object ReturnToCreate : MpinEvent
    data class SetBannerVisible(val step: MpinStep, val isVisible: Boolean) : MpinEvent
    data class SetCancelActivationSheetVisible(val isVisible: Boolean) : MpinEvent
    data object PinMismatch : MpinEvent
    data class SetError(val isError: Boolean, val errorMessage: String? = null) : MpinEvent
    data object ClearError : MpinEvent
    data object Submitting : MpinEvent
    data class SetSuccess(val data: Any) : MpinEvent
    data class SubmitFailed(val throwable: Throwable, val customErrorMessage: String? = null) : MpinEvent
}

data class MpinState(
    val purpose: MpinPurpose = MpinPurpose.UNSPECIFIED,
    val quoteId: String = "",
    val alias: String? = null,
    val inquiryId: String = "",
    val step: MpinStep = MpinStep.SINGLE,
    val currentPin: String = "",
    val createdPin: String = "",
    val topBarTitleRes: Int = 0,
    val titleTextRes: Int? = null,
    val bannerTitleRes: Int? = null,
    val bannerMessageRes: Int? = null,
    val isTwoStep: Boolean = false,
    val showTopBackgroundHeader: Boolean = false,
    val isCreateBannerVisible: Boolean = true,
    val isConfirmBannerVisible: Boolean = true,
    val isSingleBannerVisible: Boolean = true,
    val isCancelActivationSheetVisible: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val mpinState: ScreenState<Any> = ScreenState.default()
) {
    val isSuccess: Boolean get() = mpinState is ScreenState.Success
    val isSubmitting: Boolean get() = mpinState is ScreenState.Loading
    val isKeypadEnabled: Boolean get() = !isSuccess && !isSubmitting
    val pinLength: Int get() = currentPin.length
    val isBannerVisible: Boolean
        get() = when (step) {
            MpinStep.CREATE -> isCreateBannerVisible
            MpinStep.CONFIRM -> isConfirmBannerVisible
            MpinStep.SINGLE -> isSingleBannerVisible
        }
}
