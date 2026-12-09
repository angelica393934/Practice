package com.bsb.newmobile.notification

import com.bsb.newmobile.core.analytics.Analytics
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.eventbus.event.SilentPushEventHandler
import com.bsb.newmobile.core.notification.NotificationManager
import com.bsb.newmobile.core.notification.NotificationPermissionChecker
import com.bsb.newmobile.core.storage.NotificationStorage
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.usecase.UpdatePushFcmTokenUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MyFirebaseMessagingServiceTest {

    private val json: Json = Json { ignoreUnknownKeys = true }
    private val notificationManager: NotificationManager = mockk(relaxed = true)
    private val analytics: Analytics = mockk(relaxed = true)
    private val silentPushEventBusHandler: SilentPushEventHandler = mockk(relaxed = true)
    private val notificationStorage: NotificationStorage = mockk(relaxed = true)
    private val notificationPermissionChecker: NotificationPermissionChecker = mockk(relaxed = true)
    private val updatePushFcmTokenUseCase: UpdatePushFcmTokenUseCase = mockk(relaxed = true)
    private val securedPreferenceDataStore: SecuredPreferenceDataStore = mockk(relaxed = true)

    private lateinit var service: MyFirebaseMessagingService

    @Before
    fun setUp() {
        service = MyFirebaseMessagingService().apply {
            this.json = this@MyFirebaseMessagingServiceTest.json
            this.notificationManager = this@MyFirebaseMessagingServiceTest.notificationManager
            this.analytics = this@MyFirebaseMessagingServiceTest.analytics
            this.silentPushEventBusHandler = this@MyFirebaseMessagingServiceTest.silentPushEventBusHandler
            this.notificationStorage = this@MyFirebaseMessagingServiceTest.notificationStorage
            this.notificationPermissionChecker = this@MyFirebaseMessagingServiceTest.notificationPermissionChecker
            this.updatePushFcmTokenUseCase = this@MyFirebaseMessagingServiceTest.updatePushFcmTokenUseCase
            this.securedPreferenceDataStore =
                this@MyFirebaseMessagingServiceTest.securedPreferenceDataStore
        }
    }

    @Test
    fun `given logged in when onNewToken called then saves token and calls updatePushFcmTokenUseCase`() =
        runTest {
            // Given
            val token = "new_fcm_token_789"
            coEvery { securedPreferenceDataStore.get(TokenKeys.REFRESH_TOKEN) } returns "refresh_token"
            every { notificationPermissionChecker.isPermissionGranted() } returns true
            coEvery {
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = true,
                )
            } returns Result.success(PushFcmToken(registered = true))

            // When
            service.onNewToken(token)
            advanceUntilIdle()

            // Then
            coVerify(timeout = 2000) { notificationStorage.setFcmToken(token) }
            coVerify(timeout = 2000) {
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = true,
                )
            }
        }

    @Test
    fun `given not logged in when onNewToken called then saves token without calling server`() =
        runTest {
            // Given
            val token = "new_fcm_token_789"
            coEvery { securedPreferenceDataStore.get(TokenKeys.REFRESH_TOKEN) } returns null

            // When
            service.onNewToken(token)
            advanceUntilIdle()

            // Then
            coVerify(timeout = 2000) { notificationStorage.setFcmToken(token) }
            coVerify(timeout = 2000) { securedPreferenceDataStore.get(TokenKeys.REFRESH_TOKEN) }
            // onNewToken runs on its own IO scope, so give a wrong call the time to happen
            Thread.sleep(200)
            coVerify(exactly = 0) {
                updatePushFcmTokenUseCase(
                    pushToken = any(),
                    platform = any(),
                    permissionGranted = any()
                )
            }
        }
}

