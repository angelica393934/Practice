package com.bsb.newmobile.main

import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import com.bsb.newmobile.MainCoroutineRule
import com.bsb.newmobile.authorization.navigation.SessionEntryResolver
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEventHandler
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEventHandler
import com.bsb.newmobile.core.eventbus.event.SessionExpiredEventHandler
import com.bsb.newmobile.navigation.deeplink.DeepLinkPolicy
import com.bsb.newmobile.navigation.deeplink.DeepLinkResolver
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.HomeMessagesTabDestination
import com.bsb.newmobile.navigation.destination.LaunchableDestination
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.SplashDestination
import com.bsb.newmobile.shared.domain.usecase.LogoutUseCase
import com.bsb.newmobile.utils.deeplink.appDeepLinkPolicy
import com.bsb.newmobile.utils.deeplink.messagesDeepLinkKeys
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainMviViewModelDeepLinkTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private val scheduler get() = mainCoroutineRule.testDispatcher.scheduler
    private val request: DeepLinkRequest = mockk()
    private val deepLinkResolver: DeepLinkResolver = mockk()
    private val logoutUseCase: LogoutUseCase = mockk(relaxed = true)
    private val sessionEntryResolver: SessionEntryResolver = mockk()
    private var sleptMillis = 0L
    private val clock: ElapsedRealtimeClock = mockk {
        every { now() } answers { scheduler.currentTime + sleptMillis }
    }
    private var deepLinkPolicy = appDeepLinkPolicy

    private val viewModel by lazy {
        MainMviViewModel(
            deepLinkResolver,
            deepLinkPolicy,
            mockk<SessionExpiredEventHandler>(relaxed = true),
            mockk<ConnectionLostEventHandler>(relaxed = true),
            mockk<ConnectionDecisionEventHandler>(relaxed = true),
            logoutUseCase,
            sessionEntryResolver,
            clock,
            mockk(relaxed = true),
        )
    }

    @Before
    fun setUp() {
        every { deepLinkResolver.resolve(request) } returns messagesDeepLinkKeys
        coEvery { sessionEntryResolver.isActivated() } returns true
        coEvery { sessionEntryResolver.resolve() } returns LoginDestination
    }

    private fun receive(isFromNotification: Boolean = false) {
        viewModel.onIntent(MainIntent.DeepLinkReceived(request, isFromNotification))
    }

    @Test
    fun `given activated device when post login link received then link is pending`() {
        // When
        receive()

        // Then
        assertEquals(messagesDeepLinkKeys, viewModel.state.value.openableDeepLink)
    }

    @Test
    fun `given device not activated when post login link received then link is dropped`() {
        // Given
        coEvery { sessionEntryResolver.isActivated() } returns false

        // When
        receive(isFromNotification = true)

        // Then
        assertNull(viewModel.state.value.pendingDeepLink)
    }

    @Test
    fun `given device not activated when general link received then link is pending`() {
        // Given
        // The app has no general page yet, so this uses a stand-in
        deepLinkPolicy = DeepLinkPolicy(
            postLoginPages = setOf(HomeMessagesTabDestination::class),
            sessionAnchorPages = setOf(HomeDashboardDestination::class),
            generalPages = setOf(GeneralTestDestination::class),
            splashPages = setOf(SplashDestination::class),
        )
        val keys = listOf<AppNavKey>(GeneralTestDestination)
        coEvery { sessionEntryResolver.isActivated() } returns false
        every { deepLinkResolver.resolve(request) } returns keys

        // When
        receive()

        // Then
        assertEquals(keys, viewModel.state.value.pendingDeepLink)
    }

    @Test
    fun `given unknown link when opened from a notification then falls back to messages`() {
        // Given
        every { deepLinkResolver.resolve(request) } returns null

        // When
        receive(isFromNotification = true)

        // Then
        assertEquals(messagesDeepLinkKeys, viewModel.state.value.pendingDeepLink)
    }

    @Test
    fun `given link not allowed when opened from a notification then falls back to messages`() {
        // Given
        every { deepLinkResolver.resolve(request) } returns listOf(LoginDestination)

        // When
        receive(isFromNotification = true)

        // Then
        assertEquals(messagesDeepLinkKeys, viewModel.state.value.pendingDeepLink)
    }

    @Test
    fun `given unknown link when not from a notification then link is ignored`() {
        // Given
        every { deepLinkResolver.resolve(request) } returns null

        // When
        receive()

        // Then
        assertNull(viewModel.state.value.pendingDeepLink)
    }

    @Test
    fun `given idle session when link received then session expires and link is held back`() {
        // Given
        viewModel.onIntent(MainIntent.LoggedInChanged(true))
        sleptMillis = TIMEOUT

        // When
        receive()

        // Then
        assertTrue(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
        assertEquals(messagesDeepLinkKeys, viewModel.state.value.pendingDeepLink)
        assertNull(viewModel.state.value.openableDeepLink)
    }

    @Test
    fun `given pending link when expired dialog confirmed then restarts from splash and releases link after entry opens`() =
        runTest(mainCoroutineRule.testDispatcher) {
            // Given
            viewModel.onIntent(MainIntent.LoggedInChanged(true))
            sleptMillis = TIMEOUT
            receive()

            // When
            viewModel.onIntent(MainIntent.SessionExpiredConfirmed)
            scheduler.runCurrent()

            // Then
            assertEquals(
                MainEffect.NavigateToSessionEntry(SplashDestination),
                viewModel.effect.first(),
            )
            assertNull(viewModel.state.value.openableDeepLink)

            // When
            viewModel.onIntent(MainIntent.SessionEntryOpened)

            // Then
            assertFalse(MainDialog.SESSION_EXPIRED in viewModel.state.value.dialogs)
            assertEquals(messagesDeepLinkKeys, viewModel.state.value.openableDeepLink)
        }

    @Test
    fun `given no session expiry when session entry opened then state is unchanged`() {
        // Given
        receive()
        val stateBefore = viewModel.state.value

        // When
        viewModel.onIntent(MainIntent.SessionEntryOpened)

        // Then
        assertEquals(stateBefore, viewModel.state.value)
    }

    private companion object {
        const val TIMEOUT = 5 * 60 * 1000L
    }
}

private data object GeneralTestDestination : LaunchableDestination
