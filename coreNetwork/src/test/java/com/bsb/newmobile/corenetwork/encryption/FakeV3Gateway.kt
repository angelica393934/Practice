package com.bsb.newmobile.corenetwork.encryption

import java.nio.ByteBuffer
import java.security.KeyPair

/**
 * Plays the API Gateway side of the /v3 payload encryption in tests: opens request envelopes
 * with the server private key and seals responses with the derived response key.
 */
internal class FakeV3Gateway(
    val keyId: String = "test-key-1",
    val serverKeyPair: KeyPair = CryptoUtils.generateP256KeyPair(),
) {
    val serverPublicKeyBytes: ByteArray =
        CryptoUtils.toUncompressedEcPoint(serverKeyPair.public as java.security.interfaces.ECPublicKey)

    class OpenedRequest(
        val keyId: String,
        val ephemeralPub: ByteArray,
        val nonce: ByteArray,
        val plainBody: ByteArray,
        val requestKey: ByteArray,
        val responseKey: ByteArray,
    )

    fun register(keyRing: ServerKeyRing) {
        keyRing.registerServerPublicKey(keyId, serverPublicKeyBytes)
    }

    fun openRequest(
        envelope: ByteArray,
        method: String,
        path: String,
        timestamp: String,
        deviceId: String,
    ): OpenedRequest {
        val buffer = ByteBuffer.wrap(envelope)
        check(buffer.get() == PayloadEncryptor.VERSION) { "Unexpected version byte" }
        val keyIdBytes = ByteArray(buffer.get().toInt() and 0xFF).also { buffer.get(it) }
        val ephemeralPub = ByteArray(PayloadEncryptor.EPHEMERAL_PUB_KEY_SIZE_BYTES).also { buffer.get(it) }
        val nonce = ByteArray(PayloadEncryptor.NONCE_SIZE_BYTES).also { buffer.get(it) }
        val ciphertextAndTag = ByteArray(buffer.remaining()).also { buffer.get(it) }

        val sharedSecret = CryptoUtils.computeEcdhSharedSecret(
            serverKeyPair.private,
            CryptoUtils.parseUncompressedEcPublicKey(ephemeralPub),
        )
        val keys = CryptoUtils.deriveKeys(sharedSecret, nonce, keyIdBytes, ephemeralPub)
        val aad = CryptoUtils.buildRequestAad(keyIdBytes, method, path, timestamp, deviceId)
        val plain = CryptoUtils.aesGcmDecrypt(keys.requestKey, nonce, ciphertextAndTag, aad)

        return OpenedRequest(
            keyId = String(keyIdBytes, Charsets.UTF_8),
            ephemeralPub = ephemeralPub,
            nonce = nonce,
            plainBody = plain,
            requestKey = keys.requestKey,
            responseKey = keys.responseKey,
        )
    }

    fun sealResponse(
        responseKey: ByteArray,
        httpStatus: Int,
        path: String,
        timestamp: String,
        deviceId: String,
        plainBody: ByteArray,
        nonce: ByteArray = CryptoUtils.hexToBytes("11223344556677889900aabb"),
    ): ByteArray {
        val aad = CryptoUtils.buildResponseAad(
            keyIdBytes = keyId.toByteArray(Charsets.UTF_8),
            httpStatus = httpStatus,
            path = path,
            timestamp = timestamp,
            deviceId = deviceId,
        )
        return byteArrayOf(PayloadEncryptor.VERSION) + nonce +
            CryptoUtils.aesGcmEncrypt(responseKey, nonce, plainBody, aad)
    }
}
