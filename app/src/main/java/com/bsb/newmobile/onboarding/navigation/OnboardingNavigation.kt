package com.bsb.newmobile.onboarding.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.bsb.newmobile.navigation.clearAndGoTo
import com.bsb.newmobile.navigation.destination.AppNavKey
import com.bsb.newmobile.navigation.destination.OnboardingDestination
import com.bsb.newmobile.navigation.destination.WelcomeDestination
import com.bsb.newmobile.onboarding.presentation.OnboardingRoute

fun EntryProviderScope<AppNavKey>.onboardingNavigation(backStack: MutableList<AppNavKey>) {
    entry<OnboardingDestination> {
        OnboardingRoute(
            onNavigateToLogin = {
                backStack.clearAndGoTo(WelcomeDestination())
            },
        )
    }
}
