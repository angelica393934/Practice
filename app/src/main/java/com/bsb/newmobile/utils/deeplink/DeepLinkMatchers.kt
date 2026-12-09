package com.bsb.newmobile.utils.deeplink

import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import androidx.navigation3.runtime.deeplink.withBackStack
import com.bsb.newmobile.navigation.deeplink.DeeplinkConfig
import com.bsb.newmobile.navigation.destination.HomeMessagesTabDestination
import kotlinx.serialization.serializer

val messagesDeepLinkMatcher = UriDeepLinkMatcher(
    uriPattern = DeepLinkUri("${DeeplinkConfig.DEEPLINK_URI}${DeepLinkConstants.MESSAGE}"),
    serializer = serializer<HomeMessagesTabDestination>()
).withBackStack {
    messagesDeepLinkKeys
}

val appDeepLinkMatchers: List<DeepLinkMatcher<*, *>> = listOf(
    messagesDeepLinkMatcher
)
