package com.bsb.newmobile.core.database.converter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Clock

class InstantConverterTest {

    @Test
    fun `when converting epochMillis to Instant then returns correct Instant`() {
        val now = Clock.System.now()
        val millis = now.toEpochMilliseconds()
        val result = InstantConverter.fromEpochMilliseconds(millis)
        assertEquals(millis, result?.toEpochMilliseconds())
    }

    @Test
    fun `when converting null epochMillis then returns null`() {
        val result = InstantConverter.fromEpochMilliseconds(null)
        assertNull(result)
    }

    @Test
    fun `when converting Instant to epochMillis then returns correct millis`() {
        val now = Clock.System.now()
        val millis = InstantConverter.toEpochMilliseconds(now)
        assertEquals(now.toEpochMilliseconds(), millis)
    }

    @Test
    fun `when converting null Instant then returns null`() {
        val result = InstantConverter.toEpochMilliseconds(null)
        assertNull(result)
    }
}
