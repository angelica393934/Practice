package com.bsb.newmobile.authorization.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinUtilsTest {

    @Test
    fun `given weak pins when checked then returns true`() {
        assertTrue(isWeakPin("123456"))
        assertTrue(isWeakPin("654321"))
        assertTrue(isWeakPin("111111"))
        assertTrue(isWeakPin("000000"))
        assertTrue(isWeakPin("999999"))
        assertTrue(isWeakPin("012345"))
        assertTrue(isWeakPin("567890"))
        assertTrue(isWeakPin("543210"))
        assertTrue(isWeakPin("121212"))
        assertTrue(isWeakPin("123123"))
    }

    @Test
    fun `given strong pins when checked then returns false`() {
        assertFalse(isWeakPin("839152"))
        assertFalse(isWeakPin("592741"))
        assertFalse(isWeakPin("918273"))
        assertFalse(isWeakPin("135790"))
    }
}
