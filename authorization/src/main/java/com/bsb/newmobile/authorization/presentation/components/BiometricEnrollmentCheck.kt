package com.bsb.newmobile.authorization.presentation.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.bsb.newmobile.authorization.domain.model.BiometricStatus
import com.bsb.newmobile.authorization.util.BiometricUtils

/**
 * Returns a callback to run before starting biometric activation. [onEnrolled] is invoked when the
 * device has a biometric, including after the user adds one on the enrollment screen.
 * [onNotSupported] is invoked when the device can't use biometrics.
 */
@Composable
fun rememberBiometricEnrollmentCheck(
    onEnrolled: () -> Unit,
    onNotSupported: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    val biometricUtils = remember(context) { BiometricUtils(context) }
    val currentOnEnrolled by rememberUpdatedState(onEnrolled)
    val currentOnNotSupported by rememberUpdatedState(onNotSupported)

    // The settings screens don't report a reliable result, so the status is read again
    val enrollLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (biometricUtils.checkBiometricStatus() == BiometricStatus.AVAILABLE) {
            currentOnEnrolled()
        }
    }

    return remember(biometricUtils, enrollLauncher) {
        {
            when (biometricUtils.checkBiometricStatus()) {
                BiometricStatus.AVAILABLE -> currentOnEnrolled()
                BiometricStatus.NOT_ENROLLED -> biometricUtils.navigateToEnroll(enrollLauncher)
                BiometricStatus.NO_HARDWARE,
                BiometricStatus.UNAVAILABLE -> currentOnNotSupported()
            }
        }
    }
}
