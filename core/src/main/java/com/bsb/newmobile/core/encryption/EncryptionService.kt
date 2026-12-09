package com.bsb.newmobile.core.encryption

import javax.crypto.SecretKey

interface EncryptionService {
    fun encrypt(
        input: String,
        secretKey: SecretKey,
    ): String

    fun decrypt(
        encryptedData: String,
        secretKey: SecretKey,
    ): String
}
