package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.di.ApplicationScope
import com.bsb.newmobile.core.eventbus.EventBus
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEvent
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEvent
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEventHandler
import com.bsb.newmobile.corenetwork.helper.ConnectivityChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.time.Duration.Companion.milliseconds

/** Must stay an [IOException]: OkHttp crashes on anything else thrown from an interceptor. */
internal class NoConnectivityIOException(cause: IOException) : IOException(cause.message, cause)

/**
 * Must stay the outermost interceptor so a retry rebuilds headers and tokens.
 *
 * A GET, or an endpoint marked [RetryOnConnectionLost], is silently repeated a few times first
 * because the connection often drops only briefly, e.g. when the app leaves the foreground. If it
 * still fails without internet it waits here for the user's answer on the global sheet, so a retry
 * repeats only that request and the caller never sees the failure. Anything else is never repeated
 * because it may already have reached the server, it only gets the same time for the internet to
 * come back before the sheet shows.
 */
class ConnectivityInterceptor internal constructor(
    private val connectivityChecker: ConnectivityChecker,
    private val connectionLostEventHandler: ConnectionLostEventHandler,
    private val scope: CoroutineScope,
    private val retryDelaysMillis: List<Long>,
) : Interceptor {

    @Inject
    constructor(
        connectivityChecker: ConnectivityChecker,
        connectionLostEventHandler: ConnectionLostEventHandler,
        @ApplicationScope scope: CoroutineScope,
    ) : this(connectivityChecker, connectionLostEventHandler, scope, RETRY_DELAYS_MILLIS)

    override fun intercept(chain: Interceptor.Chain): Response {
        val isRetryable = chain.request().isRetryable()
        var retries = 0
        while (true) {
            try {
                return chain.proceed(chain.request())
            } catch (e: IOException) {
                // A canceled call is the caller leaving
                if (chain.call().isCanceled()) throw e

                if (!isRetryable) {
                    // With internet it is a server/DNS failure
                    if (awaitInternet(chain.call())) throw e
                    scope.launch { connectionLostEventHandler.publish(ConnectionLostEvent) }
                    throw NoConnectivityIOException(e)
                }
                if (retries < retryDelaysMillis.size && e.isWorthRetrying()) {
                    pause(chain.call(), retryDelaysMillis[retries++])
                    if (chain.call().isCanceled()) throw e
                    continue
                }
                if (connectivityChecker.hasInternet()) throw e
                if (!awaitRetryDecision(chain.call())) throw NoConnectivityIOException(e)
                retries = 0
            }
        }
    }

    // Each attempt already took the full timeout, and a pin mismatch or a non-JSON page from the
    // server cannot heal by repeating
    private fun IOException.isWorthRetrying(): Boolean =
        this !is SocketTimeoutException && this !is SSLPeerUnverifiedException &&
                this !is NonJsonResponseIOException

    private fun awaitInternet(call: Call): Boolean {
        if (connectivityChecker.hasInternet()) return true
        retryDelaysMillis.forEach { delayMillis ->
            pause(call, delayMillis)
            if (connectivityChecker.hasInternet()) return true
            if (call.isCanceled()) return false
        }
        return false
    }

    private fun pause(call: Call, millis: Long) {
        runBlocking {
            withTimeoutOrNull(millis.milliseconds) {
                while (!call.isCanceled()) delay(POLL_MILLIS)
            }
        }
    }

    private fun Request.isRetryable(): Boolean =
        method == METHOD_GET || tag(Invocation::class.java)?.method()
            ?.isAnnotationPresent(RetryOnConnectionLost::class.java) == true

    private fun awaitRetryDecision(call: Call): Boolean = runBlocking {
        // Started before publishing so the answer cannot be missed
        val decision = async(start = CoroutineStart.UNDISPATCHED) {
            EventBus.events.filterIsInstance<ConnectionDecisionEvent>().first()
        }
        connectionLostEventHandler.publish(ConnectionLostEvent)

        withTimeoutOrNull(MAX_WAIT_MILLIS.milliseconds) {
            while (!decision.isCompleted && !call.isCanceled()) delay(POLL_MILLIS.milliseconds)
        }
        val shouldRetry = decision.isCompleted && decision.await().retry
        decision.cancel()
        shouldRetry
    }

    private companion object {
        const val METHOD_GET = "GET"
        const val POLL_MILLIS = 200L
        const val MAX_WAIT_MILLIS = 120_000L
        val RETRY_DELAYS_MILLIS = listOf(1_000L, 2_000L, 3_000L)
    }
}
