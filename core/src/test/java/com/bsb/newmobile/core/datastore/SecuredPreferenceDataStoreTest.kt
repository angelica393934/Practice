package com.bsb.newmobile.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.bsb.newmobile.core.encryption.EncryptedKey
import com.bsb.newmobile.core.encryption.Encryptor
import com.bsb.newmobile.core.encryption.encryptedKey
import com.bsb.newmobile.core.exceptions.DecryptDataException
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.serializer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.security.GeneralSecurityException

@OptIn(ExperimentalCoroutinesApi::class)
class SecuredPreferenceDataStoreTest {

    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var securedPreferenceDataStore: SecuredPreferenceDataStoreImpl
    private val encryptor: Encryptor = mockk()

    @Before
    fun setUp() {
        val file = tmpFolder.newFile("test_secure_preferences_${System.nanoTime()}.preferences_pb")
        dataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { file }
        )
        securedPreferenceDataStore = SecuredPreferenceDataStoreImpl(
            dataStore = dataStore,
            encryptor = encryptor,
            scope = CoroutineScope(testDispatcher + SupervisorJob())
        )
    }

    @After
    fun tearDown() {
        testScope.cancel()
    }

    @Test
    fun `save and get encrypted value successfully`() = runTest(testDispatcher) {
        // Given
        val key: EncryptedKey<String> = encryptedKey("auth_token")
        val plainValue = "bearer_token_123"
        val encryptedValue = "encrypted_ciphertext"

        every { encryptor.encrypt(plainValue, key.serializer) } returns encryptedValue
        every { encryptor.decrypt(encryptedValue, key.serializer) } returns plainValue

        // When
        securedPreferenceDataStore.save(key, plainValue)

        // Then
        val result = securedPreferenceDataStore.get(key)
        assertEquals(plainValue, result)
        assertEquals(plainValue, securedPreferenceDataStore.getEager(key))
    }

    @Test(expected = DecryptDataException::class)
    fun `get throws DecryptDataException on decryption failure for anti-tamper security`() {
        testScope.runTest {
            // Given
            val key: EncryptedKey<String> = encryptedKey("corrupted_token")
            val encryptedValue = "bad_ciphertext"

            every { encryptor.encrypt(any<String>(), any()) } returns encryptedValue
            every { encryptor.decrypt(encryptedValue, key.serializer) } throws DecryptDataException(
                GeneralSecurityException("decryption failed")
            )

            // When
            securedPreferenceDataStore.save(key, "some_value")

            // Then
            securedPreferenceDataStore.get(key)
        }
    }

    @Test
    fun `given value on disk when get right after cold start then returns it`() = runBlocking {
        // Given a value saved by an earlier process
        val key: EncryptedKey<String> = encryptedKey("refresh_token")
        every { encryptor.encrypt(any<String>(), key.serializer) } answers { firstArg() }
        every { encryptor.decrypt(any(), key.serializer) } answers { firstArg() }
        val file = tmpFolder.newFile("cold_start_${System.nanoTime()}.preferences_pb")
        val previousScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        PreferenceDataStoreFactory.create(scope = previousScope) { file }
            .edit { it[stringPreferencesKey("refresh_token")] = "stored_refresh" }
        previousScope.coroutineContext.job.cancelAndJoin()

        // When a new process reads before the in-memory copy has loaded
        val dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val appScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        val coldStore = SecuredPreferenceDataStoreImpl(
            dataStore = PreferenceDataStoreFactory.create(scope = dataStoreScope) { file },
            encryptor = encryptor,
            scope = appScope,
        )
        val result = coldStore.get(key)

        // Then
        assertEquals("stored_refresh", result)
        appScope.coroutineContext.job.cancelAndJoin()
        dataStoreScope.coroutineContext.job.cancelAndJoin()
    }

    @Test
    fun `observe secured preference value`() = runTest(testDispatcher) {
        // Given
        val key: EncryptedKey<String> = encryptedKey("observe_token")
        val plainValue = "token_abc"
        val encryptedValue = "enc_token_abc"

        every { encryptor.encrypt(plainValue, key.serializer) } returns encryptedValue
        every { encryptor.decrypt(encryptedValue, key.serializer) } returns plainValue

        // When / Then
        securedPreferenceDataStore.observeOrNull(key).test {
            assertNull(awaitItem())

            securedPreferenceDataStore.save(key, plainValue)
            assertEquals(plainValue, awaitItem())

            securedPreferenceDataStore.remove(key)
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `remove multiple keys and clear preferences`() = runTest(testDispatcher) {
        // Given
        val key1: EncryptedKey<String> = encryptedKey("token_1")
        val key2: EncryptedKey<String> = encryptedKey("token_2")
        val key3: EncryptedKey<String> = encryptedKey("token_3")

        every {
            encryptor.encrypt(any<String>(), String.serializer())
        } answers {
            "encrypted_${firstArg<String>()}"
        }

        every {
            encryptor.decrypt(any<String>(), String.serializer())
        } answers {
            firstArg<String>().removePrefix("encrypted_")
        }

        // When
        securedPreferenceDataStore.save(key1, "value_1")
        securedPreferenceDataStore.save(key2, "value_2")
        securedPreferenceDataStore.save(key3, "value_3")

        // Then
        assertEquals("value_1", securedPreferenceDataStore.get(key1))
        assertEquals("value_2", securedPreferenceDataStore.get(key2))
        assertEquals("value_3", securedPreferenceDataStore.get(key3))

        // When
        securedPreferenceDataStore.remove(key1, key2)

        // Then
        assertNull(securedPreferenceDataStore.get(key1))
        assertNull(securedPreferenceDataStore.get(key2))
        assertEquals("value_3", securedPreferenceDataStore.get(key3))

        // When
        securedPreferenceDataStore.clear()

        // Then
        assertNull(securedPreferenceDataStore.get(key1))
        assertNull(securedPreferenceDataStore.get(key2))
        assertNull(securedPreferenceDataStore.get(key3))
    }

    @Test
    fun `edit reads and changes several keys in one write`() = runTest(testDispatcher) {
        // Given
        val access: EncryptedKey<String> = encryptedKey("access")
        val refresh: EncryptedKey<String> = encryptedKey("refresh")
        every { encryptor.encrypt(any<String>(), String.serializer()) } answers { firstArg() }
        every { encryptor.decrypt(any<String>(), String.serializer()) } answers { firstArg() }
        securedPreferenceDataStore.save(access, "old_access")
        securedPreferenceDataStore.save(refresh, "old_refresh")

        // When
        var readInEdit: String? = null
        securedPreferenceDataStore.edit {
            readInEdit = this[refresh]
            remove(refresh)
            this[access] = "new_access"
        }

        // Then
        assertEquals("old_refresh", readInEdit)
        assertEquals("new_access", securedPreferenceDataStore.get(access))
        assertNull(securedPreferenceDataStore.get(refresh))
    }
}
