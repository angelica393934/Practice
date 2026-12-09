package com.bsb.newmobile.core.extensions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StringExtensionTest {

    @Test
    fun `isEmoji returns true when string contains surrogate pair emojis`() {
        assertTrue("Hello 😀".isEmoji())
        assertTrue("🎉".isEmoji())
        assertTrue("🚀".isEmoji())
        assertTrue("🇮🇩".isEmoji())
    }

    @Test
    fun `isEmoji returns true when string contains BMP emojis`() {
        assertTrue("❤️".isEmoji())
        assertTrue("☕".isEmoji())
        assertTrue("⚽".isEmoji())
        assertTrue("⌚".isEmoji())
        assertTrue("⭐".isEmoji())
    }

    @Test
    fun `isEmoji returns false when string contains no emojis`() {
        assertFalse("Hello World".isEmoji())
        assertFalse("08123456789".isEmoji())
        assertFalse("user@email.com".isEmoji())
    }

    @Test
    fun `removeEmoji removes emojis and keeps normal text`() {
        assertEquals("Hello ", "Hello 😀".removeEmoji())
        assertEquals("Congrats! ", "Congrats! 🎉".removeEmoji())
        assertEquals("08123456789", "08123456789🚀".removeEmoji())
        assertEquals("Test  string", "Test ❤️ string".removeEmoji())
        assertEquals("Standard Text 123", "Standard Text 123".removeEmoji())
    }
}
