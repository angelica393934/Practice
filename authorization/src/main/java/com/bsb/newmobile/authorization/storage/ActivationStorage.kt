package com.bsb.newmobile.authorization.storage

import androidx.datastore.preferences.core.booleanPreferencesKey
import com.bsb.newmobile.core.datastore.PreferenceDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the device's activation progress:
 * - whether the Welcome screen has been reached (onboarding finished)
 * - whether the account is activated on this device (MPIN created successfully)
 * Never cleared by the app, so it only resets when the app data is wiped (uninstall).
 */
@Singleton
class ActivationStorage @Inject constructor(
    private val preferenceDataStore: PreferenceDataStore
) {
    companion object {
        val KEY_ACTIVATED = booleanPreferencesKey("is_activated")
        val KEY_WELCOME_REACHED = booleanPreferencesKey("is_welcome_reached")
    }

    val isActivated: Flow<Boolean> = preferenceDataStore.observe(KEY_ACTIVATED, false)

    val isWelcomeReached: Flow<Boolean> = preferenceDataStore.observe(KEY_WELCOME_REACHED, false)

    suspend fun setActivated(activated: Boolean) {
        preferenceDataStore.save(KEY_ACTIVATED, activated)
    }

    suspend fun setWelcomeReached(reached: Boolean) {
        preferenceDataStore.save(KEY_WELCOME_REACHED, reached)
    }
}
