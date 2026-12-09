package com.bsb.newmobile.utils.deeplink

import com.bsb.newmobile.navigation.deeplink.DeepLinkPolicy
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.HomeDashboardDestination
import com.bsb.newmobile.navigation.destination.HomeMessagesTabDestination
import com.bsb.newmobile.navigation.destination.SplashDestination

internal val appDeepLinkPolicy = DeepLinkPolicy(
    postLoginPages = setOf(
        HomeMessagesTabDestination::class,
    ),
    sessionAnchorPages = setOf(
        HomeDashboardDestination::class,
    ),
    generalPages = emptySet(),
    splashPages = setOf(
        SplashDestination::class,
    )
)

// Also where a push lands when its payload has no link the app can open
internal val messagesDeepLinkKeys: List<AppNavKey> = listOf(
    HomeDashboardDestination,
    HomeMessagesTabDestination,
)
