package com.bsb.newmobile.corenetwork.interceptor

import com.bsb.newmobile.core.eventbus.EventBus
import com.bsb.newmobile.core.eventbus.event.ConnectionDecisionEvent
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEvent
import com.bsb.newmobile.core.eventbus.event.ConnectionLostEventHandler
import com.bsb.newmobile.core.exceptions.ConnectionLostException
import com.bsb.newmobile.core.exceptions.HostResolutionException
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Invocation
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLPeerUnverifiedException

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectivityInterceptorTest {

    private interface RetryableApi {
        @RetryOnConnectionLost
        fun anonymousSession()
    }

    private val eventHandler: ConnectionLostEventHandler = mockk(relaxed = true)
    private val chain: Interceptor.Chain = mockk {
        every { request() } returns Request.Builder().url("https://example.com").build()
        every { call() } returns mockk { every { isCanceled() } returns false }
    }

    private fun answerSheetWith(retry: Boolean) {
        coEvery { eventHandler.publish(any()) } coAnswers {
            EventBus.publish(ConnectionDecisionEvent(retry))
        }
    }

    private fun createInterceptor(hasInternet: Boolean) = ConnectivityInterceptor(
        connectivityChecker = { hasInternet },
        connectionLostEventHandler = eventHandler,
        scope = CoroutineScope(UnconfinedTestDispatcher()),
        retryDelaysMillis = listOf(0L, 0L, 0L),
    )

    @Test
    fun `given success response when intercept then returns response without event`() {
        // Given
        val response: Response = mockk()
        every { chain.proceed(any()) } returns response

        // When
        val result = createInterceptor(hasInternet = false).intercept(chain)

        // Then
        assertSame(response, result)
        coVerify(exactly = 0) { eventHandler.publish(any()) }
    }

    @Test
    fun `given GET failure without internet when user retries then repeats request and returns response`() {
        // Given
        val response: Response = mockk()
        val failure = UnknownHostException("no host")
        every { chain.proceed(any()) } throwsMany List(4) { failure } andThen response
        answerSheetWith(retry = true)

        // When
        val result = createInterceptor(hasInternet = false).intercept(chain)

        // Then
        assertSame(response, result)
        verify(exactly = 5) { chain.proceed(any()) }
        coVerify(exactly = 1) { eventHandler.publish(ConnectionLostEvent) }
    }

    @Test
    fun `given GET failure without internet when user dismisses then throws without repeating`() {
        // Given
        every { chain.proceed(any()) } throws UnknownHostException("no host")
        answerSheetWith(retry = false)

        // When
        assertThrows(NoConnectivityIOException::class.java) {
            createInterceptor(hasInternet = false).intercept(chain)
        }

        // Then
        verify(exactly = 4) { chain.proceed(any()) }
    }

    @Test
    fun `given POST failure without internet when intercept then throws without waiting or repeating`() {
        // Given
        every { chain.request() } returns Request.Builder()
            .url("https://example.com")
            .post(ByteArray(0).toRequestBody())
            .build()
        every { chain.proceed(any()) } throws UnknownHostException("no host")

        // When
        assertThrows(NoConnectivityIOException::class.java) {
            createInterceptor(hasInternet = false).intercept(chain)
        }

        // Then
        verify(exactly = 1) { chain.proceed(any()) }
        coVerify(exactly = 1) { eventHandler.publish(ConnectionLostEvent) }
    }

    @Test
    fun `given marked POST failure without internet when user retries then repeats request`() {
        // Given
        val response: Response = mockk()
        every { chain.request() } returns Request.Builder()
            .url("https://example.com")
            .post(ByteArray(0).toRequestBody())
            .tag(
                Invocation::class.java,
                Invocation.of(
                    RetryableApi::class.java.getMethod("anonymousSession"),
                    emptyList<Any>()
                ),
            )
            .build()
        val failure = UnknownHostException("no host")
        every { chain.proceed(any()) } throwsMany List(4) { failure } andThen response
        answerSheetWith(retry = true)

        // When
        val result = createInterceptor(hasInternet = false).intercept(chain)

        // Then
        assertSame(response, result)
        verify(exactly = 5) { chain.proceed(any()) }
    }

    @Test
    fun `given waiting GET when call is canceled then stops waiting and throws`() {
        // Given
        every { chain.proceed(any()) } throws UnknownHostException("no host")
        every { chain.call() } returns mockk {
            var canceled = false
            every { isCanceled() } answers { canceled }
            coEvery { eventHandler.publish(any()) } answers { canceled = true }
        }

        // When
        assertThrows(NoConnectivityIOException::class.java) {
            createInterceptor(hasInternet = false).intercept(chain)
        }

        // Then
        verify(exactly = 4) { chain.proceed(any()) }
    }

    @Test
    fun `given GET recovers within retries when intercept then returns response without event`() {
        // Given
        val response: Response = mockk()
        val failure = IOException("Connection reset")
        every { chain.proceed(any()) } throwsMany List(3) { failure } andThen response

        // When
        val result = createInterceptor(hasInternet = false).intercept(chain)

        // Then
        assertSame(response, result)
        verify(exactly = 4) { chain.proceed(any()) }
        coVerify(exactly = 0) { eventHandler.publish(any()) }
    }

    @Test
    fun `given GET timeout with internet when intercept then rethrows without repeating`() {
        // Given
        val failure = SocketTimeoutException("timeout")
        every { chain.proceed(any()) } throws failure

        // When
        val thrown = assertThrows(IOException::class.java) {
            createInterceptor(hasInternet = true).intercept(chain)
        }

        // Then
        assertSame(failure, thrown)
        verify(exactly = 1) { chain.proceed(any()) }
    }

    @Test
    fun `given GET pinning failure with internet when intercept then rethrows without repeating`() {
        // Given
        val failure = SSLPeerUnverifiedException("pin mismatch")
        every { chain.proceed(any()) } throws failure

        // When
        val thrown = assertThrows(IOException::class.java) {
            createInterceptor(hasInternet = true).intercept(chain)
        }

        // Then
        assertSame(failure, thrown)
        verify(exactly = 1) { chain.proceed(any()) }
    }

    @Test
    fun `given POST failure when internet returns during wait then rethrows without event or repeating`() {
        // Given
        val failure = IOException("Connection reset")
        every { chain.request() } returns Request.Builder()
            .url("https://example.com")
            .post(ByteArray(0).toRequestBody())
            .build()
        every { chain.proceed(any()) } throws failure
        val hasInternet = listOf(false, true).iterator()
        val interceptor = ConnectivityInterceptor(
            connectivityChecker = { hasInternet.next() },
            connectionLostEventHandler = eventHandler,
            scope = CoroutineScope(UnconfinedTestDispatcher()),
            retryDelaysMillis = listOf(0L, 0L, 0L),
        )

        // When
        val thrown = assertThrows(IOException::class.java) { interceptor.intercept(chain) }

        // Then
        assertSame(failure, thrown)
        verify(exactly = 1) { chain.proceed(any()) }
        coVerify(exactly = 0) { eventHandler.publish(any()) }
    }

    @Test
    fun `given io failure with internet when intercept then rethrows original without event`() {
        // Given
        val failure = UnknownHostException("no host")
        every { chain.proceed(any()) } throws failure

        // When
        val thrown = assertThrows(IOException::class.java) {
            createInterceptor(hasInternet = true).intercept(chain)
        }

        // Then
        assertSame(failure, thrown)
        coVerify(exactly = 0) { eventHandler.publish(any()) }
    }

    @Test
    fun `given canceled call without internet when intercept then rethrows original without event`() {
        // Given
        val failure = IOException("Canceled")
        every { chain.proceed(any()) } throws failure
        every { chain.call() } returns mockk { every { isCanceled() } returns true }

        // When
        val thrown = assertThrows(IOException::class.java) {
            createInterceptor(hasInternet = false).intercept(chain)
        }

        // Then
        assertSame(failure, thrown)
        coVerify(exactly = 0) { eventHandler.publish(any()) }
    }

    @Test
    fun `given no connectivity failure when safeApiCall then throws ConnectionLostException`() =
        runTest {
            // When
            val thrown = runCatching {
                safeApiCall<Unit> { throw NoConnectivityIOException(IOException("offline")) }
            }.exceptionOrNull()

            // Then
            assertTrue(thrown is ConnectionLostException)
        }

    @Test
    fun `given unknown host with internet when safeApiCall then keeps HostResolutionException`() =
        runTest {
            // When
            val thrown = runCatching {
                safeApiCall<Unit> { throw UnknownHostException("no host") }
            }.exceptionOrNull()

            // Then
            assertTrue(thrown is HostResolutionException)
        }
}
