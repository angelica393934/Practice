package com.bsb.newmobile.coreui.screen.ack

/**
 * Loads one transaction type's receipt and maps it into an [AckReceipt].
 *
 * A feature implements this next to its own API, then adds a one-line `@HiltViewModel` subclass of
 * [AckViewModel] that injects it, and shows [AckRoute] from its own nav entry.
 */
fun interface AckStrategy {
    /**
     * Also called again by "Perbarui Status". Best-effort side effects (e.g. saving a recent
     * recipient) may run here, but must never throw.
     */
    suspend fun load(id: String): AckReceipt
}
