package com.bsb.newmobile.corenetwork.di

import javax.inject.Qualifier

/**
 * Marks the network stack used only for session renewal calls. It stays apart from the main client
 * so a refresh cannot wait for a dispatcher slot held by the requests waiting on that same refresh.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshClient
