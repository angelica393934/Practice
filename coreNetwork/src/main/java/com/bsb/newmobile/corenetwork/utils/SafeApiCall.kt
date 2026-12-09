package com.bsb.newmobile.corenetwork.utils

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.exceptions.CertificatePinningException
import com.bsb.newmobile.core.exceptions.ConnectionLostException
import com.bsb.newmobile.core.exceptions.HostResolutionException
import com.bsb.newmobile.core.exceptions.MalformedResponseException
import com.bsb.newmobile.core.exceptions.NetworkException
import com.bsb.newmobile.core.exceptions.NonJsonResponseException
import com.bsb.newmobile.core.exceptions.SecureConnectionException
import com.bsb.newmobile.core.exceptions.TimeoutException
import com.bsb.newmobile.core.utils.AppJson
import com.bsb.newmobile.corenetwork.interceptor.NoConnectivityIOException
import com.bsb.newmobile.corenetwork.interceptor.NonJsonResponseIOException
import com.bsb.newmobile.corenetwork.model.ApiResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.serialization.SerializationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeApiCall(block: suspend () -> Response<T>): T {
    return try {
        val response = block()
        if (!response.isSuccessful) {
            val errorBodyString = response.errorBody()?.string()
            val parsedError = errorBodyString?.let {
                runCatching { AppJson.decodeFromString<ApiResponse<Unit>>(it) }.getOrNull()
            }

            throw ApiException(
                httpStatusCode = response.code(),
                code = parsedError?.code.orEmpty(),
                message = parsedError?.message ?: response.message(),
            )
        }
        response.body() ?: throw ApiException(
            httpStatusCode = response.code(),
            code = "E204",
            message = "Response body is null"
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        throw e
    } catch (e: IOException) {
        throw e.toNetworkException()
    } catch (e: SerializationException) {
        throw MalformedResponseException(e, e.message.orEmpty())
    }
}

fun <T> Flow<T>.catchNetworkException(): Flow<T> =
    catch { e ->
        when (e) {
            is CancellationException -> throw e
            is IOException -> throw e.toNetworkException()
            is SerializationException -> throw MalformedResponseException(e, e.message.orEmpty())
            else -> throw e
        }
    }

// Subclasses go before their parents: SSLPeerUnverifiedException is an SSLException
private fun IOException.toNetworkException(): NetworkException = when (this) {
    is NoConnectivityIOException -> ConnectionLostException(this)
    is NonJsonResponseIOException -> NonJsonResponseException(this, httpStatusCode)
    is UnknownHostException -> HostResolutionException(this, message.orEmpty())
    is SocketTimeoutException -> TimeoutException(this, message.orEmpty())
    is SSLPeerUnverifiedException -> CertificatePinningException(this, message.orEmpty())
    is SSLException -> SecureConnectionException(this, message.orEmpty())
    else -> NetworkException(this, message.orEmpty())
}
