package com.bsb.newmobile.security.screen

import com.bsb.newmobile.navigation.destination.ActivationInputPhoneNumberDestination
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.BiometricActivationTncDestination
import com.bsb.newmobile.navigation.destination.ChooseBankDestination
import com.bsb.newmobile.navigation.destination.CreatePasswordDestination
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.InputRecipientDestination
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
import com.bsb.newmobile.navigation.destination.TransactionHistoryDestination
import com.bsb.newmobile.navigation.destination.TransferAckDestination
import com.bsb.newmobile.navigation.destination.TransferDestination
import com.bsb.newmobile.navigation.destination.TransferDetailDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountCategoryDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.transaction.navigation.VirtualAccountListDestination
import com.bsb.newmobile.transaction.navigation.VirtualAccountRecentTransactionsDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SecureScreenPolicyTest {

    // Every destination that can sit on the back stack, add new screens here
    private val allDestinations: List<AppNavKey> = listOf(
        SplashDestination,
        OnboardingDestination,
        LoginDestination,
        WelcomeDestination(),
        ActivationInputPhoneNumberDestination,
        OtpDestination(otpRef = "ref", maskedPhone = "08**3", expiresIn = 60, resendIn = 30, phoneNumber = "08123"),
        CreatePasswordDestination("user"),
        HomeDashboardDestination,
        MpinDestination(),
        LoginPinDestination,
        LoginPinVerificationDestination,
        BiometricActivationTncDestination,
        TransactionHistoryDestination,
        TransferDestination(),
        OtherMenusDestination,
        InputRecipientDestination(),
        ChooseBankDestination,
        TransferDetailDestination(),
        TransferAckDestination(),
        VirtualAccountAckDestination("TRX-VA-1"),
        TermAndConditionsDestination,
        PromoDestination,
        PromoDetailDestination("promo"),
        VirtualAccountCategoryDestination,
        VirtualAccountListDestination(),
        VirtualAccountRecentTransactionsDestination,
    )

    @Test
    fun `given blacklist then only listed screens are secure`() {
        val policy = SecureScreenPolicy.Blacklist(setOf(LoginDestination::class))

        assertTrue(policy.isSecure(LoginDestination))
        assertFalse(policy.isSecure(SplashDestination))
    }

    @Test
    fun `given whitelist then every screen except listed ones is secure`() {
        val policy = SecureScreenPolicy.Whitelist(setOf(SplashDestination::class))

        assertFalse(policy.isSecure(SplashDestination))
        assertTrue(policy.isSecure(LoginDestination))
    }

    @Test
    fun `given data class destination then any argument matches by class`() {
        val policy = SecureScreenPolicy.Blacklist(setOf(MpinDestination::class))

        assertTrue(policy.isSecure(MpinDestination(purpose = MpinPurpose.UNSPECIFIED, quoteId = "q")))
        assertTrue(policy.isSecure(MpinDestination(alias = "alias")))
    }

    @Test
    fun `given empty lists then blacklist secures nothing and whitelist secures everything`() {
        val blacklist = SecureScreenPolicy.Blacklist(emptySet())
        val whitelist = SecureScreenPolicy.Whitelist(emptySet())

        allDestinations.forEach {
            assertFalse(blacklist.isSecure(it))
            assertTrue(whitelist.isSecure(it))
        }
    }

    @Test
    fun `given current destinations then both configured modes classify them the same`() {
        allDestinations.forEach {
            assertEquals(
                "$it is classified differently by the blacklist and the whitelist",
                SecureScreenConfig.blacklist.isSecure(it),
                SecureScreenConfig.whitelist.isSecure(it),
            )
        }
    }

    @Test
    fun `given credential and money screens then both modes secure them`() {
        listOf(
            LoginDestination,
            MpinDestination(),
            LoginPinDestination,
            OtpDestination(otpRef = "ref", maskedPhone = "08**3", expiresIn = 60, resendIn = 30, phoneNumber = "08123"),
            HomeDashboardDestination,
            TransferDetailDestination(),
        ).forEach {
            assertTrue(SecureScreenConfig.blacklist.isSecure(it))
            assertTrue(SecureScreenConfig.whitelist.isSecure(it))
        }
    }

    @Test
    fun `given mode name then matching policy is picked`() {
        assertSame(SecureScreenConfig.blacklist, SecureScreenConfig.policyFor("blacklist"))
        assertSame(SecureScreenConfig.whitelist, SecureScreenConfig.policyFor("WHITELIST"))
    }

    @Test
    fun `given unknown mode then the stricter whitelist is picked`() {
        assertSame(SecureScreenConfig.whitelist, SecureScreenConfig.policyFor("typo"))
    }
}
