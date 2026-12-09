package com.bsb.newmobile.core.eventbus.event

import com.bsb.newmobile.core.eventbus.EventBus
import com.bsb.newmobile.core.eventbus.EventBusHandler

/** The user's answer on the global connection error sheet. */
data class ConnectionDecisionEvent(val retry: Boolean)

class ConnectionDecisionEventHandler : EventBusHandler<ConnectionDecisionEvent> {
    override suspend fun publish(data: ConnectionDecisionEvent) {
        EventBus.publish(data)
    }

    override suspend fun subscribe(onEventReceived: (ConnectionDecisionEvent) -> Unit) {
        EventBus.subscribe<ConnectionDecisionEvent> { event ->
            onEventReceived.invoke(event)
        }
    }
}
