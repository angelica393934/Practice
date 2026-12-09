package com.bsb.newmobile.core.error

import com.bsb.newmobile.core.extensions.isConnectionLost

/**
 * A failure shown on the general error sheet. [retry] is sent again from its button, or null when
 * the button only closes the sheet.
 */
data class GeneralError<out R>(
    val errorCode: ErrorCode,
    val retry: R? = null,
)

/** Null on a lost connection, which the global connection sheet already shows. */
fun <R> Throwable.toGeneralError(retry: R? = null): GeneralError<R>? =
    if (isConnectionLost()) null else GeneralError(errorCode, retry)
