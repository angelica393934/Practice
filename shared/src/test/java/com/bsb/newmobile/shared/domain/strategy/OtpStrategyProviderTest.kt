package com.bsb.newmobile.shared.domain.strategy

import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import org.junit.Assert.assertEquals
import org.junit.Test

class OtpStrategyProviderTest {

    private fun createDummyStrategy(purpose: OtpPurpose): OtpStrategy = object : OtpStrategy {
        override val purposes: Set<OtpPurpose> = setOf(purpose)
        override val config: OtpScreenConfig = OtpScreenConfig(0, 0, false, 0, 0, 0, false)
        override suspend fun onVerify(otp: String, param: OtpParam): Any = Unit
        override suspend fun onResend(param: OtpParam): OtpSession = OtpSession("", "", 0, 0)
        override fun onSuccess(result: Any, param: OtpParam): OtpNavEffect =
            OtpNavEffect.NavigateToMpin(MpinPurpose.UNSPECIFIED, "", null)
    }

    @Test
    fun `given registered strategies when getStrategy called then returns matching strategy`() {
        val activationStrategy = createDummyStrategy(OtpPurpose.ACTIVATION)
        val transferStrategy = createDummyStrategy(OtpPurpose.TRANSFER)
        val provider = OtpStrategyProvider(setOf(activationStrategy, transferStrategy))

        assertEquals(activationStrategy, provider.getStrategy(OtpPurpose.ACTIVATION))
        assertEquals(transferStrategy, provider.getStrategy(OtpPurpose.TRANSFER))
    }

    @Test(expected = IllegalStateException::class)
    fun `given duplicate strategy bindings for same purpose when initialized then throws IllegalStateException`() {
        val strategy1 = createDummyStrategy(OtpPurpose.ACTIVATION)
        val strategy2 = createDummyStrategy(OtpPurpose.ACTIVATION)

        OtpStrategyProvider(setOf(strategy1, strategy2))
    }

    @Test(expected = IllegalStateException::class)
    fun `given unregistered purpose when getStrategy called then throws IllegalStateException`() {
        val strategy = createDummyStrategy(OtpPurpose.ACTIVATION)
        val provider = OtpStrategyProvider(setOf(strategy))

        provider.getStrategy(OtpPurpose.TRANSFER)
    }
}
