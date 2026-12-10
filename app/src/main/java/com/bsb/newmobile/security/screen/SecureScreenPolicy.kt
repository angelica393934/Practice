package com.bsb.newmobile.security.screen

import com.bsb.newmobile.navigation.destination.AppNavKey
import kotlin.reflect.KClass

/**
 * Decides which destinations get FLAG_SECURE (no screenshots, no screen recording, blank in recents).
 *
 * Destinations are matched by class, so every argument of a data class destination is covered.
 */
sealed interface SecureScreenPolicy {

    fun isSecure(key: AppNavKey): Boolean

    /** Only the listed destinations are secured, every other one can be captured. */
    data class Blacklist(val securedScreens: Set<KClass<out AppNavKey>>) : SecureScreenPolicy {
        override fun isSecure(key: AppNavKey): Boolean = key::class in securedScreens
    }

    /** Every destination is secured except the listed ones, so a new screen is secure by default. */
    data class Whitelist(val capturableScreens: Set<KClass<out AppNavKey>>) : SecureScreenPolicy {
        override fun isSecure(key: AppNavKey): Boolean = key::class !in capturableScreens
    }
}
