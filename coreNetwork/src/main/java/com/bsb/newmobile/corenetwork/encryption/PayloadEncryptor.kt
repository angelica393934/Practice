package com.bsb.newmobile.corenetwork.encryption

import com.bsb.newmobile.core.exceptions.DecryptDataException
import com.bsb.newmobile.core.exceptions.EncryptDataException
import com.bsb.newmobile.corenetwork.BuildConfig
import java.math.BigInteger
import java.nio.ByteBuffer
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.interfaces.ECPrivateKey
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.ECPrivateKeySpec
import java.security.spec.ECPublicKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A sealed request envelope, ready to be sent as the raw `application/octet-stream` body,
 * plus what is needed to open the matching response.
 */
class SealedRequest(
    val envelope: ByteArray,
    val responseKey: ByteArray,
    val keyId: String,
)

/** The 32-byte AES-256 keys taken from the 64-byte HKDF output. */
class DerivedKeys(
    val requestKey: ByteArray,
    val responseKey: ByteArray,
)

/**
 * In-memory registry of the API Gateway P-256 public keys, indexed by their key ID string.
 *
 * The injected instance starts with the flavor's key from `V3_KEY_ID_<FLAVOR>` and
 * `V3_PUBLIC_KEY_<FLAVOR>` in env.properties (SPKI DER in base64, i.e. the PEM body).
 */
@Singleton
class ServerKeyRing(initialKeyId: String, initialPublicKeySpkiBase64: String) {
    private val keyMap = ConcurrentHashMap<String, ECPublicKey>()

    @Volatile
    private var activeKeyId: String? = null

    // TODO(v3-server-public-key): V3_KEY_ID_PROD / V3_PUBLIC_KEY_PROD are still blank. Until
    //  backend shares the prod key, every /v3 request on prod fails with "not configured".
    @Inject
    constructor() : this(BuildConfig.V3_KEY_ID, BuildConfig.V3_PUBLIC_KEY)

    init {
        if (initialKeyId.isNotBlank() && initialPublicKeySpkiBase64.isNotBlank()) {
            registerServerPublicKey(initialKeyId, CryptoUtils.parseSpkiEcPublicKey(initialPublicKeySpkiBase64))
        }
    }

    /** Registers [publicKey] under [keyId] and, by default, makes it the key new requests use. */
    fun registerServerPublicKey(keyId: String, publicKey: ECPublicKey, makeActive: Boolean = true) {
        CryptoUtils.validateKeyId(keyId)
        keyMap[keyId] = publicKey
        if (makeActive) activeKeyId = keyId
    }

    fun registerServerPublicKey(keyId: String, uncompressedBytes: ByteArray, makeActive: Boolean = true) {
        registerServerPublicKey(keyId, CryptoUtils.parseUncompressedEcPublicKey(uncompressedBytes), makeActive)
    }

    /** The key ID new requests are sealed with. */
    fun activeKeyId(): String = activeKeyId
        ?: throw IllegalStateException("API Gateway /v3 server public key is not configured")

    fun getServerPublicKey(keyId: String): ECPublicKey {
        return keyMap[keyId]
            ?: throw IllegalArgumentException("Server public key not found for key ID: $keyId")
    }
}

/**
 * ECIES hybrid payload encryption for the API Gateway `/v3` routes:
 * ECDH P-256 + HKDF-SHA256 + AES-256-GCM.
 *
 * Request envelope (raw bytes):
 * `0x03 | len(keyID) (1B) | keyID (1-64B) | ephemeralPub (65B) | nonce (12B) | ciphertext | tag (16B)`
 *
 * Response envelope (raw bytes):
 * `0x03 | nonce (12B) | ciphertext | tag (16B)`
 */
