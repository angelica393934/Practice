package com.bsb.newmobile.core.callguard

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoipManager @Inject constructor() {
    private val _isVoipActive = MutableStateFlow(false)
    val isVoipActive: StateFlow<Boolean> = _isVoipActive.asStateFlow()

    fun setVoipActive(isActive: Boolean) {
        _isVoipActive.update { isActive }
    }
}
