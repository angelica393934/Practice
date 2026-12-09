package com.bsb.newmobile.authorization.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateMpinRequest(
    @SerialName("mpin")
    val mpin: String,
    @SerialName("deviceKey")
    val deviceKey: DeviceKeyRequest
)

@Serializable
data class DeviceKeyRequest(
    @SerialName("publicKey")
    val publicKey: String,
    @SerialName("keyAlgorithm")
    val keyAlgorithm: String
) {
    companion object {
        // TODO: Replace the hardcoded device key with the device-generated public key and its algorithm
        private const val DEFAULT_PUBLIC_KEY =
            "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE+J6OsLmV7wuUrzYJf4ok0kMBdfg7mNM3lajGvMbrCJXZADZ1aFqvqDQ2dhac8uTW7TXTCa4VMnwOp+2JWCcnwQ=="
        private const val DEFAULT_KEY_ALGORITHM = "ES256"

        val Default = DeviceKeyRequest(
            publicKey = DEFAULT_PUBLIC_KEY,
            keyAlgorithm = DEFAULT_KEY_ALGORITHM
        )
    }
}
