package com.bsb.newmobile.core.base

import androidx.lifecycle.ViewModel
import com.bsb.newmobile.core.extensions.isCancellation
import com.bsb.newmobile.core.extensions.isConnectionLost
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber

abstract class BaseMviViewModel<Intent : Any, Event : Any, State : Any, Effect : Any>(
    initialState: State
) : ViewModel() {

    val state: StateFlow<State>
        field = MutableStateFlow(initialState)

    private val effectChannel = Channel<Effect>(Channel.BUFFERED)
    val effect: Flow<Effect> = effectChannel.receiveAsFlow()

    private var isHandlingConnectionLost = false

    abstract fun onIntent(intent: Intent)

    protected fun sendEvent(event: Event) {
        state.update { currentState ->
            reduce(currentState, event)
        }
    }

    protected fun sendEffect(effect: Effect) {
        if (isHandlingConnectionLost) return
        effectChannel.trySend(effect)
    }

    protected suspend fun <T> Flow<T>.startMviFlow(
        onLoading: () -> Unit = {},
        onError: (Throwable) -> Unit = {},
        onSuccess: (T) -> Unit,
    ) = this
        .onStart { onLoading() }
        .catchMviException { error -> onError(error) }
        .collect { onSuccess(it) }

    protected suspend fun <T> startMviSuspend(
        onLoading: () -> Unit = {},
        onError: (Throwable) -> Unit = {},
        onSuccess: (T) -> Unit = {},
        block: suspend () -> T,
    ) {
        onLoading()
        try {
            val result = block()
            onSuccess(result)
        } catch (error: Throwable) {
            if (error.isCancellation()) throw error
            handleError(error, onError)
        }
    }

    protected fun <T> Flow<T>.catchMviException(
        onError: (Throwable) -> Unit
    ): Flow<T> = catch { error ->
        if (error.isCancellation()) throw error
        handleError(error, onError)
    }

    /**
     * A lost connection is already shown globally. [onError] still runs so it can clear loading
     * state, but its effects are dropped and ScreenState.error() resolves to Offline.
     */
    private fun handleError(error: Throwable, onError: (Throwable) -> Unit) {
        Timber.tag("exception").e(error.toString())
        isHandlingConnectionLost = error.isConnectionLost()
        try {
            onError(error)
        } finally {
            isHandlingConnectionLost = false
        }
    }

    abstract fun reduce(
        currentState: State,
        event: Event
    ): State
}
