package com.bsb.newmobile.core.eventbus.event

import com.bsb.newmobile.core.eventbus.EventBus
import com.bsb.newmobile.core.eventbus.EventBusHandler
import kotlinx.coroutines.flow.filterIsInstance

data object ConnectionLostEvent

class ConnectionLostEventHandler : EventBusHandler<ConnectionLostEvent> {
    override suspend fun publish(data: ConnectionLostEvent) {
        EventBus.publish(data)
    }

    // Not throttled: a dropped event would leave a waiting request without a sheet to answer it
    override suspend fun subscribe(onEventReceived: (ConnectionLostEvent) -> Unit) {
        EventBus.events.filterIsInstance<ConnectionLostEvent>().collect(onEventReceived)
    }
}
