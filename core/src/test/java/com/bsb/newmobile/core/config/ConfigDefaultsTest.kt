package com.bsb.newmobile.core.config

import com.bsb.newmobile.core.utils.JsonLoader
import io.mockk.every
import io.mockk.mockk
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ConfigDefaultsTest {

    private val jsonLoader: JsonLoader = mockk {
        every { loadJsonFromAssets(any()) } returns """
            {"cfg_version": 1, "flag_ssl_pinning": "false", "cfg_object": {"pairs": []}}
        """.trimIndent()
    }
    private val defaults = ConfigDefaults(jsonLoader, Json)

    @Test
    fun `given primitive values when getString then returns raw content`() {
        assertEquals("1", defaults.getString("cfg_version"))
        assertEquals("false", defaults.getString("flag_ssl_pinning"))
    }

    @Test
    fun `given object value when getString then returns JSON string`() {
        assertEquals("""{"pairs":[]}""", defaults.getString("cfg_object"))
    }

    @Test
    fun `given unknown key when getString then returns empty`() {
        assertEquals("", defaults.getString("missing"))
    }

    @Test
    fun `given unreadable file when getString then returns empty`() {
        every { jsonLoader.loadJsonFromAssets(any()) } throws IOException("missing")

        assertEquals("", defaults.getString("cfg_version"))
    }
}
