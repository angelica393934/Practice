package com.bsb.newmobile.core.config.provider

import com.bsb.newmobile.core.config.ActivationState
import com.bsb.newmobile.core.config.ConfigDefaults
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.key.FlagKey
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue
import io.mockk.CapturingSlot
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseConfigProviderTest {

    private val remoteConfig: FirebaseRemoteConfig = mockk(relaxed = true)
    private val defaults: ConfigDefaults = mockk {
        every { getString(any()) } returns ""
    }
    private val provider = FirebaseConfigProvider(remoteConfig, Json, defaults)

    private fun remoteValue(
        key: String,
        value: String,
        source: Int = FirebaseRemoteConfig.VALUE_SOURCE_REMOTE
    ) {
        every { remoteConfig.getValue(key) } returns mockk<FirebaseRemoteConfigValue> {
            every { this@mockk.source } returns source
            every { asString() } returns value
        }
    }

    @Test
    fun `given no remote value when getString then returns bundled default`() {
        remoteValue(ConfigKey.CONFIG_VERSION.key, "", FirebaseRemoteConfig.VALUE_SOURCE_STATIC)
        every { defaults.getString(ConfigKey.CONFIG_VERSION.key) } returns "1"

        assertEquals(1, provider.getConfigVersion())
    }

    @Test
    fun `given remote value when getString then it wins over the default`() {
        remoteValue(ConfigKey.CONFIG_VERSION.key, "2")
        every { defaults.getString(ConfigKey.CONFIG_VERSION.key) } returns "1"

        assertEquals(2, provider.getConfigVersion())
    }

    @Test
    fun `given plain true flag when getFlagConfig then enabled and active`() {
        remoteValue(FlagKey.SSL_PINNING.key, "true")

        val config = provider.getFlagConfig(FlagKey.SSL_PINNING, false)

        assertTrue(config.enabled)
        assertEquals(ActivationState.ACTIVE, config.configDetail.state)
    }

    @Test
    fun `given plain false flag when getFlagConfig then disabled over the default`() {
        remoteValue(FlagKey.SSL_PINNING.key, "false")

        assertFalse(provider.getFlagConfig(FlagKey.SSL_PINNING, true).enabled)
    }

    @Test
    fun `given json flag when getFlagConfig then still parses FlagConfig`() {
        remoteValue(
            FlagKey.SSL_PINNING.key,
            """{"enabled":true,"configDetail":{"state":"MAINTENANCE"}}"""
        )

        assertEquals(
            ActivationState.MAINTENANCE,
            provider.getFlagConfig(FlagKey.SSL_PINNING, false).configDetail.state
        )
    }

    @Test
    fun `given config fetched before when awaitInitialFetch then returns without waiting`() =
        runTest {
            every { remoteConfig.info.fetchTimeMillis } returns 1L

            FirebaseConfigProvider(remoteConfig, Json, defaults).awaitInitialFetch(5000L)

            assertEquals(0L, testScheduler.currentTime)
        }

    @Test
    fun `given fresh install when fetch finishes then stops waiting`() = runTest {
        val listener = freshInstallFetch()
        val freshProvider = FirebaseConfigProvider(remoteConfig, Json, defaults)
        listener.captured.onSuccess(false)

        freshProvider.awaitInitialFetch(5000L)

        assertEquals(0L, testScheduler.currentTime)
    }

    @Test
    fun `given fresh install when fetch never finishes then gives up at the timeout`() = runTest {
        freshInstallFetch()

        FirebaseConfigProvider(remoteConfig, Json, defaults).awaitInitialFetch(5000L)

        assertEquals(5000L, testScheduler.currentTime)
    }

    private fun freshInstallFetch(): CapturingSlot<OnSuccessListener<Boolean>> {
        val listener = slot<OnSuccessListener<Boolean>>()
        val task: Task<Boolean> = mockk {
            every { addOnSuccessListener(capture(listener)) } returns this@mockk
            every { addOnFailureListener(any()) } returns this@mockk
        }
        every { remoteConfig.info.fetchTimeMillis } returns -1L
        every { remoteConfig.fetchAndActivate() } returns task
        return listener
    }
}
