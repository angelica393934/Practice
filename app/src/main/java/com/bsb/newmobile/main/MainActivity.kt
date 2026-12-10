package com.bsb.newmobile.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.invoke
import com.bsb.newmobile.App
import com.bsb.newmobile.authorization.presentation.components.LocalOnBiometricKeyFailed
import com.bsb.newmobile.authorization.presentation.components.LocalOnBiometricLockedOut
import com.bsb.newmobile.core.analytics.Analytics
import com.bsb.newmobile.core.notification.NotificationBuilder
import com.bsb.newmobile.core.utils.isFromHistory
import com.bsb.newmobile.coreui.atom.layout.BsbPortraitContainer
import com.bsb.newmobile.coreui.interaction.LocalOnUserInteraction
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.SecurityDetectedBottomSheet
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.security.SecurityThreat
import com.bsb.newmobile.security.screen.PrivacyOverlay
import com.bsb.newmobile.security.screen.SecureScreenController
import com.nbs.nucleo_security.FreeRaspListener
import com.nbs.nucleo_security.RaspError
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity(), FreeRaspListener {

    @Inject
    lateinit var analytics: Analytics

    private val viewModel: MainMviViewModel by viewModels()

    private val secureScreenController = SecureScreenController(this)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> Timber.tag("app").d("POST_NOTIFICATIONS granted: $granted") }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        Timber.tag("app").d("onNewIntent: $intent")
        if (!intent.isFromHistory()) {
            reportDeepLink(intent)
        }
    }

    private fun reportDeepLink(intent: Intent) {
        if (intent.data == null && intent.extras?.isEmpty != false) return
        viewModel.onIntent(
            MainIntent.DeepLinkReceived(
                request = DeepLinkRequest(intent),
                isFromNotification = intent.action == NotificationBuilder.ACTION_OPEN_NOTIFICATION,
            ),
        )
    }

    // NucleoRasp registers this Activity on start and replays earlier threats, so a late threat still lands here
    override fun onFreeRaspThreat(error: RaspError) {
        Timber.tag("rasp").w("Threat detected: ${error.type}")
        viewModel.onIntent(
            MainIntent.SecurityThreatDetected(SecurityThreat.from(error.type)),
        )
    }

    private val reportUserInteraction = { viewModel.onIntent(MainIntent.UserInteracted) }

    private val reportBiometricKeyFailed = { viewModel.onIntent(MainIntent.BiometricKeyFailed) }

    private val reportBiometricLockedOut = { viewModel.onIntent(MainIntent.BiometricLockedOut) }

    override fun onUserInteraction() {
        super.onUserInteraction()
        reportUserInteraction()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onIntent(MainIntent.AppResumed)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        secureScreenController.attach()

        Timber.tag("app").d("onCreate: $intent")
        if (savedInstanceState == null && !intent.isFromHistory()) {
            reportDeepLink(intent)
        }

        requestNotificationPermissionIfNeeded()

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            CompositionLocalProvider(
                LocalOnUserInteraction provides reportUserInteraction,
                LocalOnBiometricKeyFailed provides reportBiometricKeyFailed,
                LocalOnBiometricLockedOut provides reportBiometricLockedOut,
            ) {
                BsbTheme {
                    BsbPortraitContainer(
                        isEnabled = false
                    ) {
                        App(
                            deeplinkDestination = state.openableDeepLink,
                            onDeepLinkConsumed = { viewModel.onIntent(MainIntent.DeepLinkConsumed) },
                            dialog = state.visibleDialog,
                            onSessionExpiredConfirmed = { viewModel.onIntent(MainIntent.SessionExpiredConfirmed) },
                            onSessionEntryOpened = { viewModel.onIntent(MainIntent.SessionEntryOpened) },
                            effects = viewModel.effect,
                            onConnectionLostDismissed = { viewModel.onIntent(MainIntent.ConnectionLostDismissed) },
                            onConnectionRetry = { viewModel.onIntent(MainIntent.ConnectionRetryRequested) },
                            onLoggedInChanged = { viewModel.onIntent(MainIntent.LoggedInChanged(it)) },
                            onScreenChanged = { analytics.trackScreen(it) },
                            onSecureScreenChanged = secureScreenController::setScreenSecure,
                        )
                        state.securityThreat?.let { threat ->
                            SecurityDetectedBottomSheet(
                                message = stringResource(threat.message),
                                onCloseAppClick = { finishAffinity() },
                            )
                        }
                        PrivacyOverlay()
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permission = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(
                this,
                permission
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(permission)
        }
    }
}
