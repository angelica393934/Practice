package com.bsb.newmobile.main

import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.security.SecurityThreat
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MainStateTest {

    @Test
    fun `given no dialog then nothing is visible`() {
        assertNull(MainState().visibleDialog)
    }

    @Test
    fun `given only connection lost then connection lost is visible`() {
        // Given
        val state = MainState(dialogs = setOf(MainDialog.CONNECTION_LOST))

        // Then
        assertEquals(MainDialog.CONNECTION_LOST, state.visibleDialog)
    }

    @Test
    fun `given session expired and connection lost then session expired covers connection lost`() {
        // Given
        val state =
            MainState(dialogs = setOf(MainDialog.CONNECTION_LOST, MainDialog.SESSION_EXPIRED))

        // Then
        assertEquals(MainDialog.SESSION_EXPIRED, state.visibleDialog)
    }

    @Test
    fun `given security threat then no dialog covers the security sheet`() {
        // Given
        val state = MainState(
            dialogs = setOf(MainDialog.SESSION_EXPIRED, MainDialog.CONNECTION_LOST),
            securityThreat = SecurityThreat.ROOTED,
        )

        // Then
        assertNull(state.visibleDialog)
    }

    @Test
    fun `given session expired then pending link is held back`() {
        // Given
        val link = listOf(mockk<AppNavKey>())
        val state = MainState(pendingDeepLink = link, dialogs = setOf(MainDialog.SESSION_EXPIRED))

        // Then
        assertNull(state.openableDeepLink)
    }

    @Test
    fun `given only connection lost then pending link can open`() {
        // Given
        val link = listOf(mockk<AppNavKey>())
        val state = MainState(pendingDeepLink = link, dialogs = setOf(MainDialog.CONNECTION_LOST))

        // Then
        assertEquals(link, state.openableDeepLink)
    }
}
