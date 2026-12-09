package com.bsb.newmobile.core.utils

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class RemoteConfigProvider

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class FeatureFlagProvider
