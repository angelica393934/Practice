package com.bsb.newmobile.main

import com.bsb.newmobile.MainCoroutineRule
import com.bsb.newmobile.security.SecurityThreat
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainMviViewModelSecurityTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private val viewModel by lazy {
        MainMviViewModel(
            mockk(relaxed = true),
            mockk(relaxed = true),
            mockk(relaxed = true),
            mockk(relaxed = true),
            mockk(relaxed = true),
            mockk(relaxed = true),
            mockk(relaxed = true),
            mockk(relaxed = true),
            mockk(relaxed = true),
        )
    }

    @Test
    fun `given no threat then security sheet is hidden`() {
        assertNull(viewModel.state.value.securityThreat)
    }

    @Test
    fun `when threat detected then security sheet shows that threat`() {
        // When
        viewModel.onIntent(MainIntent.SecurityThreatDetected(SecurityThreat.ROOTED))

        // Then
        assertEquals(SecurityThreat.ROOTED, viewModel.state.value.securityThreat)
    }

    @Test
    fun `given threat shown when another threat replayed then first threat is kept`() {
        // Given
        viewModel.onIntent(MainIntent.SecurityThreatDetected(SecurityThreat.ROOTED))

        // When
        viewModel.onIntent(MainIntent.SecurityThreatDetected(SecurityThreat.EMULATOR))

        // Then
        assertEquals(SecurityThreat.ROOTED, viewModel.state.value.securityThreat)
    }
}
