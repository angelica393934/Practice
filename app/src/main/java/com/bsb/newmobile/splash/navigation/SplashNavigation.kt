package com.bsb.newmobile.splash.navigation

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.SplashDestination
import com.bsb.newmobile.splash.presentation.SplashEffect
import com.bsb.newmobile.splash.presentation.SplashIntent
import com.bsb.newmobile.splash.presentation.SplashScreen
import com.bsb.newmobile.splash.presentation.SplashViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

fun EntryProviderScope<AppNavKey>.splashNavigation(
    backStack: MutableList<AppNavKey>
) {
    entry<SplashDestination> {
        val viewModel: SplashViewModel = hiltViewModel()
        val alpha = remember { Animatable(0f) }
        val context = LocalContext.current
        val state by viewModel.state.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            Timber.d("Splash Screen Launched")
            val animationDeferred = async {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1000)
                )
                delay(1500.milliseconds)
            }

            viewModel.effect.collect { effect ->
                when (effect) {
                    is SplashEffect.NavigateTo -> {
                        animationDeferred.await()
                        backStack.clearAndGoTo(effect.destination)
                    }
                }
            }
        }
        SplashScreen(
            alpha = alpha,
            blocker = state.blocker,
            onUpdateClick = { context.openStoreListing() },
            onRetryClick = { viewModel.onIntent(SplashIntent.Retry) },
            onQuitClick = { (context as Activity).finish() }
        )
    }
}

private fun Context.openStoreListing() {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()))
    } catch (_: ActivityNotFoundException) {
        startActivity(
            Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=$packageName".toUri()
            )
        )
    }
}