@Singleton
class PayloadEncryptor @Inject constructor(
    private val serverKeyRing: ServerKeyRing,
) {
    private val random = SecureRandom()

    fun encryptRequest(
        body: ByteArray,
        method: String,
        path: String,
        timestamp: String,
        deviceId: String,
        keyId: String? = null,
        overrideEphemeralKeyPair: KeyPair? = null,
        overrideNonce: ByteArray? = null,
    ): SealedRequest {
        try {
            val resolvedKeyId = keyId ?: serverKeyRing.activeKeyId()
            val keyIdBytes = CryptoUtils.validateKeyId(resolvedKeyId)
            val serverPublicKey = serverKeyRing.getServerPublicKey(resolvedKeyId)

            val ephemeralKeyPair = overrideEphemeralKeyPair ?: CryptoUtils.generateP256KeyPair()
            val ephemeralPubBytes = CryptoUtils.toUncompressedEcPoint(ephemeralKeyPair.public as ECPublicKey)

            val nonce = overrideNonce ?: ByteArray(NONCE_SIZE_BYTES).apply { random.nextBytes(this) }
            require(nonce.size == NONCE_SIZE_BYTES) { "Nonce must be $NONCE_SIZE_BYTES bytes" }

            val sharedSecret = CryptoUtils.computeEcdhSharedSecret(ephemeralKeyPair.private, serverPublicKey)
            val derivedKeys = try {
                CryptoUtils.deriveKeys(sharedSecret, nonce, keyIdBytes, ephemeralPubBytes)
            } finally {
                sharedSecret.fill(0)
            }

            val aad = CryptoUtils.buildRequestAad(keyIdBytes, method, path, timestamp, deviceId)
            val ciphertextAndTag = try {
                CryptoUtils.aesGcmEncrypt(derivedKeys.requestKey, nonce, body, aad)
            } finally {
                derivedKeys.requestKey.fill(0)
            }

            val envelope = ByteBuffer
                .allocate(1 + 1 + keyIdBytes.size + EPHEMERAL_PUB_KEY_SIZE_BYTES + NONCE_SIZE_BYTES + ciphertextAndTag.size)
                .put(VERSION)
                .put(keyIdBytes.size.toByte())
                .put(keyIdBytes)
                .put(ephemeralPubBytes)
                .put(nonce)
                .put(ciphertextAndTag)
                .array()

            return SealedRequest(
                envelope = envelope,
                responseKey = derivedKeys.responseKey,
                keyId = resolvedKeyId,
            )
        } catch (e: Exception) {
            throw EncryptDataException(e, e.message)
        }
    }

    /** Opens a response envelope. [responseKey] is zeroed afterwards whether it succeeds or not. */
    fun decryptResponse(
        envelope: ByteArray,
        responseKey: ByteArray,
        keyId: String,
        httpStatus: Int,
        path: String,
        timestamp: String,
        deviceId: String,
    ): ByteArray {
        try {
            require(envelope.size >= 1 + NONCE_SIZE_BYTES + TAG_SIZE_BYTES) {
                "Response payload too short to contain version, nonce and GCM tag"
            }
            require(envelope[0] == VERSION) {
                "Unsupported response envelope version: 0x%02x".format(envelope[0])
            }

            val nonce = envelope.copyOfRange(1, 1 + NONCE_SIZE_BYTES)
            val ciphertextAndTag = envelope.copyOfRange(1 + NONCE_SIZE_BYTES, envelope.size)
            val keyIdBytes = CryptoUtils.validateKeyId(keyId)
            val aad = CryptoUtils.buildResponseAad(keyIdBytes, httpStatus, path, timestamp, deviceId)

            return CryptoUtils.aesGcmDecrypt(responseKey, nonce, ciphertextAndTag, aad)
        } catch (e: Exception) {
            throw DecryptDataException(e, e.message)
        } finally {
            responseKey.fill(0)
        }
    }

    companion object {
        const val VERSION: Byte = 0x03
        const val NONCE_SIZE_BYTES = 12
        const val TAG_SIZE_BYTES = 16
        const val EPHEMERAL_PUB_KEY_SIZE_BYTES = 65
        const val MAX_KEY_ID_BYTES = 64
        const val AES_KEY_SIZE_BYTES = 32

        /** HKDF info prefix; the full info is `"bsb-v3-payload\u0000" + keyID + ephemeralPub`. */
        const val HKDF_INFO_PREFIX = "bsb-v3-payload\u0000"
    }
}

