package com.bsb.newmobile.navigation.shortcut

import com.bsb.newmobile.navigation.destination.NavigationDestination

enum class ShortcutFeatureType {
    UNKNOWN,
    QUICK_ACCESS,
    ;

    companion object {
        fun getNameByDestination(destination: NavigationDestination) = when (destination) {

            else -> UNKNOWN.name
        }
    }
}
