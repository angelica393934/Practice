package com.bsb.newmobile.corenetwork.session

import kotlinx.coroutines.sync.Mutex

object RefreshSessionLock {
    private val lock: Mutex = Mutex()

    fun get() = lock
}
