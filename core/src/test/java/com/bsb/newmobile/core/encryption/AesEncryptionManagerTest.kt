package com.bsb.newmobile.core.encryption

import android.util.Base64
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import javax.crypto.AEADBadTagException
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

class AesEncryptionManagerTest {

    private val encryptionManager = AesEncryptionManager()
    private val secretKey = generateKey()

    @Before
    fun setUp() {
        mockkStatic(Base64::class)
        every {
            Base64.encodeToString(any<ByteArray>(), any())
        } answers {
            java.util.Base64.getEncoder().encodeToString(firstArg<ByteArray>())
        }
        every {
            Base64.decode(any<String>(), any())
        } answers {
            java.util.Base64.getDecoder().decode(firstArg<String>())
        }
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `encrypt actually encrypts value`() {
        // Given
        val plainText = "secret"

        // When
        val encrypted = encryptionManager.encrypt(plainText, secretKey)

        // Then
        assertNotEquals(plainText, encrypted)
    }

    @Test
    fun `decrypt returns the original value`() {
        // Given
        val plainText = "Rp 150.000 ke 1234567890"
        val encrypted = encryptionManager.encrypt(plainText, secretKey)

        // When
        val decrypted = encryptionManager.decrypt(encrypted, secretKey)

        // Then
        assertEquals(plainText, decrypted)
    }

    @Test
    fun `decrypt returns empty value when empty value was encrypted`() {
        // Given
        val encrypted = encryptionManager.encrypt("", secretKey)

        // When
        val decrypted = encryptionManager.decrypt(encrypted, secretKey)

        // Then
        assertEquals("", decrypted)
    }

    @Test
    fun `decrypt keeps non ascii characters`() {
        // Given
        val plainText = "Terima kasih 🙏 ñ ü 日本"
        val encrypted = encryptionManager.encrypt(plainText, secretKey)

        // When
        val decrypted = encryptionManager.decrypt(encrypted, secretKey)

        // Then
        assertEquals(plainText, decrypted)
    }

    @Test
    fun `encrypting same value produces different ciphertext`() {
        // Given
        val plainText = "secret"

        // When
        val first = encryptionManager.encrypt(plainText, secretKey)
        val second = encryptionManager.encrypt(plainText, secretKey)

        // Then
        assertNotEquals(first, second)
    }

    @Test
    fun `encrypted value starts with a 12 byte iv and ends with a 16 byte tag`() {
        // Given
        val plainText = "secret"

        // When
        val encrypted = encryptionManager.encrypt(plainText, secretKey)

        // Then
        val decodedSize = java.util.Base64.getDecoder().decode(encrypted).size
        assertEquals(12 + plainText.toByteArray().size + 16, decodedSize)
    }

    @Test
    fun `decrypt with another key fails`() {
        // Given
        val encrypted = encryptionManager.encrypt("secret", secretKey)

        // When & Then
        assertThrows(AEADBadTagException::class.java) {
            encryptionManager.decrypt(encrypted, generateKey())
        }
    }

    @Test
    fun `decrypt tampered value fails`() {
        // Given
        val encrypted = encryptionManager.encrypt("secret", secretKey)
        val bytes = java.util.Base64.getDecoder().decode(encrypted)
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
        val tampered = java.util.Base64.getEncoder().encodeToString(bytes)

        // When & Then
        assertThrows(AEADBadTagException::class.java) {
            encryptionManager.decrypt(tampered, secretKey)
        }
    }

    @Test
    fun `decrypt value shorter than iv and tag fails`() {
        // Given
        val tooShort = java.util.Base64.getEncoder().encodeToString(ByteArray(27))

        // When & Then
        val error = assertThrows(IllegalArgumentException::class.java) {
            encryptionManager.decrypt(tooShort, secretKey)
        }
        assertEquals("Invalid encrypted data", error.message)
    }

    private fun generateKey(): SecretKey =
        KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
}
