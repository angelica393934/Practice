package com.bsb.newmobile.main

import com.bsb.newmobile.MainCoroutineRule
import com.bsb.newmobile.authorization.navigation.SessionEntryResolver
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEventHandler
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEventHandler
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEvent
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEventHandler
import com.bsb.newmobile.navigation.deeplink.DeepLinkPolicy
import com.bsb.newmobile.navigation.deeplink.DeepLinkResolver
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainMviViewModelInactivityTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private val scheduler get() = mainCoroutineRule.testDispatcher.scheduler
    private val logoutUseCase: LogoutUseCase = mockk(relaxed = true)
    private val sessionExpiredEventHandler: SessionExpiredEventHandler = mockk(relaxed = true)
    private val sessionEntryResolver: SessionEntryResolver = mockk {
        coEvery { resolve() } returns LoginDestination
    }
    private var sleptMillis = 0L
    private val clock: ElapsedRealtimeClock = mockk {
        every { now() } answers { scheduler.currentTime + sleptMillis }
    }
    private val viewModel by lazy {
        MainMviViewModel(
            mockk<DeepLinkResolver>(),
            mockk<DeepLinkPolicy>(),
            sessionExpiredEventHandler,
            mockk<ConnectionLostEventHandler>(relaxed = true),
            mockk<ConnectionDecisionEventHandler>(relaxed = true),
            logoutUseCase,
            sessionEntryResolver,
            clock,
            mockk(relaxed = true),
        )
    }

    private fun advance(millis: Long) {
        scheduler.advanceTimeBy(millis)
        scheduler.runCurrent()
    }

    @Test
    fun `given logged in and idle when timeout passes then shows expired dialog without immediate logout`() {
        viewModel.onIntent(MainIntent.LoggedInChanged(true))

        advance(TIMEOUT - 1)
        assertFalse(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)

        advance(1)
        assertTrue(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
        coVerify(exactly = 0) { logoutUseCase() }
    }

    @Test
    fun `given user interacts when original timeout passes then session stays active`() {
        viewModel.onIntent(MainIntent.LoggedInChanged(true))

        advance(TIMEOUT - 1)
        viewModel.onIntent(MainIntent.UserInteracted)
        advance(TIMEOUT - 1)
        assertFalse(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)

        advance(1)
        assertTrue(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
    }

    @Test
    fun `given logged out when timeout passes then nothing happens`() {
        viewModel.onIntent(MainIntent.LoggedInChanged(true))
        viewModel.onIntent(MainIntent.LoggedInChanged(false))

        advance(TIMEOUT * 2)

        assertFalse(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
        coVerify(exactly = 0) { logoutUseCase() }
    }

    @Test
    fun `given device slept past timeout when app resumes then session expires right away`() {
        viewModel.onIntent(MainIntent.LoggedInChanged(true))

        sleptMillis = TIMEOUT
        viewModel.onIntent(MainIntent.AppResumed)

        assertTrue(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
        coVerify(exactly = 0) { logoutUseCase() }
    }

    @Test
    fun `given logout api fails when timeout passes then expired dialog still shows`() {
        coEvery { logoutUseCase() } throws IllegalStateException("boom")
        viewModel.onIntent(MainIntent.LoggedInChanged(true))

        advance(TIMEOUT)

        assertTrue(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
    }

    @Test
    fun `given server reports session expired then shows expired dialog without immediate logout`() {
        val onExpired = slot<(SessionExpiredEvent) -> Unit>()
        coEvery { sessionExpiredEventHandler.subscribe(capture(onExpired)) } returns Unit
        viewModel.state

        onExpired.captured(SessionExpiredEvent)
        onExpired.captured(SessionExpiredEvent)
        scheduler.runCurrent()

        assertTrue(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
        coVerify(exactly = 0) { logoutUseCase() }
    }

    @Test
    fun `when expired dialog confirmed then performs logout and navigates to welcome immediately`() =
        runTest(mainCoroutineRule.testDispatcher) {
            val pendingLogout = CompletableDeferred<Unit>()
            coEvery { logoutUseCase() } coAnswers { pendingLogout.await() }
            viewModel.onIntent(MainIntent.LoggedInChanged(true))
            advance(TIMEOUT)

            viewModel.onIntent(MainIntent.SessionExpiredConfirmed)
            viewModel.onIntent(MainIntent.SessionExpiredConfirmed)
            scheduler.runCurrent()

            assertEquals(
                MainEffect.NavigateToSessionEntry(WelcomeDestination()),
                viewModel.effect.first(),
            )

            pendingLogout.complete(Unit)
            scheduler.runCurrent()

            coVerify(exactly = 1) { logoutUseCase() }

            viewModel.onIntent(MainIntent.SessionEntryOpened)

            assertFalse(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
        }

    private companion object {
        const val TIMEOUT = 5 * 60 * 1000L
    }
}
