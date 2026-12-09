package com.bsb.newmobile.splash.presentation

import com.bsb.newmobile.MainCoroutineRule
import com.bsb.newmobile.authorization.navigation.SessionEntryResolver
import com.bsb.newmobile.core.config.ForceUpdateConfig
import com.bsb.newmobile.core.config.MaintenanceModeConfig
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.provider.ConfigProvider
import com.bsb.newmobile.core.error.ErrorCode
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEvent
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEventHandler
import com.bsb.newmobile.core.exceptions.ConnectionLostException
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.OnboardingDestination
import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.usecase.GenerateAnonymousTokenUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private val generateAnonymousTokenUseCase: GenerateAnonymousTokenUseCase = mockk()
    private val sessionEntryResolver: SessionEntryResolver = mockk {
        coEvery { resolve() } returns OnboardingDestination
    }
    private val decisionListener = slot<(ConnectionDecisionEvent) -> Unit>()
    private val connectionDecisionEventHandler: ConnectionDecisionEventHandler = mockk {
        coEvery { subscribe(capture(decisionListener)) } returns Unit
    }

    private val configUpdates = MutableSharedFlow<Set<String>>(extraBufferCapacity = 1)
    private val configProvider: ConfigProvider = mockk {
        every { updates } returns configUpdates
        coEvery { awaitInitialFetch(any()) } returns Unit
        every {
            getObject(
                ConfigKey.FORCE_UPDATE_ANDROID,
                ForceUpdateConfig::class.java
            )
        } returns null
        every {
            getObject(
                ConfigKey.MAINTENANCE_MODE_ANDROID,
                MaintenanceModeConfig::class.java
            )
        } returns null
    }

    private fun forceUpdateReturns(config: ForceUpdateConfig) {
        every {
            configProvider.getObject(
                ConfigKey.FORCE_UPDATE_ANDROID,
                ForceUpdateConfig::class.java
            )
        } returns config
    }

    private fun maintenanceReturns(config: MaintenanceModeConfig) {
        every {
            configProvider.getObject(
                ConfigKey.MAINTENANCE_MODE_ANDROID,
                MaintenanceModeConfig::class.java
            )
        } returns config
    }

    private fun createViewModel() = SplashViewModel(
        generateAnonymousTokenUseCase,
        sessionEntryResolver,
        connectionDecisionEventHandler,
        configProvider,
    )

    @Test
    fun `given token request gave up on lost connection when user retries then requests token again and navigates`() =
        runTest {
            val expectedData = AnonymousSessionData("jwt_acc", "Bearer", 900, "1755639300")
            coEvery { generateAnonymousTokenUseCase() } throws ConnectionLostException(null) andThen expectedData

            val viewModel = createViewModel()
            advanceUntilIdle()
            decisionListener.captured(ConnectionDecisionEvent(retry = true))

            assertEquals(SplashEffect.NavigateTo(OnboardingDestination), viewModel.effect.first())
            coVerify(exactly = 2) { generateAnonymousTokenUseCase() }
        }

    @Test
    fun `given token already generated when retry arrives then does not request token again`() =
        runTest {
            val expectedData = AnonymousSessionData("jwt_acc", "Bearer", 900, "1755639300")
            coEvery { generateAnonymousTokenUseCase() } returns expectedData

            createViewModel()
            advanceUntilIdle()
            decisionListener.captured(ConnectionDecisionEvent(retry = true))
            advanceUntilIdle()

            coVerify(exactly = 1) { generateAnonymousTokenUseCase() }
        }

    @Test
    fun `when SplashViewModel initialized then invokes GenerateAnonymousTokenUseCase and emits NavigateToOnboarding effect`() =
        runTest {
            val expectedData = AnonymousSessionData("jwt_acc", "Bearer", 900, "1755639300")
            coEvery { generateAnonymousTokenUseCase() } returns expectedData

            val viewModel = createViewModel()

            val effect = viewModel.effect.first()
            assertEquals(SplashEffect.NavigateTo(OnboardingDestination), effect)
            assertFalse(viewModel.state.value.isLoading)
            coVerify(exactly = 1) { generateAnonymousTokenUseCase() }
        }

    @Test
    fun `given GenerateAnonymousTokenUseCase fails when SplashViewModel initialized then blocks with token error without navigating`() =
        runTest {
            coEvery { generateAnonymousTokenUseCase() } throws RuntimeException("Server error")

            val viewModel = createViewModel()
            advanceUntilIdle()

            assertEquals(
                SplashBlocker.TokenError(ErrorCode.INTERNAL_EXCEPTION),
                viewModel.state.value.blocker
            )
            assertFalse(viewModel.state.value.isLoading)
            coVerify(exactly = 1) { generateAnonymousTokenUseCase() }
            coVerify(exactly = 0) { sessionEntryResolver.resolve() }
        }

    @Test
    fun `given token error when user retries then clears the sheet and navigates`() = runTest {
        val expectedData = AnonymousSessionData("jwt_acc", "Bearer", 900, "1755639300")
        coEvery { generateAnonymousTokenUseCase() } throws RuntimeException("Server error") andThen expectedData

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onIntent(SplashIntent.Retry)

        assertEquals(SplashEffect.NavigateTo(OnboardingDestination), viewModel.effect.first())
        assertNull(viewModel.state.value.blocker)
        coVerify(exactly = 2) { generateAnonymousTokenUseCase() }
    }

    @Test
    fun `given token error when retry fails again then keeps blocking`() = runTest {
        coEvery { generateAnonymousTokenUseCase() } throws RuntimeException("Server error")

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onIntent(SplashIntent.Retry)
        advanceUntilIdle()

        assertEquals(
            SplashBlocker.TokenError(ErrorCode.INTERNAL_EXCEPTION),
            viewModel.state.value.blocker
        )
        coVerify(exactly = 2) { generateAnonymousTokenUseCase() }
    }

    @Test
    fun `given lost connection when token fails then leaves the retry to the connection sheet`() =
        runTest {
            coEvery { generateAnonymousTokenUseCase() } throws ConnectionLostException(null)

            val viewModel = createViewModel()
            advanceUntilIdle()

            assertNull(viewModel.state.value.blocker)
        }

    @Test
    fun `when SplashViewModel initialized then navigates to the destination from SessionEntryResolver`() =
        runTest {
            val expectedData = AnonymousSessionData("jwt_acc", "Bearer", 900, "1755639300")
            coEvery { generateAnonymousTokenUseCase() } returns expectedData
            coEvery { sessionEntryResolver.resolve() } returns LoginDestination

            val viewModel = createViewModel()

            val effect = viewModel.effect.first()
            assertEquals(SplashEffect.NavigateTo(LoginDestination), effect)
        }

    @Test
    fun `when initialized then waits for the config before requesting the token`() = runTest {
        coEvery { generateAnonymousTokenUseCase() } returns AnonymousSessionData(
            "jwt_acc",
            "Bearer",
            900,
            "1755639300"
        )

        createViewModel()
        advanceUntilIdle()

        coVerifyOrder {
            configProvider.awaitInitialFetch(any())
            generateAnonymousTokenUseCase()
        }
    }

    @Test
    fun `given version below required when initialized then blocks with force update and skips the token`() =
        runTest {
            forceUpdateReturns(
                ForceUpdateConfig(
                    requireForceUpdate = true,
                    versionCode = Int.MAX_VALUE
                )
            )
            maintenanceReturns(
                MaintenanceModeConfig(
                    requireMaintenanceMode = true,
                    maintenanceMessage = "Down"
                )
            )

            val viewModel = createViewModel()
            advanceUntilIdle()

            assertEquals(SplashBlocker.ForceUpdate, viewModel.state.value.blocker)
            assertFalse(viewModel.state.value.isLoading)
            coVerify(exactly = 0) { generateAnonymousTokenUseCase() }
        }

    @Test
    fun `given version already at required when initialized then does not block`() = runTest {
        forceUpdateReturns(ForceUpdateConfig(requireForceUpdate = true, versionCode = 0))
        coEvery { generateAnonymousTokenUseCase() } returns AnonymousSessionData(
            "jwt_acc",
            "Bearer",
            900,
            "1755639300"
        )

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.blocker)
        coVerify(exactly = 1) { generateAnonymousTokenUseCase() }
    }

    @Test
    fun `given force update not required when initialized then does not block`() = runTest {
        forceUpdateReturns(
            ForceUpdateConfig(
                requireForceUpdate = false,
                versionCode = Int.MAX_VALUE
            )
        )
        coEvery { generateAnonymousTokenUseCase() } returns AnonymousSessionData(
            "jwt_acc",
            "Bearer",
            900,
            "1755639300"
        )

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertNull(viewModel.state.value.blocker)
    }

    @Test
    fun `given maintenance when initialized then blocks with the config message and skips the token`() =
        runTest {
            maintenanceReturns(
                MaintenanceModeConfig(
                    requireMaintenanceMode = true,
                    maintenanceMessage = "Back at 10"
                )
            )

            val viewModel = createViewModel()
            advanceUntilIdle()

            assertEquals(SplashBlocker.Maintenance("Back at 10"), viewModel.state.value.blocker)
            coVerify(exactly = 0) { generateAnonymousTokenUseCase() }
        }

    @Test
    fun `given maintenance still on when retrying then keeps blocking`() = runTest {
        maintenanceReturns(
            MaintenanceModeConfig(
                requireMaintenanceMode = true,
                maintenanceMessage = "Down"
            )
        )

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onIntent(SplashIntent.Retry)
        advanceUntilIdle()

        assertEquals(SplashBlocker.Maintenance("Down"), viewModel.state.value.blocker)
        coVerify(exactly = 0) { generateAnonymousTokenUseCase() }
    }

    @Test
    fun `given maintenance ends when config updates then continues to the app`() = runTest {
        coEvery { generateAnonymousTokenUseCase() } returns AnonymousSessionData(
            "jwt_acc",
            "Bearer",
            900,
            "1755639300"
        )
        maintenanceReturns(
            MaintenanceModeConfig(
                requireMaintenanceMode = true,
                maintenanceMessage = "Down"
            )
        )

        val viewModel = createViewModel()
        advanceUntilIdle()
        maintenanceReturns(MaintenanceModeConfig(requireMaintenanceMode = false))
        configUpdates.tryEmit(setOf(ConfigKey.MAINTENANCE_MODE_ANDROID.key))
        advanceUntilIdle()

        assertNull(viewModel.state.value.blocker)
        assertEquals(SplashEffect.NavigateTo(OnboardingDestination), viewModel.effect.first())
    }
}
