package com.bsb.newmobile.security.screen

import com.bsb.newmobile.BuildConfig
import com.bsb.newmobile.navigation.destination.BiometricActivationTncDestination
import com.bsb.newmobile.navigation.destination.ChooseBankDestination
import com.bsb.newmobile.navigation.destination.CreatePasswordDestination
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.LoginPinDestination
import com.bsb.newmobile.navigation.destination.LoginPinVerificationDestination
import com.bsb.newmobile.navigation.destination.MpinDestination
import com.bsb.newmobile.navigation.destination.OnboardingDestination
import com.bsb.newmobile.navigation.destination.OtherMenusDestination
import com.bsb.newmobile.navigation.destination.OtpDestination
import com.bsb.newmobile.navigation.destination.PromoDestination
import com.bsb.newmobile.navigation.destination.PromoDetailDestination
import com.bsb.newmobile.navigation.destination.SplashDestination
import com.bsb.newmobile.navigation.destination.TermAndConditionsDestination
import com.bsb.newmobile.navigation.destination.TransferAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountCategoryDestination
import com.bsb.newmobile.transaction.navigation.VirtualAccountInputDestination
import com.bsb.newmobile.transaction.navigation.VirtualAccountListDestination
import com.bsb.newmobile.transaction.navigation.VirtualAccountRecentTransactionsDestination

/**
 * The secure-screen requirement is not decided yet, so both strategies are kept here.
 * Pick one per build with the `secureScreen.mode` Gradle property (`blacklist` or `whitelist`),
 * e.g. `./gradlew assembleDevDebug -PsecureScreen.mode=blacklist`.
 */
object SecureScreenConfig {

    const val MODE_BLACKLIST = "blacklist"
    const val MODE_WHITELIST = "whitelist"

    // TODO ADJUST THIS
    /** Blacklist mode: only these screens are secured (credentials, balances, transactions). */
    val blacklist = SecureScreenPolicy.Blacklist(
        securedScreens = setOf(
            LoginDestination::class,
            CreatePasswordDestination::class,
            MpinDestination::class,
            LoginPinDestination::class,
            LoginPinVerificationDestination::class,
            OtpDestination::class,
        ),
    )

    // TODO ADJUST THIS
    /** Whitelist mode: every screen is secured except these public or shareable ones. */
    val whitelist = SecureScreenPolicy.Whitelist(
        capturableScreens = setOf(
            SplashDestination::class,
            OnboardingDestination::class,
            TermAndConditionsDestination::class,
            BiometricActivationTncDestination::class,
            PromoDestination::class,
            PromoDetailDestination::class,
            OtherMenusDestination::class,
            ChooseBankDestination::class,
            TransferAckDestination::class,
            VirtualAccountAckDestination::class,
            VirtualAccountCategoryDestination::class,
            VirtualAccountListDestination::class,
            VirtualAccountRecentTransactionsDestination::class,
            VirtualAccountInputDestination::class ,
        ),
    )

    fun policyFor(mode: String): SecureScreenPolicy = when (mode.lowercase()) {
        MODE_BLACKLIST -> blacklist
        // Unknown values fall back to the stricter mode
        else -> whitelist
    }

    val policy: SecureScreenPolicy by lazy { policyFor(BuildConfig.SECURE_SCREEN_MODE) }
}
