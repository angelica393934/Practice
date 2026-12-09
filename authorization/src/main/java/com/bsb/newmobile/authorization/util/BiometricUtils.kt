package com.bsb.newmobile.authorization.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyInfo
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.activity.result.ActivityResultLauncher
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.bsb.newmobile.authorization.domain.model.BiometricAvailability
import com.bsb.newmobile.authorization.domain.model.BiometricLoginProof
import com.bsb.newmobile.authorization.domain.model.BiometricStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.time.OffsetDateTime
import java.util.UUID
import java.util.concurrent.Executor
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricUtils @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val BIOMETRIC_SIGNING_KEY_ALIAS = "app_biometric_signing_key_alias"
        private const val BIOMETRIC_SIGNING_KEY_CURVE = "secp256r1"
        private const val BIOMETRIC_SIGNING_ALGORITHM = "SHA256withECDSA"
        private const val BIOMETRIC_TYPE_FINGERPRINT = "FINGERPRINT"
        private const val BIOMETRIC_TYPE_FACE = "FACE"
        private const val BIOMETRIC_TYPE_IRIS = "IRIS"
        private const val BIOMETRIC_TYPE_DEFAULT = "BIOMETRIC"
    }

    // =========================================================================
    // 1. AVAILABILITY & STATUS CHECKS
    // =========================================================================

    fun checkBiometricAvailability(): BiometricAvailability {
        val biometricManager = BiometricManager.from(context)
        val strongResult = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        val weakResult = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)

        val hasFingerprint = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
        val hasFace = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_FACE)

        val isFingerprintEnrolled = hasFingerprint && (strongResult == BiometricManager.BIOMETRIC_SUCCESS)
        val isFaceEnrolled = hasFace && (weakResult == BiometricManager.BIOMETRIC_SUCCESS)

        return when {
            isFingerprintEnrolled -> BiometricAvailability.USE_FINGERPRINT
            isFaceEnrolled -> BiometricAvailability.USE_FACE
            hasFingerprint -> BiometricAvailability.USE_FINGERPRINT
            hasFace -> BiometricAvailability.USE_FACE
            else -> BiometricAvailability.NOT_AVAILABLE
        }
    }

    /** Returns the biometric type sent to the server when registering the device key. */
    fun getBiometricType(): String {
        return when (checkBiometricAvailability()) {
            BiometricAvailability.USE_FINGERPRINT -> BIOMETRIC_TYPE_FINGERPRINT
            BiometricAvailability.USE_FACE -> BIOMETRIC_TYPE_FACE
            BiometricAvailability.NOT_AVAILABLE -> {
                val hasIris = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        context.packageManager.hasSystemFeature(PackageManager.FEATURE_IRIS)
                if (hasIris) BIOMETRIC_TYPE_IRIS else BIOMETRIC_TYPE_DEFAULT
            }
        }
    }

    fun checkBiometricStatus(): BiometricStatus {
        val authenticators = getAuthenticatorsType()
        return when (BiometricManager.from(context).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NOT_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricStatus.NO_HARDWARE
            else -> BiometricStatus.UNAVAILABLE
        }
    }

    fun getAuthenticatorsType(): Int {
        return when (checkBiometricAvailability()) {
            BiometricAvailability.USE_FINGERPRINT -> BiometricManager.Authenticators.BIOMETRIC_STRONG
            BiometricAvailability.USE_FACE -> determineFaceAuthStrengthLevel()
            BiometricAvailability.NOT_AVAILABLE -> BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
    }

    private fun determineFaceAuthStrengthLevel(): Int {
        val strongCheck = BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        return if (strongCheck == BiometricManager.BIOMETRIC_SUCCESS) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
    }

    // =========================================================================
    // 2. BIOMETRIC CHANGE DETECTION (SECURITY)
    // =========================================================================

    /**
     * Returns `true` only when the device key can never sign again: biometrics were all removed,
     * a new one was enrolled, or the key is gone. Temporary failures stay `false`.
     */
    fun isSigningKeyInvalidated(): Boolean {
        if (checkBiometricStatus() == BiometricStatus.NOT_ENROLLED) return true
        return try {
            val privateKey = getSigningPrivateKey() ?: return true
            Signature.getInstance(BIOMETRIC_SIGNING_ALGORITHM).initSign(privateKey)
            false
        } catch (_: KeyPermanentlyInvalidatedException) {
            true
        } catch (_: Exception) {
            false
        }
    }

    // =========================================================================
    // 3. KEYSTORE & CRYPTOGRAPHY MANAGEMENT
    // =========================================================================

    /**
     * Generates a new ES256 key pair, replacing any previous one, and returns its
     * Base64 X.509 public key for registration with the server. The private key stays in the Keystore.
     */
    fun generateSigningPublicKey(): String? {
        return try {
            val keyPairGenerator =
                KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, KEYSTORE_PROVIDER)
            val builder =
                KeyGenParameterSpec.Builder(BIOMETRIC_SIGNING_KEY_ALIAS, KeyProperties.PURPOSE_SIGN)
                    .setAlgorithmParameterSpec(ECGenParameterSpec(BIOMETRIC_SIGNING_KEY_CURVE))
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .setInvalidatedByBiometricEnrollment(true)
                    .setUserAuthenticationRequired(getAuthenticatorsType() == BiometricManager.Authenticators.BIOMETRIC_STRONG)

            keyPairGenerator.initialize(builder.build())
            Base64.encodeToString(keyPairGenerator.generateKeyPair().public.encoded, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Returns a signature initialized with the device key, or `null` when the key is missing
     * or was invalidated by a biometric enrollment change.
     */
    fun getSigningSignature(): Signature? {
        return try {
            val privateKey = getSigningPrivateKey() ?: return null
            Signature.getInstance(BIOMETRIC_SIGNING_ALGORITHM).apply { initSign(privateKey) }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Auth-bound keys can only sign through a prompt with a CryptoObject. Reads the key itself
     * since the device's authenticators may have changed after it was generated.
     */
    fun isSigningKeyAuthBound(): Boolean {
        return try {
            val privateKey = getSigningPrivateKey() ?: return false
            KeyFactory.getInstance(privateKey.algorithm, KEYSTORE_PROVIDER)
                .getKeySpec(privateKey, KeyInfo::class.java)
                .isUserAuthenticationRequired
        } catch (_: Exception) {
            getAuthenticatorsType() == BiometricManager.Authenticators.BIOMETRIC_STRONG
        }
    }

    private fun getSigningPrivateKey(): PrivateKey? {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        return keyStore.getKey(BIOMETRIC_SIGNING_KEY_ALIAS, null) as? PrivateKey
    }

    fun createLoginProof(signature: Signature): BiometricLoginProof? {
        return try {
            // Same value HeaderInterceptor sends as X-Device-Id
            val deviceId =
                Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                    .orEmpty()
            if (deviceId.isEmpty()) return null

            val timestamp = BiometricLoginProof.formatTimestamp(OffsetDateTime.now())
            val nonce = UUID.randomUUID().toString().replace("-", "")
            signature.update(
                BiometricLoginProof.signedMessage(deviceId, timestamp, nonce).toByteArray()
            )
            BiometricLoginProof(
                timestamp = timestamp,
                nonce = nonce,
                signature = Base64.encodeToString(signature.sign(), Base64.NO_WRAP)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun deleteSigningKey() {
        try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (keyStore.containsAlias(BIOMETRIC_SIGNING_KEY_ALIAS)) {
                keyStore.deleteEntry(BIOMETRIC_SIGNING_KEY_ALIAS)
            }
        } catch (_: Exception) {
        }
    }

    // =========================================================================
    // 4. PROMPT BUILDERS & ENROLLMENT NAVIGATION
    // =========================================================================

    fun createPromptInfo(
        title: String,
        subtitle: String? = null,
        description: String? = null,
        negativeButtonText: String = "Batal"
    ): BiometricPrompt.PromptInfo {
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setAllowedAuthenticators(getAuthenticatorsType())
            .setNegativeButtonText(negativeButtonText)

        subtitle?.let { builder.setSubtitle(it) }
        description?.let { builder.setDescription(it) }

        return builder.build()
    }

    fun createBiometricPromptCallback(
        activity: FragmentActivity,
        executor: Executor,
        onSuccess: (BiometricPrompt.AuthenticationResult) -> Unit,
        onFailed: () -> Unit,
        onError: (errorCode: Int, errString: CharSequence) -> Unit
    ): BiometricPrompt {
        return BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess(result)
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onFailed()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errorCode, errString)
                }
            }
        )
    }

    fun showBiometricPrompt(
        activity: FragmentActivity,
        title: String = "Autentikasi Biometrik",
        subtitle: String? = null,
        description: String? = null,
        negativeButtonText: String = "Batal",
        cryptoObject: BiometricPrompt.CryptoObject? = null,
        onSuccess: (BiometricPrompt.AuthenticationResult) -> Unit,
        onFailed: () -> Unit = {},
        onError: (errorCode: Int, errString: CharSequence) -> Unit = { _, _ -> }
    ): BiometricPrompt {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = createBiometricPromptCallback(
            activity = activity,
            executor = executor,
            onSuccess = onSuccess,
            onFailed = onFailed,
            onError = onError
        )
        val promptInfo = createPromptInfo(
            title = title,
            subtitle = subtitle,
            description = description,
            negativeButtonText = negativeButtonText
        )
        if (cryptoObject != null) {
            prompt.authenticate(promptInfo, cryptoObject)
        } else {
            prompt.authenticate(promptInfo)
        }
        return prompt
    }

    /** Opens biometric enrollment, or the security settings where that screen doesn't exist. */
    fun navigateToEnroll(launcher: ActivityResultLauncher<Intent>) {
        val intent = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
                Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                    putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, getAuthenticatorsType())
                }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ->
                @Suppress("DEPRECATION")
                Intent(Settings.ACTION_FINGERPRINT_ENROLL)

            else -> Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
        try {
            launcher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            launcher.launch(Intent(Settings.ACTION_SECURITY_SETTINGS))
        }
    }
}
