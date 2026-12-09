package com.bsb.newmobile.corenetwork.helper

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

fun interface ConnectivityChecker {
    fun hasInternet(): Boolean
}

class ConnectivityCheckerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : ConnectivityChecker {

    override fun hasInternet(): Boolean {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val capabilities = connectivityManager
            ?.getNetworkCapabilities(connectivityManager.activeNetwork)
            ?: return false

        // VALIDATED excludes networks without real internet access, e.g. a Wi-Fi with no uplink
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
