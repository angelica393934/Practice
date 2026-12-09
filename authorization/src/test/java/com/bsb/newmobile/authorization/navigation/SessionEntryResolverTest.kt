package com.bsb.newmobile.authorization.navigation

import com.bsb.newmobile.authorization.storage.ActivationStorage
import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.LoginPinVerificationDestination
import com.bsb.newmobile.navigation.destination.OnboardingDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionEntryResolverTest {

    private val biometricStorage: BiometricStorage = mockk {
        every { isBiometricActive } returns flowOf(false)
    }
    private val loginPinStorage: LoginPinStorage = mockk {
        every { isLoginPinActive } returns flowOf(false)
    }
    private val activationStorage: ActivationStorage = mockk {
        every { isActivated } returns flowOf(false)
        every { isWelcomeReached } returns flowOf(false)
    }
    private val resolver =
        SessionEntryResolver(
            biometricStorage,
            loginPinStorage,
            activationStorage,
            mockk(relaxed = true)
        )

    @Test
    fun `given fresh install when resolved then returns Onboarding`() = runTest {
        assertEquals(OnboardingDestination, resolver.resolve())
    }

    @Test
    fun `given welcome reached but not activated when resolved then returns Welcome`() = runTest {
        every { activationStorage.isWelcomeReached } returns flowOf(true)

        assertEquals(WelcomeDestination(), resolver.resolve())
    }

    @Test
    fun `given account activated when resolved then returns Login`() = runTest {
        every { activationStorage.isActivated } returns flowOf(true)

        assertEquals(LoginDestination, resolver.resolve())
    }

    @Test
    fun `given login PIN is active when resolved then returns LoginPinVerification`() = runTest {
        every { loginPinStorage.isLoginPinActive } returns flowOf(true)
        every { activationStorage.isActivated } returns flowOf(true)

        assertEquals(LoginPinVerificationDestination, resolver.resolve())
    }

    @Test
    fun `given biometric is active when resolved then returns Welcome with auto trigger`() =
        runTest {
        every { biometricStorage.isBiometricActive } returns flowOf(true)
        every { loginPinStorage.isLoginPinActive } returns flowOf(true)
        every { activationStorage.isActivated } returns flowOf(true)

            assertEquals(WelcomeDestination(autoTriggerBiometric = true), resolver.resolve())
    }

    @Test
    fun `when isActivated called then returns stored activation status`() = runTest {
        assertEquals(false, resolver.isActivated())

        every { activationStorage.isActivated } returns flowOf(true)

        assertEquals(true, resolver.isActivated())
    }
}
