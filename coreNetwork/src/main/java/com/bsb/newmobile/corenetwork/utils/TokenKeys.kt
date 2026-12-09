package com.bsb.newmobile.corenetwork.utils

import com.bsb.newmobile.core.encryption.EncryptedKey
import com.bsb.newmobile.core.encryption.encryptedKey

object TokenKeys {
    val AUTH_TOKEN: EncryptedKey<String> = encryptedKey("auth_token_key")
    val REFRESH_TOKEN: EncryptedKey<String> = encryptedKey("refresh_token_key")
    val ACTIVATION_TOKEN: EncryptedKey<String> = encryptedKey("activation_token_key")
}
