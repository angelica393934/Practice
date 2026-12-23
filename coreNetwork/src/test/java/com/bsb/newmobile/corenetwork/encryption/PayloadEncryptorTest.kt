package com.bsb.newmobile.corenetwork.encryption

import com.bsb.newmobile.core.exceptions.DecryptDataException
import com.bsb.newmobile.core.exceptions.EncryptDataException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.security.KeyPair
import java.security.interfaces.ECPublicKey

class PayloadEncryptorTest {

    private lateinit var serverKeyRing: ServerKeyRing
    private lateinit var payloadEncryptor: PayloadEncryptor
    private lateinit var gateway: FakeV3Gateway

    @Before
    fun setUp() {
        serverKeyRing = ServerKeyRing("", "")
        payloadEncryptor = PayloadEncryptor(serverKeyRing)
        gateway = FakeV3Gateway(keyId = KEY_ID)
        gateway.register(serverKeyRing)
    }

    @Test
    fun `hkdfSha256 matches RFC 5869 test case 1`() {
        // Given
        val ikm = ByteArray(22) { 0x0b }
        val salt = CryptoUtils.hexToBytes("000102030405060708090a0b0c")
        val info = CryptoUtils.hexToBytes("f0f1f2f3f4f5f6f7f8f9")

        // When
        val okm = CryptoUtils.hkdfSha256(ikm, salt, info, 42)

        // Then
        assertEquals(
            "3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf34007208d5b887185865",
            CryptoUtils.bytesToHex(okm),
        )
    }

    @Test
    fun `deriveKeys uses nonce as salt and splits 64 byte output into request and response key`() {
        // Given
        val sharedSecret = ByteArray(32) { it.toByte() }
        val nonce = CryptoUtils.hexToBytes(NONCE_HEX)
        val keyIdBytes = KEY_ID.toByteArray(Charsets.UTF_8)
        val ephemeralPub = ByteArray(65) { (it + 1).toByte() }
        val expectedInfo = "bsb-v3-payload".toByteArray(Charsets.UTF_8) + byteArrayOf(0) + keyIdBytes + ephemeralPub
        val expectedOkm = CryptoUtils.hkdfSha256(sharedSecret, nonce, expectedInfo, 64)

        // When
        val keys = CryptoUtils.deriveKeys(sharedSecret, nonce, keyIdBytes, ephemeralPub)

        // Then
        assertArrayEquals(expectedOkm.copyOfRange(0, 32), keys.requestKey)
        assertArrayEquals(expectedOkm.copyOfRange(32, 64), keys.responseKey)
    }

    @Test
    fun `buildRequestAad follows v3 layout`() {
        // When
        val aad = CryptoUtils.buildRequestAad(
            keyIdBytes = "k1".toByteArray(Charsets.UTF_8),
            method = "post",
            path = "/v3/auth/login",
            timestamp = TIMESTAMP,
            deviceId = DEVICE_ID,
        )

        // Then
        val expected = byteArrayOf(0x03, 2) + "k1".toByteArray() +
            "POST\n/v3/auth/login\n$TIMESTAMP\n$DEVICE_ID".toByteArray()
        assertArrayEquals(expected, aad)
    }

    @Test
    fun `buildResponseAad follows v3 layout with big endian uint16 status`() {
        // When
        val aad = CryptoUtils.buildResponseAad(
            keyIdBytes = "k1".toByteArray(Charsets.UTF_8),
            httpStatus = 401,
            path = "/v3/auth/login",
            timestamp = TIMESTAMP,
            deviceId = DEVICE_ID,
        )

        // Then
        val expected = byteArrayOf(0x03, 2) + "k1".toByteArray() + byteArrayOf(0x01, 0x91.toByte()) +
            "\n/v3/auth/login\n$TIMESTAMP\n$DEVICE_ID".toByteArray()
        assertArrayEquals(expected, aad)
    }

    @Test
    fun `encryptRequest builds v3 envelope with length prefixed key id`() {
        // Given
        val ephemeral = CryptoUtils.generateP256KeyPair()
        val nonce = CryptoUtils.hexToBytes(NONCE_HEX)

        // When
        val sealed = payloadEncryptor.encryptRequest(
            body = LOGIN_BODY,
            method = "POST",
            path = LOGIN_PATH,
            timestamp = TIMESTAMP,
            deviceId = DEVICE_ID,
            overrideEphemeralKeyPair = ephemeral,
            overrideNonce = nonce,
        )

        // Then
        val envelope = sealed.envelope
        val keyIdLength = KEY_ID.length
        assertEquals(1 + 1 + keyIdLength + 65 + 12 + LOGIN_BODY.size + 16, envelope.size)
        assertEquals(0x03.toByte(), envelope[0])
        assertEquals(keyIdLength.toByte(), envelope[1])
        assertEquals(KEY_ID, String(envelope.copyOfRange(2, 2 + keyIdLength), Charsets.UTF_8))
        assertArrayEquals(
            CryptoUtils.toUncompressedEcPoint(ephemeral.public as ECPublicKey),
            envelope.copyOfRange(2 + keyIdLength, 2 + keyIdLength + 65),
        )
        assertArrayEquals(nonce, envelope.copyOfRange(2 + keyIdLength + 65, 2 + keyIdLength + 77))
        assertEquals(KEY_ID, sealed.keyId)
    }

