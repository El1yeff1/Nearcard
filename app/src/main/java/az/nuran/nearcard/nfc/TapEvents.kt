package az.nuran.nearcard.nfc

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/** In-process signal from [CardService] to the UI when a reader finished reading the card. */
object TapEvents {
    private val events = MutableSharedFlow<Long>(extraBufferCapacity = 4)
    val reads: SharedFlow<Long> = events

    fun emitRead() {
        events.tryEmit(System.currentTimeMillis())
    }
}
