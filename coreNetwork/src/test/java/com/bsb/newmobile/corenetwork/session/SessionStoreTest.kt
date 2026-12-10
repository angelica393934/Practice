package com.bsb.newmobile.corenetwork.session

import com.bsb.newmobile.core.datastore.SecuredEditor
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.encryption.EncryptedKey
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStoreTest {

    private val dataStore = InMemorySecuredDataStore()
    private val store = SessionStoreImpl(dataStore)

    private fun stored(access: String?, refresh: String?, activation: String? = null) {
        dataStore.values[TokenKeys.AUTH_TOKEN] = access
        dataStore.values[TokenKeys.REFRESH_TOKEN] = refresh
        dataStore.values[TokenKeys.ACTIVATION_TOKEN] = activation
    }

    @Test
    fun `when saveLogin then saves both tokens in one write`() = runTest {
        stored(access = "anon", refresh = null)

        store.saveLogin("login_access", "login_refresh")

        assertEquals("login_access", store.accessToken())
        assertEquals("login_refresh", store.refreshToken())
        assertEquals(1, dataStore.writes)
    }

    @Test
    fun `given empty refresh token when saveLogin then keeps stored one`() = runTest {
        stored(access = "anon", refresh = "old_refresh")

        store.saveLogin("login_access", "")

        assertEquals("old_refresh", store.refreshToken())
    }

    @Test
    fun `when finishActivation then removes activation token and saves session`() = runTest {
        stored(access = "anon", refresh = null, activation = "act")

        store.finishActivation("login_access", "login_refresh")

        assertNull(store.activationToken())
        assertEquals("login_access", store.accessToken())
        assertEquals("login_refresh", store.refreshToken())
        assertEquals(1, dataStore.writes)
    }

    @Test
    fun `given same session when saveRefreshed then saves and returns true`() = runTest {
        stored(access = "old_access", refresh = "old_refresh")

        assertTrue(store.saveRefreshed("old_refresh", "new_access", "new_refresh"))
        assertEquals("new_access", store.accessToken())
        assertEquals("new_refresh", store.refreshToken())
    }

    @Test
    fun `given session ended meanwhile when saveRefreshed then saves nothing`() = runTest {
        stored(access = "new_anon", refresh = null)

        assertFalse(store.saveRefreshed("old_refresh", "new_access", "new_refresh"))
        assertEquals("new_anon", store.accessToken())
        assertNull(store.refreshToken())
    }

    @Test
    fun `given leftover login session when saveAnonymous then replaces it`() = runTest {
        stored(access = "old_access", refresh = "old_refresh")

        assertEquals("new_anon", store.saveAnonymous("new_anon", "old_refresh"))
        assertEquals("new_anon", store.accessToken())
        assertNull(store.refreshToken())
    }

    @Test
    fun `given login during call when saveAnonymous then keeps login session`() = runTest {
        stored(access = "login_access", refresh = "login_refresh")

        assertEquals("login_access", store.saveAnonymous("new_anon", null))
        assertEquals("login_access", store.accessToken())
        assertEquals("login_refresh", store.refreshToken())
    }

    @Test
    fun `given empty token when saveAnonymous then keeps stored tokens`() = runTest {
        stored(access = "old_anon", refresh = null)

        assertEquals("", store.saveAnonymous("", null))
        assertEquals("old_anon", store.accessToken())
    }

    @Test
    fun `when clear then removes all tokens and marks the session ended`() = runTest {
        stored(access = "login_access", refresh = "login_refresh", activation = "act")

        store.clear()

        assertNull(store.accessToken())
        assertNull(store.refreshToken())
        assertNull(store.activationToken())
        assertTrue(store.isEnded("login_access"))
        assertFalse(store.isEnded("other_access"))
    }

    @Test
    fun `given nothing cleared when isEnded then false`() {
        assertFalse(store.isEnded("login_access"))
    }

    /** Applies each edit in one step, as DataStore does. */
    class InMemorySecuredDataStore : SecuredPreferenceDataStore {
        val values = mutableMapOf<EncryptedKey<*>, Any?>()
        var writes = 0

        @Suppress("UNCHECKED_CAST")
        override fun <T> getEager(key: EncryptedKey<T>): T? = values[key] as T?
        override fun <T> getEager(key: EncryptedKey<T>, default: T): T = getEager(key) ?: default
        override suspend fun <T> get(key: EncryptedKey<T>): T? = getEager(key)
        override suspend fun <T> get(key: EncryptedKey<T>, default: T): T = getEager(key, default)
        override fun <T> observe(key: EncryptedKey<T>, default: T): Flow<T> = flowOf(getEager(key, default))
        override fun <T> observeOrNull(key: EncryptedKey<T>): Flow<T?> = flowOf(getEager(key))

        override suspend fun <T> save(key: EncryptedKey<T>, value: T) {
            writes++
            values[key] = value
        }

        override suspend fun remove(vararg keys: EncryptedKey<*>) {
            writes++
            keys.forEach { values.remove(it) }
        }

        override suspend fun clear() {
            writes++
            values.clear()
        }

        override suspend fun edit(block: SecuredEditor.() -> Unit) {
            val draft = values.toMutableMap()
            object : SecuredEditor {
                @Suppress("UNCHECKED_CAST")
                override fun <T> get(key: EncryptedKey<T>): T? = draft[key] as T?
                override fun <T> set(key: EncryptedKey<T>, value: T) {
                    draft[key] = value
                }
                override fun remove(vararg keys: EncryptedKey<*>) {
                    keys.forEach { draft.remove(it) }
                }
            }.block()
            writes++
            values.clear()
            values.putAll(draft)
        }
    }
}
