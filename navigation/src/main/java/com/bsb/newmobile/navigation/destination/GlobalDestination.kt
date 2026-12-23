package com.bsb.newmobile.navigation.destination

import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import kotlinx.serialization.Serializable

@Serializable
data object SplashDestination : LaunchableDestination

@Serializable
data object OnboardingDestination : LaunchableDestination

@Serializable
data object LoginDestination : LaunchableDestination {
    const val ACTIVATION_SUCCESS_RESULT_KEY = "ActivationSuccessResultKey"
}

// Only the session entry opens the biometric prompt on arrival
@Serializable
data class WelcomeDestination(
    val autoTriggerBiometric: Boolean = false
) : LaunchableDestination

@Serializable
data object ActivationInputPhoneNumberDestination : LaunchableDestination

// phoneNumber is used by activation, quoteId by transfer, inquiryId and alias by virtual account
@Serializable
data class OtpDestination(
    val purpose: OtpPurpose = OtpPurpose.UNSPECIFIED,
    val otpRef: String,
    val maskedPhone: String,
    val expiresIn: Int,
    val resendIn: Int,
    val phoneNumber: String = "",
    val quoteId: String = "",
    val alias: String? = null
) : LaunchableDestination

// TODO: userId source is not provided by the activation API yet, replace the placeholder once available
@Serializable
data class CreatePasswordDestination(
    val userId: String
) : LaunchableDestination

@Serializable
data object HomeDashboardDestination : LaunchableDestination

// Selects the Messages tab of the home dashboard, it is never added to the back stack
@Serializable
data object HomeMessagesTabDestination : LaunchableDestination

@Serializable
data class MpinDestination(
    val purpose: MpinPurpose = MpinPurpose.UNSPECIFIED,
    val quoteId: String = "",
    val alias: String? = null,
    val inquiryId: String = ""
) : LaunchableDestination

@Serializable
data object LoginPinDestination : LaunchableDestination {
    const val RESULT_KEY = "LoginPinResultKey"
}

@Serializable
data object LoginPinVerificationDestination : LaunchableDestination

@Serializable
data object BiometricActivationTncDestination : LaunchableDestination {
    const val RESULT_KEY = "BiometricActivationTncResultKey"
}

@Serializable
data object TransactionHistoryDestination : LaunchableDestination

// The nominal, notes, and selected source account kept while the recipient of a transfer is being changed
@Serializable
data class TransferDraft(
    val amount: String = "",
    val note: String = "",
    val sourceAccountNumber: String? = null
)

@Serializable
data class TransferDestination(
    val draft: TransferDraft? = null
) : LaunchableDestination

@Serializable
data object OtherMenusDestination : LaunchableDestination

@Serializable
data class InputRecipientDestination(
    val draft: TransferDraft? = null,
    val bankCode: String? = null,
    val bankName: String? = null,
    val bankLogoUrl: String = "",
    val bankEnabled: Boolean = true,
    val bankIsSameBank: Boolean? = null,
) : LaunchableDestination

@Serializable
data object ChooseBankDestination : LaunchableDestination {
    const val RESULT_KEY = "ChooseBankResultKey"
}

@Serializable
data class TransferDetailDestination(
    val alias: String? = null,
    val draft: TransferDraft? = null,
    /** false = same bank (default), true = interbank */
    val isInterbank: Boolean = false,
) : LaunchableDestination

@Serializable
data class TransferAckDestination(
    val reference: String = "BSB20250820004202",
    val isFromMpin: Boolean = false
) : LaunchableDestination {
    companion object {
        const val RESULT_KEY = "TransferAckResultKey"
    }
}

@Serializable
data class VirtualAccountAckDestination(
    val transactionId: String,
    val isFromMpin: Boolean = false,
    /** What "Bayar Lagi" prefills. The button is hidden when null. */
    val payAgain: VirtualAccountPayAgain? = null,
) : LaunchableDestination {
    companion object {
        const val RESULT_KEY = "VirtualAccountAckResultKey"
    }
}

@Serializable
data class VirtualAccountPayAgain(
    val serviceCode: String,
    val serviceName: String,
    val logoUrl: String = "",
    val prefixCode: String,
    val subscriberNumber: String,
)

@Serializable
data object VirtualAccountCategoryDestination : LaunchableDestination

@Serializable
data object TermAndConditionsDestination : LaunchableDestination

@Serializable
data object NotificationDestination : LaunchableDestination

@Serializable
data object PromoDestination : LaunchableDestination

@Serializable
data class PromoDetailDestination(val promoId: String) : LaunchableDestination

@Serializable
data object ScheduledTransferIntroDestination : LaunchableDestination



