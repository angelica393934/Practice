package com.bsb.newmobile.core.base

import com.bsb.newmobile.core.exceptions.ConnectionLostException
import com.bsb.newmobile.core.exceptions.NetworkException
import com.bsb.newmobile.core.state.ScreenState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BaseMviViewModelTest {

    private class TestViewModel :
        BaseMviViewModel<Unit, ScreenState<Unit>, ScreenState<Unit>, String>(
            ScreenState.default()
        ) {
        override fun onIntent(intent: Unit) = Unit

        override fun reduce(currentState: ScreenState<Unit>, event: ScreenState<Unit>) = event

        private fun fail(error: Throwable) {
            sendEvent(ScreenState.error(error, "failed"))
            sendEffect("toast")
        }

        suspend fun runSuspend(error: Throwable) = startMviSuspend<Unit>(
            onLoading = { sendEvent(ScreenState.loading()) },
            onError = ::fail,
        ) { throw error }

        suspend fun runFlow(error: Throwable) = flow<Unit> { throw error }.startMviFlow(
            onLoading = { sendEvent(ScreenState.loading()) },
            onError = ::fail,
            onSuccess = {},
        )
    }

    private val connectionLost = ConnectionLostException(null)
    private val otherError = NetworkException()

    @Test
    fun `given connection lost when startMviSuspend then state is offline and effect dropped`() =
        runTest {
            // Given
            val viewModel = TestViewModel()

            // When
            viewModel.runSuspend(connectionLost)

            // Then
            assertEquals(ScreenState.Offline, viewModel.state.value)
            assertNull(withTimeoutOrNull(100) { viewModel.effect.first() })
        }

    @Test
    fun `given connection lost when startMviFlow then state is offline and effect dropped`() =
        runTest {
            // Given
            val viewModel = TestViewModel()

            // When
            viewModel.runFlow(connectionLost)

            // Then
            assertEquals(ScreenState.Offline, viewModel.state.value)
            assertNull(withTimeoutOrNull(100) { viewModel.effect.first() })
        }

    @Test
    fun `given other error when startMviSuspend then error and effect reach the UI`() = runTest {
        // Given
        val viewModel = TestViewModel()

        // When
        viewModel.runSuspend(otherError)

        // Then
        assertEquals(ScreenState.error<Unit>(otherError, "failed"), viewModel.state.value)
        assertEquals("toast", viewModel.effect.first())
    }

    @Test
    fun `given connection lost then later error when startMviSuspend then effects work again`() =
        runTest {
            // Given
            val viewModel = TestViewModel()
            viewModel.runSuspend(connectionLost)

            // When
            viewModel.runSuspend(otherError)

            // Then
            assertEquals("toast", viewModel.effect.first())
        }
}
