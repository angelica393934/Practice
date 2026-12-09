package com.bsb.newmobile.navigation.deeplink

import com.bsb.newmobile.navigation.FourthTestDestination
import com.bsb.newmobile.navigation.GeneralTestDestination
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.HomeMessagesTabDestination
import com.bsb.newmobile.navigation.destination.LoginDestination
import com.bsb.newmobile.navigation.destination.SplashDestination
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLinkPolicyTest {

    private val policy = DeepLinkPolicy(
        postLoginPages = setOf(HomeMessagesTabDestination::class),
        sessionAnchorPages = setOf(HomeDashboardDestination::class),
        generalPages = setOf(GeneralTestDestination::class, FourthTestDestination::class),
        splashPages = setOf(SplashDestination::class),
    )

    @Test
    fun `given post login target when isAllowed then keys below it need no classification`() {
        // Given
        val keys = listOf(HomeDashboardDestination, HomeMessagesTabDestination)

        // When
        val allowed = policy.isAllowed(keys)

        // Then
        assertTrue(allowed)
    }

    @Test
    fun `given general target above a post login key when isAllowed then link is rejected`() {
        // Given
        val keys = listOf(HomeDashboardDestination, GeneralTestDestination)

        // When
        val allowed = policy.isAllowed(keys)

        // Then
        assertFalse(allowed)
    }

    @Test
    fun `given unclassified target when isAllowed then link is rejected`() {
        // Given
        val keys = listOf(LoginDestination)

        // When
        val allowed = policy.isAllowed(keys)

        // Then
        assertFalse(allowed)
    }

    @Test
    fun `given session anchor when isAllowed then it is not a link target`() {
        // Given
        val keys = listOf(HomeDashboardDestination)

        // When
        val allowed = policy.isAllowed(keys)

        // Then
        assertFalse(allowed)
    }

    @Test
    fun `given empty keys when isAllowed then link is rejected`() {
        // When
        val allowed = policy.isAllowed(emptyList())

        // Then
        assertFalse(allowed)
    }
}
