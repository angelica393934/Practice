package com.bsb.newmobile.core.config.provider

import com.bsb.newmobile.core.BuildConfig
import com.bsb.newmobile.core.config.ActivationState
import com.bsb.newmobile.core.config.ConfigDefaults
import com.bsb.newmobile.core.config.ConfigDetail
import com.bsb.newmobile.core.config.FlagConfig
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.key.FlagKey
import com.bsb.newmobile.core.config.utils.addOnConfigUpdateListener
import com.bsb.newmobile.core.config.utils.fetchAndActivate
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import timber.log.Timber

private const val FIREABSE_CONFIG_PROVIDER_TAG = "FirebaseConfigProvider"
private const val DEBUG_FETCH_INTERVAL_SECONDS = 1L
private const val RELEASE_FETCH_INTERVAL_SECONDS = 3600L
private const val UPDATES_BUFFER_CAPACITY = 8

class FirebaseConfigProvider(
    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig,
    private val json: Json,
    private val configDefaults: ConfigDefaults,
) : ConfigProvider {
    private val setting = remoteConfigSettings {
        minimumFetchIntervalInSeconds =
            if (BuildConfig.DEBUG) DEBUG_FETCH_INTERVAL_SECONDS else RELEASE_FETCH_INTERVAL_SECONDS
        fetchTimeoutInSeconds = 10
    }

    private val _updates = MutableSharedFlow<Set<String>>(
        extraBufferCapacity = UPDATES_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val updates: Flow<Set<String>> = _updates.asSharedFlow()

    private val hasFetchedBefore = remoteConfig.info.fetchTimeMillis > 0
    private val initialFetchFinished = CompletableDeferred<Unit>()

    init {
        with(remoteConfig) {
//            setDefaultsAsync(R.xml.firebase_remote_config_defaults)
            setConfigSettingsAsync(setting).addOnSuccessListener {
                Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d("Firebase config default value has been set")
            }
        }
        initialFetch()
        testConfig()
    }

    private fun testConfig() {
        // For test config
    }

    private fun initialFetch() {
        Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d("initialFetch: Init remote fetching")

        remoteConfig.fetchAndActivate(
            onComplete = {
                Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d("fetchAndActivate: activate $it, config version: ${getConfigVersion()}")
                if (it) _updates.tryEmit(remoteConfig.all.keys.toSet())
                initialFetchFinished.complete(Unit)
            },
            onFailure = {
                Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d("fetchAndActivate: failed activate $it")
                initialFetchFinished.complete(Unit)
            },
        )

        remoteConfig.addOnConfigUpdateListener(
            onUpdate = { config ->
                Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d("configUpdate: updated config fetched ${config.updatedKeys.joinToString()}")
                remoteConfig.activate()
                    .addOnSuccessListener { _updates.tryEmit(config.updatedKeys) }
            },
            onError = { e ->
                Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d("configUpdate: failed to update config, ${e.code} ${e.message}")
            },
        )
    }

    override suspend fun awaitInitialFetch(timeoutMillis: Long) {
        if (hasFetchedBefore) return
        withTimeoutOrNull(timeoutMillis) { initialFetchFinished.await() }
    }

    override fun getConfigVersion(): Int = getInt(ConfigKey.CONFIG_VERSION)

    override fun getString(key: ConfigKey): String = getValue(key.key)

    override fun getDouble(key: ConfigKey): Double = getString(key).toDoubleOrNull() ?: 0.0

    override fun getInt(key: ConfigKey): Int = getString(key).toIntOrNull() ?: 0

    override fun getLong(key: ConfigKey): Long = getString(key).toLongOrNull() ?: 0L

    private fun getValue(key: String): String {
        val value = remoteConfig.getValue(key)
        return if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_REMOTE) value.asString() else configDefaults.getString(
            key
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T> getObject(key: ConfigKey, type: Class<T>): T? {
        val jsonString = getString(key)
        if (jsonString.isEmpty()) return null
        return runCatching {
            json.decodeFromString(json.serializersModule.serializer(type), jsonString) as? T
        }.getOrNull()
    }

    override fun getFlagConfig(flag: FlagKey, default: Boolean): FlagConfig {
        val jsonString = getValue(flag.key)
        Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d(flag.key)
        Timber.tag(FIREABSE_CONFIG_PROVIDER_TAG).d(jsonString)
        if (jsonString.isEmpty()) return FlagConfig(enabled = default)
        jsonString.toBooleanStrictOrNull()?.let { enabled ->
            return FlagConfig(
                enabled,
                ConfigDetail(state = if (enabled) ActivationState.ACTIVE else ActivationState.DISABLED)
            )
        }
        return runCatching { json.decodeFromString<FlagConfig>(jsonString) }.getOrNull() ?: FlagConfig(enabled = default)
    }
}
