package com.bsb.newmobile.core.config.provider

import com.bsb.newmobile.core.config.FlagConfig
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.key.FlagKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

interface ConfigProvider {
    /** Emits the changed keys after new values are activated. */
    val updates: Flow<Set<String>>
        get() = emptyFlow()

    /** Suspends until the first fetch ever finishes, returning at once if one already succeeded. */
    suspend fun awaitInitialFetch(timeoutMillis: Long) = Unit

    fun getConfigVersion(): Int

    fun getString(key: ConfigKey): String

    /** Returns [default] when the key is missing or is not a boolean. */
    fun getBoolean(key: ConfigKey, default: Boolean): Boolean =
        getString(key).toBooleanStrictOrNull() ?: default

    fun getDouble(key: ConfigKey): Double

    fun getInt(key: ConfigKey): Int

    fun getLong(key: ConfigKey): Long

    fun <T> getObject(key: ConfigKey, type: Class<T>): T?

    fun getFlagConfig(flag: FlagKey, default: Boolean): FlagConfig?
}
