package com.bsb.newmobile.core.config.provider

import com.bsb.newmobile.core.config.key.ConfigKey
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigProviderTest {

    private val provider: ConfigProvider = mockk {
        every { getBoolean(any(), any()) } answers { callOriginal() }
    }

    private fun stringReturns(value: String) {
        every { provider.getString(ConfigKey.FORCE_UPDATE_ANDROID) } returns value
    }

    @Test
    fun `given boolean value when getBoolean then returns it over the default`() {
        stringReturns("false")
        assertFalse(provider.getBoolean(ConfigKey.FORCE_UPDATE_ANDROID, true))

        stringReturns("true")
        assertTrue(provider.getBoolean(ConfigKey.FORCE_UPDATE_ANDROID, false))
    }

    @Test
    fun `given missing or invalid value when getBoolean then returns default`() {
        stringReturns("")
        assertTrue(provider.getBoolean(ConfigKey.FORCE_UPDATE_ANDROID, true))

        stringReturns("off")
        assertTrue(provider.getBoolean(ConfigKey.FORCE_UPDATE_ANDROID, true))
    }
}
