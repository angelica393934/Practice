package com.bsb.newmobile.corenetwork.helper.ssl

import com.bsb.newmobile.core.config.ConfigDefaults
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.key.FlagKey
import com.bsb.newmobile.core.config.provider.ConfigProvider
import com.bsb.newmobile.core.di.ApplicationScope
import com.bsb.newmobile.core.model.DynamicSSL
import com.bsb.newmobile.core.storage.DynamicSSLStorage
import com.bsb.newmobile.core.utils.RemoteConfigProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DynamicSSLProviderImpl @Inject constructor(
    private val dynamicSSLStorage: DynamicSSLStorage,
    @RemoteConfigProvider private val configProvider: ConfigProvider,
    private val configDefaults: ConfigDefaults,
    private val json: Json,
    @ApplicationScope private val scope: CoroutineScope,
) : DynamicSSLProvider {
    // ----------------------------
    // Volatile ensures all threads see the most up-to-date reference
    // ----------------------------
    @Volatile
    private var active: ResolvedSSL? = null

    @Volatile
    private var initialized = false
    private val cacheLock = Mutex()

    override suspend fun ensureInitialized() {
        // Fast path: already initialized
        if (initialized) return

        // Slow path: only one coroutine allowed to run this block
        cacheLock.withLock {
            // Recheck condition after acquiring lock to avoid race
            if (initialized) return

            // Subscribe before reading so an update can't slip in between
            scope.launch(start = CoroutineStart.UNDISPATCHED) { observeRemoteUpdates() }

            val stored = loadStored()
            active = newestOf(stored, loadBundled(), loadRemote())
            persistIfChanged(stored?.config)
            if (active == null) Timber.tag(TAG).e("No valid SSL pinning config available")
            initialized = true
        }
    }

    // ----------------------------
    // Safe synchronous access for clients (e.g., OkHttp interceptors)
    // Blocks only for the local read on first use, never for the remote fetch
    // ----------------------------
    override fun getCertificatePinnerSync(): DynamicCertificatePinner? {
        if (!initialized) runBlocking { ensureInitialized() }
        if (configProvider.getFlagConfig(FlagKey.SSL_PINNING, false)?.enabled != true) return null
        return active?.pinner
    }

    private suspend fun observeRemoteUpdates() {
        configProvider.updates.collect { keys ->
            if (ConfigKey.DYNAMIC_SSL_PINNING.key in keys) refresh()
        }
    }

    private suspend fun refresh() = cacheLock.withLock {
        val previous = active
        active = newestOf(previous, loadRemote())
        persistIfChanged(previous?.config)
    }

    // ----------------------------
    // Newest lastUpdatedAt wins, so an older config can never replace a newer one
    // On a tie the earlier argument wins
    // ----------------------------
    private fun newestOf(vararg candidates: ResolvedSSL?): ResolvedSSL? =
        candidates.filterNotNull().maxByOrNull { it.updatedAt }

    private suspend fun persistIfChanged(previous: DynamicSSL?) {
        val current = active?.config ?: return
        if (current == previous) return
        runCatching { dynamicSSLStorage.save(current) }
            .onFailure { Timber.tag(TAG).w(it, "Failed to save SSL pinning config") }
    }

    private suspend fun loadStored(): ResolvedSSL? =
        runCatching { dynamicSSLStorage.load() }
            .onFailure { Timber.tag(TAG).w(it, "Failed to read stored SSL pinning config") }
            .getOrNull()
            ?.resolveOrNull()

    // Empty remote pairs are ignored so a bad publish can't wipe the pins; turn pinning off with the switch
    private fun loadRemote(): ResolvedSSL? =
        configProvider.getObject(ConfigKey.DYNAMIC_SSL_PINNING, DynamicSSL::class.java)
            ?.takeIf { it.pairs.isNotEmpty() }
            ?.resolveOrNull()

    private fun loadBundled(): ResolvedSSL? =
        runCatching { json.decodeFromString<DynamicSSL>(configDefaults.getString(ConfigKey.DYNAMIC_SSL_PINNING.key)) }
            .onFailure { Timber.tag(TAG).w(it, "Failed to read bundled SSL pinning config") }
            .getOrNull()
            ?.resolveOrNull()

    private companion object {
        const val TAG = "DynamicSSLProvider"
    }
}
