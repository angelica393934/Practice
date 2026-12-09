package com.bsb.newmobile.coreui.atom.input

import com.bsb.newmobile.core.extensions.removeEmoji
import org.junit.Assert.assertEquals
import org.junit.Test

class BsbInputFieldEmojiTest {

    @Test
    fun `emoji is stripped from input string by default`() {
        val inputWithEmoji = "User😀123🎉"
        val expected = "User123"
        assertEquals(expected, inputWithEmoji.removeEmoji())
    }

    @Test
    fun `BMP emoji is stripped from input string`() {
        val inputWithBmpEmoji = "Password❤️123☕"
        val expected = "Password123"
        assertEquals(expected, inputWithBmpEmoji.removeEmoji())
    }

    @Test
    fun `normal text without emoji remains unchanged`() {
        val normalText = "StandardInputText123!@#"
        assertEquals(normalText, normalText.removeEmoji())
    }
}