    @Test
    fun `gateway opens sealed request and client opens sealed response`() {
        // Given
        val sealed = payloadEncryptor.encryptRequest(
            body = LOGIN_BODY,
            method = "POST",
            path = LOGIN_PATH,
            timestamp = TIMESTAMP,
            deviceId = DEVICE_ID,
        )

        // When
        val opened = gateway.openRequest(sealed.envelope, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        val responseEnvelope = gateway.sealResponse(
            opened.responseKey, 200, LOGIN_PATH, TIMESTAMP, DEVICE_ID, RESPONSE_JSON.toByteArray(),
        )
        val plain = payloadEncryptor.decryptResponse(
            envelope = responseEnvelope,
            responseKey = sealed.responseKey,
            keyId = sealed.keyId,
            httpStatus = 200,
            path = LOGIN_PATH,
            timestamp = TIMESTAMP,
            deviceId = DEVICE_ID,
        )

        // Then
        assertArrayEquals(LOGIN_BODY, opened.plainBody)
        assertEquals(RESPONSE_JSON, String(plain, Charsets.UTF_8))
    }

    @Test
    fun `empty body is still sealed`() {
        // When
        val sealed = payloadEncryptor.encryptRequest(
            body = ByteArray(0),
            method = "POST",
            path = "/v3/auth/sessions/anonymous",
            timestamp = TIMESTAMP,
            deviceId = DEVICE_ID,
        )

        // Then
        assertEquals(1 + 1 + KEY_ID.length + 65 + 12 + 16, sealed.envelope.size)
        val opened = gateway.openRequest(
            sealed.envelope, "POST", "/v3/auth/sessions/anonymous", TIMESTAMP, DEVICE_ID,
        )
        assertEquals(0, opened.plainBody.size)
    }

    @Test
    fun `decryptResponse zeroes the response key`() {
        // Given
        val sealed = sealLogin()
        val opened = gateway.openRequest(sealed.envelope, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        val responseEnvelope = gateway.sealResponse(
            opened.responseKey, 200, LOGIN_PATH, TIMESTAMP, DEVICE_ID, RESPONSE_JSON.toByteArray(),
        )

        // When
        decryptLogin(sealed, responseEnvelope)

        // Then
        assertTrue(sealed.responseKey.all { it == 0.toByte() })
    }

    @Test
    fun `response sealed for another http status fails`() = assertResponseRejected(httpStatus = 400)

    @Test
    fun `response sealed for another path fails`() = assertResponseRejected(path = "/v3/transfers")

    @Test
    fun `response sealed for another timestamp fails`() =
        assertResponseRejected(timestamp = "2026-11-10T06:35:00.000Z")

    @Test
    fun `response sealed for another device fails`() = assertResponseRejected(deviceId = "other-device")

    @Test
    fun `response with wrong version byte fails`() {
        // Given
        val sealed = sealLogin()
        val opened = gateway.openRequest(sealed.envelope, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        val responseEnvelope = gateway.sealResponse(
            opened.responseKey, 200, LOGIN_PATH, TIMESTAMP, DEVICE_ID, RESPONSE_JSON.toByteArray(),
        ).also { it[0] = 0x01 }

        // When / Then
        assertThrows(DecryptDataException::class.java) { decryptLogin(sealed, responseEnvelope) }
    }

    @Test
    fun `bit flipped response ciphertext fails GCM tag check`() {
        // Given
        val sealed = sealLogin()
        val opened = gateway.openRequest(sealed.envelope, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        val responseEnvelope = gateway.sealResponse(
            opened.responseKey, 200, LOGIN_PATH, TIMESTAMP, DEVICE_ID, RESPONSE_JSON.toByteArray(),
        ).also { it[20] = (it[20].toInt() xor 0x01).toByte() }

        // When / Then
        assertThrows(DecryptDataException::class.java) { decryptLogin(sealed, responseEnvelope) }
    }

    @Test
    fun `response sealed with request key fails`() {
        // Given
        val sealed = sealLogin()
        val opened = gateway.openRequest(sealed.envelope, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        val responseEnvelope = gateway.sealResponse(
            opened.requestKey, 200, LOGIN_PATH, TIMESTAMP, DEVICE_ID, RESPONSE_JSON.toByteArray(),
        )

        // When / Then
        assertThrows(DecryptDataException::class.java) { decryptLogin(sealed, responseEnvelope) }
    }

    @Test
    fun `encryptRequest fails when no server key is configured`() {
        // Given
        val encryptor = PayloadEncryptor(ServerKeyRing("", ""))

        // When / Then
        assertThrows(EncryptDataException::class.java) {
            encryptor.encryptRequest(LOGIN_BODY, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        }
    }

    @Test
    fun `parseSpkiEcPublicKey reads the dev gateway SPKI key into its raw P-256 point`() {
        // When
        val key = CryptoUtils.parseSpkiEcPublicKey(DEV_GATEWAY_SPKI_PEM)

        // Then
        assertEquals(DEV_GATEWAY_RAW_HEX, CryptoUtils.bytesToHex(CryptoUtils.toUncompressedEcPoint(key)))
    }

    @Test
    fun `key ring built with a key id and SPKI key makes it the active key`() {
        // Given
        val keyRing = ServerKeyRing(DEV_GATEWAY_KEY_ID, DEV_GATEWAY_SPKI_PEM)

        // When
        val sealed = PayloadEncryptor(keyRing).encryptRequest(LOGIN_BODY, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)

        // Then
        assertEquals(DEV_GATEWAY_KEY_ID, keyRing.activeKeyId())
        assertEquals(DEV_GATEWAY_KEY_ID, sealed.keyId)
        assertEquals(DEV_GATEWAY_KEY_ID.length.toByte(), sealed.envelope[1])
    }

    @Test
    fun `key id longer than 64 bytes is rejected`() {
        // Given
        val keyRing = ServerKeyRing("", "")

        // When / Then
        assertThrows(IllegalArgumentException::class.java) {
            keyRing.registerServerPublicKey("k".repeat(65), gateway.serverPublicKeyBytes)
        }
    }

    private fun assertResponseRejected(
        httpStatus: Int = 200,
        path: String = LOGIN_PATH,
        timestamp: String = TIMESTAMP,
        deviceId: String = DEVICE_ID,
    ) {
        // Given
        val sealed = sealLogin()
        val opened = gateway.openRequest(sealed.envelope, "POST", LOGIN_PATH, TIMESTAMP, DEVICE_ID)
        val responseEnvelope = gateway.sealResponse(
            opened.responseKey, httpStatus, path, timestamp, deviceId, RESPONSE_JSON.toByteArray(),
        )

        // When / Then
        assertThrows(DecryptDataException::class.java) { decryptLogin(sealed, responseEnvelope) }
    }

    private fun sealLogin(ephemeral: KeyPair? = null): SealedRequest = payloadEncryptor.encryptRequest(
        body = LOGIN_BODY,
        method = "POST",
        path = LOGIN_PATH,
        timestamp = TIMESTAMP,
        deviceId = DEVICE_ID,
        overrideEphemeralKeyPair = ephemeral,
    )

    private fun decryptLogin(sealed: SealedRequest, responseEnvelope: ByteArray): ByteArray =
        payloadEncryptor.decryptResponse(
            envelope = responseEnvelope,
            responseKey = sealed.responseKey,
            keyId = sealed.keyId,
            httpStatus = 200,
            path = LOGIN_PATH,
            timestamp = TIMESTAMP,
            deviceId = DEVICE_ID,
        )

    private companion object {
        const val KEY_ID = "test-key-1"
        const val DEVICE_ID = "a1b2c3d4e5f60718"
        const val TIMESTAMP = "2026-11-10T06:30:00.000Z"
        const val LOGIN_PATH = "/v3/auth/login"
        const val NONCE_HEX = "70add705f761c8ed270deb8a"
        const val RESPONSE_JSON = "{\"success\":true,\"code\":\"00\",\"data\":{\"accessToken\":\"mock-token\"}}"
        val LOGIN_BODY = "{\"method\":\"PIN\",\"pin\":\"123456\"}".toByteArray(Charsets.UTF_8)

        const val DEV_GATEWAY_KEY_ID = "dev-v3-202612-01"
        const val DEV_GATEWAY_SPKI_PEM = """
            -----BEGIN PUBLIC KEY-----
            MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE3BzsNPlZpEQ9CsBItehYLEGrnDRC
            BE+DY6mJtbqTPVmL+ihoSq60J6YaY/gmqDkA7Zou9k6oxQuq28ss/vNF+A==
            -----END PUBLIC KEY-----
        """
        const val DEV_GATEWAY_RAW_HEX =
            "04dc1cec34f959a4443d0ac048b5e8582c41ab9c3442044f8363a989b5ba933d59" +
                "8bfa28684aaeb427a61a63f826a83900ed9a2ef64ea8c50baadbcb2cfef345f8"
    }
}
