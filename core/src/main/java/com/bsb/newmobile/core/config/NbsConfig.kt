package com.bsb.newmobile.core.config

import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.key.FlagKey
import com.bsb.newmobile.core.config.provider.ConfigProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

object NbsConfig {
    private lateinit var configProvider: ConfigProvider

    val updates: Flow<Set<String>>
        get() = if (::configProvider.isInitialized) configProvider.updates else emptyFlow()

    fun init(configProvider: ConfigProvider) {
        this.configProvider = configProvider
    }

    suspend fun awaitInitialFetch(timeoutMillis: Long) {
        if (::configProvider.isInitialized) configProvider.awaitInitialFetch(timeoutMillis)
    }

    fun getString(key: ConfigKey): String =
        if (::configProvider.isInitialized) configProvider.getString(key) else ""

    fun getBoolean(key: ConfigKey, default: Boolean = false): Boolean =
        if (::configProvider.isInitialized) configProvider.getBoolean(key, default) else default

    fun getDouble(key: ConfigKey): Double =
        if (::configProvider.isInitialized) configProvider.getDouble(key) else 0.0

    fun getInt(key: ConfigKey): Int =
        if (::configProvider.isInitialized) configProvider.getInt(key) else 0

    fun getLong(key: ConfigKey): Long =
        if (::configProvider.isInitialized) configProvider.getLong(key) else 0L

    fun <T> getObject(key: ConfigKey, type: Class<T>): T? = if (::configProvider.isInitialized) {
        configProvider.getObject(key, type)
    } else {
        null
    }

    inline fun <reified T> getObject(key: ConfigKey): T? = getObject(key, T::class.java)

    fun getFlagConfig(flag: FlagKey, default: Boolean = false): FlagConfig {
        val config = if (::configProvider.isInitialized) configProvider.getFlagConfig(
            flag,
            default
        ) else null
        return config ?: FlagConfig(enabled = default)
    }
}
