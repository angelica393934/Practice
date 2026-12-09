package com.bsb.newmobile.authorization.storage

import androidx.datastore.preferences.core.booleanPreferencesKey
import com.bsb.newmobile.core.datastore.PreferenceDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoginPinStorage @Inject constructor(
    private val preferenceDataStore: PreferenceDataStore
) {
    companion object {
        val KEY_LOGIN_PIN_ACTIVE = booleanPreferencesKey("is_login_pin_active")
    }

    val isLoginPinActive: Flow<Boolean> = preferenceDataStore.observe(KEY_LOGIN_PIN_ACTIVE, false)

    suspend fun setLoginPinActive(active: Boolean) {
        preferenceDataStore.save(KEY_LOGIN_PIN_ACTIVE, active)
    }
}