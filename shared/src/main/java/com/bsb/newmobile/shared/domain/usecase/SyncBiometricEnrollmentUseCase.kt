package com.bsb.newmobile.shared.domain.usecase

interface SyncBiometricEnrollmentUseCase {
    suspend operator fun invoke(forceDisable: Boolean = false): Boolean
}
