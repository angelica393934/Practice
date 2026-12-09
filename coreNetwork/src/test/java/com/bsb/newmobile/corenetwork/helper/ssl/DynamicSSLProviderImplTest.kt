package com.bsb.newmobile.corenetwork.helper.ssl

import com.bsb.newmobile.core.config.ConfigDefaults
import com.bsb.newmobile.core.config.FlagConfig
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.key.FlagKey
import com.bsb.newmobile.core.config.provider.ConfigProvider
import com.bsb.newmobile.core.model.DynamicSSL
import com.bsb.newmobile.core.model.PairItem
import com.bsb.newmobile.core.storage.DynamicSSLStorage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DynamicSSLProviderImplTest {

    private val pin = "sha256/" + "A".repeat(43) + "="
    private val pinned =
        DynamicSSL("2026-11-01T00:00:00Z", listOf(PairItem("example.com", listOf(pin))))
    private val empty = DynamicSSL("1970-01-01T00:00:00Z", emptyList())

    private val json = Json { ignoreUnknownKeys = true }
    private val updates = MutableSharedFlow<Set<String>>(extraBufferCapacity = 1)
    private val storage: DynamicSSLStorage = mockk(relaxUnitFun = true) {
        coEvery { load() } returns null
    }
    private val configProvider: ConfigProvider = mockk {
        every { updates } returns this@DynamicSSLProviderImplTest.updates
        every { getObject(ConfigKey.DYNAMIC_SSL_PINNING, DynamicSSL::class.java) } returns null
        every { getFlagConfig(FlagKey.SSL_PINNING, false) } returns FlagConfig(enabled = true)
    }
    private val configDefaults: ConfigDefaults = mockk {
        every { getString(ConfigKey.DYNAMIC_SSL_PINNING.key) } returns json.encodeToString(empty)
    }
    private val scope = CoroutineScope(UnconfinedTestDispatcher())
    private val provider =
        DynamicSSLProviderImpl(storage, configProvider, configDefaults, json, scope)

    private fun remoteReturns(config: DynamicSSL?) {
        every {
            configProvider.getObject(
                ConfigKey.DYNAMIC_SSL_PINNING,
                DynamicSSL::class.java
            )
        } returns config
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun `given fresh install when no remote then uses bundled config`() {
        assertNull(provider.getCertificatePinnerSync())
    }

    @Test
    fun `given bundled pins on fresh install then pins are applied`() {
        every { configDefaults.getString(ConfigKey.DYNAMIC_SSL_PINNING.key) } returns json.encodeToString(
            pinned
        )

        assertNotNull(provider.getCertificatePinnerSync())
    }

    @Test
    fun `given newer remote when initialized then applies and saves it`() = runTest {
        remoteReturns(pinned)

        assertNotNull(provider.getCertificatePinnerSync())
        coVerify { storage.save(pinned) }
    }

    @Test
    fun `given stored newer than remote when initialized then keeps stored`() {
        coEvery { storage.load() } returns pinned
        remoteReturns(empty)

        assertNotNull(provider.getCertificatePinnerSync())
    }

    @Test
    fun `given switch turned off then pinner is null and comes back when turned on`() {
        coEvery { storage.load() } returns pinned
        every { configProvider.getFlagConfig(FlagKey.SSL_PINNING, false) } returns FlagConfig(
            enabled = false
        )

        assertNull(provider.getCertificatePinnerSync())

        every { configProvider.getFlagConfig(FlagKey.SSL_PINNING, false) } returns FlagConfig(
            enabled = true
        )

        assertNotNull(provider.getCertificatePinnerSync())
    }

    @Test
    fun `given invalid remote when initialized then keeps last good config`() {
        coEvery { storage.load() } returns pinned
        remoteReturns(pinned.copy(lastUpdatedAt = "2026-12-01T00:00:00Z", pairs = emptyList()))

        assertNotNull(provider.getCertificatePinnerSync())
    }

    @Test
    fun `given storage read fails when initialized then falls back to bundled`() {
        coEvery { storage.load() } throws IOException("broken")
        every { configDefaults.getString(ConfigKey.DYNAMIC_SSL_PINNING.key) } returns json.encodeToString(
            pinned
        )

        assertNotNull(provider.getCertificatePinnerSync())
    }

    @Test
    fun `given remote update when key changes then applies new pins without restart`() {
        assertNull(provider.getCertificatePinnerSync())

        remoteReturns(pinned)
        updates.tryEmit(setOf(ConfigKey.DYNAMIC_SSL_PINNING.key))

        assertNotNull(provider.getCertificatePinnerSync())
    }

    @Test
    fun `given remote update when other key changes then config is not reloaded`() {
        assertNull(provider.getCertificatePinnerSync())

        remoteReturns(pinned)
        updates.tryEmit(setOf(ConfigKey.FORCE_UPDATE_ANDROID.key))

        assertNull(provider.getCertificatePinnerSync())
    }
}