/**
 * Low-level cryptographic utilities for P-256, ECDH, HKDF, AES-256-GCM and the v3 AAD layout.
 */
object CryptoUtils {
    private val p256Params: ECParameterSpec by lazy {
        (generateP256KeyPair().public as ECPublicKey).params
    }

    fun generateP256KeyPair(): KeyPair {
        val kpg = KeyPairGenerator.getInstance("EC")
        kpg.initialize(ECGenParameterSpec("secp256r1"))
        return kpg.generateKeyPair()
    }

    fun parseUncompressedEcPublicKey(bytes: ByteArray): ECPublicKey {
        require(bytes.size == 65 && bytes[0] == 0x04.toByte()) {
            "Invalid uncompressed EC public key format. Must be 65 bytes starting with 0x04"
        }
        val x = BigInteger(1, bytes.copyOfRange(1, 33))
        val y = BigInteger(1, bytes.copyOfRange(33, 65))
        val spec = ECPublicKeySpec(ECPoint(x, y), p256Params)
        return KeyFactory.getInstance("EC").generatePublic(spec) as ECPublicKey
    }

    /**
     * Parses a P-256 public key from SPKI DER in base64 (the body of a `BEGIN PUBLIC KEY` PEM;
     * PEM armor and whitespace are ignored).
     */
    fun parseSpkiEcPublicKey(spkiBase64: String): ECPublicKey {
        val body = spkiBase64
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .filterNot { it.isWhitespace() }
        val der = Base64.getDecoder().decode(body)
        val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(der)) as ECPublicKey
        require(key.params.curve.field.fieldSize == 256) { "Server public key must be on P-256" }
        // Re-parse with the P-256 parameters so the point is validated on that curve
        return parseUncompressedEcPublicKey(toUncompressedEcPoint(key))
    }

    fun parseEcPrivateKeyFromScalar(scalarBytes: ByteArray): ECPrivateKey {
        val spec = ECPrivateKeySpec(BigInteger(1, scalarBytes), p256Params)
        return KeyFactory.getInstance("EC").generatePrivate(spec) as ECPrivateKey
    }

    fun toUncompressedEcPoint(publicKey: ECPublicKey): ByteArray {
        val point = publicKey.w
        val xBytes = point.affineX.toByteArray().trimToLength(32)
        val yBytes = point.affineY.toByteArray().trimToLength(32)

        val result = ByteArray(65)
        result[0] = 0x04
        System.arraycopy(xBytes, 0, result, 1, 32)
        System.arraycopy(yBytes, 0, result, 33, 32)
        return result
    }

    fun computeEcdhSharedSecret(privateKey: PrivateKey, publicKey: PublicKey): ByteArray {
        val keyAgreement = KeyAgreement.getInstance("ECDH")
        keyAgreement.init(privateKey)
        keyAgreement.doPhase(publicKey, true)
        return keyAgreement.generateSecret()
    }

    /** Returns the UTF-8 bytes of [keyId], checking they are 1-64 bytes long. */
    fun validateKeyId(keyId: String): ByteArray {
        val bytes = keyId.toByteArray(Charsets.UTF_8)
        require(bytes.size in 1..PayloadEncryptor.MAX_KEY_ID_BYTES) {
            "Key ID must be 1-${PayloadEncryptor.MAX_KEY_ID_BYTES} bytes, was ${bytes.size}"
        }
        return bytes
    }

    /**
     * HKDF-SHA256 with `salt = reqNonce (12B)` and
     * `info = "bsb-v3-payload\x00" + keyID + ephemeralPub`, producing 64 bytes:
     * the first 32 are the request key, the last 32 the response key.
     */
    fun deriveKeys(
        sharedSecret: ByteArray,
        requestNonce: ByteArray,
        keyIdBytes: ByteArray,
        ephemeralPubBytes: ByteArray,
    ): DerivedKeys {
        val info = PayloadEncryptor.HKDF_INFO_PREFIX.toByteArray(Charsets.UTF_8) + keyIdBytes + ephemeralPubBytes
        val okm = hkdfSha256(
            ikm = sharedSecret,
            salt = requestNonce,
            info = info,
            length = PayloadEncryptor.AES_KEY_SIZE_BYTES * 2,
        )
        return try {
            DerivedKeys(
                requestKey = okm.copyOfRange(0, PayloadEncryptor.AES_KEY_SIZE_BYTES),
                responseKey = okm.copyOfRange(PayloadEncryptor.AES_KEY_SIZE_BYTES, okm.size),
            )
        } finally {
            okm.fill(0)
        }
    }

    fun hkdfSha256(
        ikm: ByteArray,
        salt: ByteArray,
        info: ByteArray,
        length: Int,
    ): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(if (salt.isEmpty()) ByteArray(32) else salt, "HmacSHA256"))
        val prk = mac.doFinal(ikm)

        val prkKey = SecretKeySpec(prk, "HmacSHA256")
        var t = ByteArray(0)
        val okm = ByteArray(length)
        var generated = 0
        var i = 1
        while (generated < length) {
            mac.init(prkKey)
            mac.update(t)
            mac.update(info)
            mac.update(i.toByte())
            t = mac.doFinal()
            val bytesToCopy = minOf(t.size, length - generated)
            System.arraycopy(t, 0, okm, generated, bytesToCopy)
            generated += bytesToCopy
            i++
        }
        prk.fill(0)
        return okm
    }

    /**
     * `0x03 || len(keyID) || keyID || METHOD + "\n" + path + "\n" + timestamp + "\n" + deviceID`
     */
    fun buildRequestAad(
        keyIdBytes: ByteArray,
        method: String,
        path: String,
        timestamp: String,
        deviceId: String,
    ): ByteArray {
        val text = "${method.uppercase()}\n$path\n$timestamp\n$deviceId".toByteArray(Charsets.UTF_8)
        return keyIdHeader(keyIdBytes) + text
    }

    /**
     * `0x03 || len(keyID) || keyID || uint16_be(httpStatus) || "\n" + path + "\n" + timestamp + "\n" + deviceID`
     */
    fun buildResponseAad(
        keyIdBytes: ByteArray,
        httpStatus: Int,
        path: String,
        timestamp: String,
        deviceId: String,
    ): ByteArray {
        require(httpStatus in 0..0xFFFF) { "HTTP status out of uint16 range: $httpStatus" }
        val status = byteArrayOf((httpStatus ushr 8).toByte(), httpStatus.toByte())
        val text = "\n$path\n$timestamp\n$deviceId".toByteArray(Charsets.UTF_8)
        return keyIdHeader(keyIdBytes) + status + text
    }

    private fun keyIdHeader(keyIdBytes: ByteArray): ByteArray =
        byteArrayOf(PayloadEncryptor.VERSION, keyIdBytes.size.toByte()) + keyIdBytes

    fun aesGcmEncrypt(
        key: ByteArray,
        nonce: ByteArray,
        plainText: ByteArray,
        aad: ByteArray,
    ): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
        cipher.updateAAD(aad)
        return cipher.doFinal(plainText)
    }

    fun aesGcmDecrypt(
        key: ByteArray,
        nonce: ByteArray,
        ciphertextAndTag: ByteArray,
        aad: ByteArray,
    ): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
        cipher.updateAAD(aad)
        return cipher.doFinal(ciphertextAndTag)
    }

    fun hexToBytes(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "Hex string must have an even length" }
        return ByteArray(hex.length / 2) { i ->
            ((Character.digit(hex[i * 2], 16) shl 4) + Character.digit(hex[i * 2 + 1], 16)).toByte()
        }
    }

    fun bytesToHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun ByteArray.trimToLength(targetLength: Int): ByteArray {
        return when {
            size == targetLength -> this
            size > targetLength -> copyOfRange(size - targetLength, size)
            else -> ByteArray(targetLength - size) + this
        }
    }
}
