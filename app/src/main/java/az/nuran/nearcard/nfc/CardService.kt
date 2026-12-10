package az.nuran.nearcard.nfc

import android.content.Context
import android.nfc.cardemulation.HostApduService
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import az.nuran.nearcard.data.ProfileStore

/** Presents the active link as an NFC Forum Type 4 Tag. */
class CardService : HostApduService() {

    private lateinit var tag: Type4Tag

    override fun onCreate() {
        super.onCreate()
        val store = ProfileStore.get(this)
        tag = Type4Tag(
            message = { store.activeMessage() },
            onRead = {
                vibrate()
                TapEvents.emitRead()
            },
        )
    }

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray =
        if (commandApdu == null) Type4Tag.SW_WRONG_LENGTH else tag.process(commandApdu)

    override fun onDeactivated(reason: Int) {
        tag.reset()
    }

    private fun vibrate() {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator ?: return
        val effect = if (Build.VERSION.SDK_INT >= 29) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK)
        } else {
            VibrationEffect.createWaveform(longArrayOf(0, 30, 70, 40), -1)
        }
        runCatching { vibrator.vibrate(effect) }
    }
}
