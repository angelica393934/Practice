package com.bsb.newmobile.authorization.storage

import androidx.datastore.preferences.core.booleanPreferencesKey
import com.bsb.newmobile.core.datastore.PreferenceDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricStorage @Inject constructor(
    private val preferenceDataStore: PreferenceDataStore
) {
    companion object {
        val KEY_BIOMETRIC_ACTIVE = booleanPreferencesKey("is_biometric_active")
        val KEY_SETUP_SHEET_SHOWN = booleanPreferencesKey("is_biometric_setup_sheet_shown")
    }

    val isBiometricActive: Flow<Boolean> = preferenceDataStore.observe(KEY_BIOMETRIC_ACTIVE, false)

    /** Whether the biometric/PIN setup bottom sheet has been shown once on this install. */
    val isSetupSheetShown: Flow<Boolean> = preferenceDataStore.observe(KEY_SETUP_SHEET_SHOWN, false)

    suspend fun setBiometricActive(active: Boolean) {
        preferenceDataStore.save(KEY_BIOMETRIC_ACTIVE, active)
    }

    suspend fun setSetupSheetShown(shown: Boolean) {
        preferenceDataStore.save(KEY_SETUP_SHEET_SHOWN, shown)
    }
}
