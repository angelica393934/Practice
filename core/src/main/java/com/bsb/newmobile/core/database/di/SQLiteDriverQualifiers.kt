package com.bsb.newmobile.core.database.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class StandardDriver

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CipherDriver
