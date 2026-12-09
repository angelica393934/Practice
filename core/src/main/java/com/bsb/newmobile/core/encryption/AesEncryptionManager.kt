package com.bsb.newmobile.core.encryption

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject

private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
private const val GCM_IV_LENGTH = 12
private const val GCM_TAG_LENGTH = 128

class AesEncryptionManager @Inject constructor() : EncryptionService {

    override fun encrypt(
        input: String,
        secretKey: SecretKey,
    ): String {
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)

        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        val iv = cipher.iv
        val encryptedBytes = cipher.doFinal(
            input.toByteArray(Charsets.UTF_8)
        )

        // IV + ciphertext + authentication tag
        return Base64.encodeToString(
            iv + encryptedBytes,
            Base64.NO_WRAP
        )
    }

    override fun decrypt(
        encryptedData: String,
        secretKey: SecretKey,
    ): String {
        val decodedBytes = Base64.decode(
            encryptedData,
            Base64.NO_WRAP
        )

        require(decodedBytes.size >= GCM_IV_LENGTH + GCM_TAG_LENGTH / Byte.SIZE_BITS) {
            "Invalid encrypted data"
        }

        val iv = decodedBytes.copyOfRange(0, GCM_IV_LENGTH)
        val ciphertext = decodedBytes.copyOfRange(
            GCM_IV_LENGTH,
            decodedBytes.size
        )

        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)

        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey,
            GCMParameterSpec(GCM_TAG_LENGTH, iv)
        )

        val decryptedBytes = cipher.doFinal(ciphertext)

        return String(decryptedBytes, Charsets.UTF_8)
    }
}
