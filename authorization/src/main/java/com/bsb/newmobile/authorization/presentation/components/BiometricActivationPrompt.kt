package com.bsb.newmobile.authorization.presentation.components

import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.FragmentActivity
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.authorization.util.BiometricUtils
import com.bsb.newmobile.core.utils.CommonUtils.findActivity

/**
 * Returns a callback that shows the device biometric prompt for activation.
 * [onSuccess] is invoked when the user authenticates, [onCancel] when they close the prompt and
 * [onFailure] on any other error with a message describing it, e.g. a timeout.
 * [onDismiss] follows every outcome but success.
 */
@Composable
fun rememberBiometricActivationPrompt(
    onSuccess: () -> Unit,
    onCancel: () -> Unit,
    onFailure: (message: String) -> Unit,
    onDismiss: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    val biometricUtils = remember(context) { BiometricUtils(context) }
    val activity = remember(context) { context.findActivity() as? FragmentActivity }
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    val currentOnCancel by rememberUpdatedState(onCancel)
    val currentOnFailure by rememberUpdatedState(onFailure)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val title = stringResource(R.string.title_biometric_activation_prompt)
    val subtitle = stringResource(R.string.message_biometric_activation_prompt)
    val negativeButtonText = stringResource(R.string.action_biometric_login_prompt_cancel)
    val failedMessage = biometricActivationFailedMessage()
    val timeoutMessage = stringResource(R.string.message_biometric_activation_timeout)

    return remember(
        activity, biometricUtils, title, subtitle, negativeButtonText, failedMessage, timeoutMessage
    ) {
        {
            if (activity != null) {
                biometricUtils.showBiometricPrompt(
                    activity = activity,
                    title = title,
                    subtitle = subtitle,
                    negativeButtonText = negativeButtonText,
                    onSuccess = { currentOnSuccess() },
                    onError = { errorCode, _ ->
                        when (errorCode) {
                            BiometricPrompt.ERROR_USER_CANCELED,
                            BiometricPrompt.ERROR_NEGATIVE_BUTTON -> currentOnCancel()

                            // The system closed the prompt, e.g. the app went to the background
                            BiometricPrompt.ERROR_CANCELED -> Unit

                            BiometricPrompt.ERROR_LOCKOUT -> currentOnFailure(timeoutMessage)

                            else -> currentOnFailure(failedMessage)
                        }
                        currentOnDismiss()
                    }
                )
            } else {
                currentOnFailure(failedMessage)
                currentOnDismiss()
            }
        }
    }
}
