package com.bsb.newmobile.coreui.atom.badge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BsbCountBadgeTest {

    @Test
    fun `formats badge count with cap`() {
        assertNull(formatBadgeCount(0))
        assertEquals("9", formatBadgeCount(9))
        assertEquals("9+", formatBadgeCount(10))
    }
}
