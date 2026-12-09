package com.bsb.newmobile.authorization.presentation.components

import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.FragmentActivity
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.util.BiometricUtils
import com.bsb.newmobile.core.utils.CommonUtils.findActivity
import com.bsb.newmobile.core.utils.CommonUtils.showToast

/** Reports that the device key failed at login, so biometric state can be synced right away. */
val LocalOnBiometricKeyFailed = staticCompositionLocalOf<() -> Unit> { {} }

/** Reports that too many failed attempts locked biometrics out at login. */
val LocalOnBiometricLockedOut = staticCompositionLocalOf<() -> Unit> { {} }

/**
 * Returns a callback that shows the device biometric prompt for login.
 * [onSuccess] is invoked with the signed proof only when the user authenticates; cancel and errors
 * are ignored. A toast is shown when the device key can no longer sign or biometrics are locked out.
 */
@Composable
fun rememberBiometricLoginPrompt(onSuccess: (BiometricLoginProof) -> Unit): () -> Unit {
    val context = LocalContext.current
    val biometricUtils = remember(context) { BiometricUtils(context) }
    val activity = remember(context) { context.findActivity() as? FragmentActivity }
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    val title = stringResource(R.string.title_biometric_login_prompt)
    val subtitle = stringResource(R.string.message_biometric_login_prompt)
    val negativeButtonText = stringResource(R.string.action_biometric_login_prompt_cancel)
    val unavailableMessage = stringResource(R.string.message_biometric_login_unavailable)
    val lockoutMessage = stringResource(R.string.message_biometric_login_lockout)
    val currentOnKeyFailed by rememberUpdatedState(LocalOnBiometricKeyFailed.current)
    val currentOnLockedOut by rememberUpdatedState(LocalOnBiometricLockedOut.current)

    return remember(
        activity,
        biometricUtils,
        title,
        subtitle,
        negativeButtonText,
        unavailableMessage,
        lockoutMessage
    ) {
        prompt@{
            if (activity == null) return@prompt

            val signature = biometricUtils.getSigningSignature()
            if (signature == null) {
                showToast(context, unavailableMessage)
                currentOnKeyFailed()
                return@prompt
            }

            biometricUtils.showBiometricPrompt(
                activity = activity,
                title = title,
                subtitle = subtitle,
                negativeButtonText = negativeButtonText,
                cryptoObject = if (biometricUtils.isSigningKeyAuthBound()) {
                    BiometricPrompt.CryptoObject(signature)
                } else {
                    null
                },
                onSuccess = { result ->
                    val proof = biometricUtils.createLoginProof(
                        result.cryptoObject?.signature ?: signature
                    )
                    if (proof != null) {
                        currentOnSuccess(proof)
                    } else {
                        showToast(context, unavailableMessage)
                        currentOnKeyFailed()
                    }
                },
                onError = { errorCode, _ ->
                    when (errorCode) {
                        BiometricPrompt.ERROR_LOCKOUT,
                        BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                            showToast(context, lockoutMessage)
                            currentOnLockedOut()
                        }

                        BiometricPrompt.ERROR_NO_BIOMETRICS -> {
                            showToast(context, unavailableMessage)
                            currentOnKeyFailed()
                        }
                    }
                }
            )
        }
    }
}
