package com.bsb.newmobile.authorization.domain.model

enum class BiometricAvailability {
    USE_FINGERPRINT,
    USE_FACE,
    NOT_AVAILABLE;

    fun isAvailable(): Boolean = this != NOT_AVAILABLE
}
