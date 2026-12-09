package com.bsb.newmobile.navigation.deeplink

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.Snapshot
import com.bsb.newmobile.navigation.GeneralTestDestination
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.HomeMessagesTabDestination
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.LoginPinVerificationDestination
import com.bsb.newmobile.navigation.destination.SplashDestination
import com.bsb.newmobile.navigation.destination.TransferDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeepLinkNavigatorTest {

    private val policy = DeepLinkPolicy(
        postLoginPages = setOf(HomeMessagesTabDestination::class),
        sessionAnchorPages = setOf(HomeDashboardDestination::class),
        generalPages = setOf(GeneralTestDestination::class),
        splashPages = setOf(SplashDestination::class),
    )
    private val messagesKeys = listOf(HomeDashboardDestination, HomeMessagesTabDestination)

    private val pushed = mutableListOf<AppNavKey>()
    private var restartCount = 0

    private fun navigatorOn(backStack: MutableList<AppNavKey>) = DeepLinkNavigator(
        backStack = backStack,
        policy = policy,
        push = { pushed += it },
        restartFromSplash = {
            restartCount++
            backStack.clearAndGoTo(SplashDestination)
        },
    )

    private fun TestScope.applyStackChanges() {
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    @Test
    fun `given session when post login link opens then pops to home and pushes the rest`() =
        runTest {
            // Given
            val backStack =
                mutableStateListOf<AppNavKey>(HomeDashboardDestination, TransferDestination())

            // When
            navigatorOn(backStack).open(messagesKeys)

            // Then
            assertEquals(listOf<AppNavKey>(HomeDashboardDestination), backStack.toList())
            assertEquals(listOf<AppNavKey>(HomeMessagesTabDestination), pushed)
            assertEquals(0, restartCount)
        }

    @Test
    fun `given splash on stack when post login link opens then waits without restarting`() =
        runTest {
            // Given
            val backStack = mutableStateListOf<AppNavKey>(SplashDestination)

            // When
            val open = launch(UnconfinedTestDispatcher(testScheduler)) {
                navigatorOn(backStack).open(messagesKeys)
            }
            backStack.clearAndGoTo(WelcomeDestination())
            applyStackChanges()

            // Then
            assertFalse(open.isCompleted)
            assertEquals(0, restartCount)
            assertTrue(pushed.isEmpty())

            // When
            backStack.clearAndGoTo(HomeDashboardDestination)
            applyStackChanges()

            // Then
            assertTrue(open.isCompleted)
            assertEquals(listOf<AppNavKey>(HomeMessagesTabDestination), pushed)
        }

    @Test
    fun `given gate screen when post login link opens then restarts from splash and waits`() =
        runTest {
            // Given
            val backStack = mutableStateListOf<AppNavKey>(WelcomeDestination(), LoginDestination)

            // When
            val open = launch(UnconfinedTestDispatcher(testScheduler)) {
                navigatorOn(backStack).open(messagesKeys)
            }
            applyStackChanges()

            // Then
            assertEquals(1, restartCount)
            assertEquals(listOf<AppNavKey>(SplashDestination), backStack.toList())
            assertFalse(open.isCompleted)
            open.cancel()
        }

    @Test
    fun `given gate screen not listed anywhere when post login link waits then it stays closed`() =
        runTest {
            // Given
            val backStack = mutableStateListOf<AppNavKey>(SplashDestination)
            val open = launch(UnconfinedTestDispatcher(testScheduler)) {
                navigatorOn(backStack).open(messagesKeys)
            }

            // When
            backStack.clearAndGoTo(LoginPinVerificationDestination)
            applyStackChanges()

            // Then
            assertFalse(open.isCompleted)
            assertTrue(pushed.isEmpty())
            open.cancel()
        }

    @Test
    fun `given splash when general link opens then waits for splash only and never restarts`() =
        runTest {
            // Given
            val backStack = mutableStateListOf<AppNavKey>(SplashDestination)
            val open = launch(UnconfinedTestDispatcher(testScheduler)) {
                navigatorOn(backStack).open(listOf(GeneralTestDestination))
            }
            assertFalse(open.isCompleted)

            // When
            backStack.clearAndGoTo(LoginDestination)
            applyStackChanges()

            // Then
            assertTrue(open.isCompleted)
            assertEquals(listOf<AppNavKey>(GeneralTestDestination), pushed)
            assertEquals(0, restartCount)
        }
}
