package az.nuran.nearcard.nfc

/**
 * Read-only NFC Forum Type 4 Tag (mapping version 2.0) with an NDEF application.
 *
 * The class has no Android dependencies so the full command exchange can be
 * verified in plain unit tests.
 *
 * @param message supplies the current NDEF message, or null when sharing is off.
 * @param onRead called once per field session after the whole NDEF file was read.
 */
class Type4Tag(
    private val message: () -> ByteArray?,
    private val onRead: () -> Unit = {},
) {

    private enum class File { NONE, CC, NDEF }

    private var appSelected = false
    private var file = File.NONE
    private var ndefFile = ByteArray(0)
    private var readReported = false

    /** Clears the session state. Called when the reader leaves the field. */
    fun reset() {
        appSelected = false
        file = File.NONE
        ndefFile = ByteArray(0)
        readReported = false
    }

    fun process(apdu: ByteArray): ByteArray {
        if (apdu.size < 4) return SW_WRONG_LENGTH
        if (apdu[0] != 0x00.toByte()) return SW_CLA_NOT_SUPPORTED
        return when (apdu[1].toInt() and 0xFF) {
            INS_SELECT -> select(apdu)
            INS_READ_BINARY -> readBinary(apdu)
            INS_UPDATE_BINARY -> SW_SECURITY_NOT_SATISFIED
            else -> SW_INS_NOT_SUPPORTED
        }
    }

    private fun select(apdu: ByteArray): ByteArray {
        val p1 = apdu[2].toInt() and 0xFF
        val p2 = apdu[3].toInt() and 0xFF
        if (apdu.size < 5) return SW_WRONG_LENGTH
        val lc = apdu[4].toInt() and 0xFF
        if (apdu.size < 5 + lc) return SW_WRONG_LENGTH
        val data = apdu.copyOfRange(5, 5 + lc)

        return when (p1) {
            0x04 -> { // select by DF name
                if (!data.contentEquals(AID)) return SW_FILE_NOT_FOUND
                file = File.NONE
                val msg = message()
                if (msg == null) {
                    appSelected = false
                    return SW_FILE_NOT_FOUND
                }
                appSelected = true
                ndefFile = ndefFileFor(msg)
                SW_OK
            }
            0x00 -> { // select by file identifier
                if (p2 != 0x0C && p2 != 0x00) return SW_WRONG_P1P2
                if (!appSelected || lc != 2) return SW_FILE_NOT_FOUND
                val fid = ((data[0].toInt() and 0xFF) shl 8) or (data[1].toInt() and 0xFF)
                when (fid) {
                    CC_FILE_ID -> { file = File.CC; SW_OK }
                    NDEF_FILE_ID -> { file = File.NDEF; SW_OK }
                    else -> { file = File.NONE; SW_FILE_NOT_FOUND }
                }
            }
            else -> SW_FILE_NOT_FOUND
        }
    }

    private fun readBinary(apdu: ByteArray): ByteArray {
        val content = when (file) {
            File.CC -> CC_FILE
            File.NDEF -> ndefFile
            File.NONE -> return SW_NO_CURRENT_EF
        }
        val offset = ((apdu[2].toInt() and 0x7F) shl 8) or (apdu[3].toInt() and 0xFF)
        val le = when {
            apdu.size == 4 -> 256
            apdu.size == 5 -> (apdu[4].toInt() and 0xFF).let { if (it == 0) 256 else it }
            else -> return SW_WRONG_LENGTH
        }
        if (offset > content.size) return SW_WRONG_OFFSET
        val end = minOf(offset + le, content.size)
        val out = content.copyOfRange(offset, end)

        if (file == File.NDEF && end >= content.size) {
            if (!readReported) {
                readReported = true
                onRead()
            }
        }
        return out + SW_OK
    }

    companion object {
        const val INS_SELECT = 0xA4
        const val INS_READ_BINARY = 0xB0
        const val INS_UPDATE_BINARY = 0xD6

        const val CC_FILE_ID = 0xE103
        const val NDEF_FILE_ID = 0xE104

        /** Maximum R-APDU data size a reader may request in one READ BINARY. */
        const val MLE = 0x003B
        /** Maximum C-APDU data size. */
        const val MLC = 0x0034
        /** Size of the NDEF file, including the two NLEN bytes. */
        const val MAX_NDEF_FILE_SIZE = 0x0800

        /** Largest NDEF message that fits in the NDEF file. */
        const val MAX_MESSAGE_SIZE = MAX_NDEF_FILE_SIZE - 2

        /** NDEF Tag Application, mapping version 2.0. */
        val AID = byteArrayOf(0xD2.toByte(), 0x76, 0x00, 0x00, 0x85.toByte(), 0x01, 0x01)

        val CC_FILE = byteArrayOf(
            0x00, 0x0F,                                   // CCLEN
            0x20,                                         // mapping version 2.0
            (MLE ushr 8).toByte(), MLE.toByte(),          // MLe
            (MLC ushr 8).toByte(), MLC.toByte(),          // MLc
            0x04, 0x06,                                   // NDEF File Control TLV
            (NDEF_FILE_ID ushr 8).toByte(), NDEF_FILE_ID.toByte(),
            (MAX_NDEF_FILE_SIZE ushr 8).toByte(), MAX_NDEF_FILE_SIZE.toByte(),
            0x00,                                         // read access: granted
            0xFF.toByte(),                                // write access: none
        )

        val SW_OK = byteArrayOf(0x90.toByte(), 0x00)
        val SW_WRONG_LENGTH = byteArrayOf(0x67, 0x00)
        val SW_SECURITY_NOT_SATISFIED = byteArrayOf(0x69, 0x82.toByte())
        val SW_NO_CURRENT_EF = byteArrayOf(0x69, 0x86.toByte())
        val SW_FILE_NOT_FOUND = byteArrayOf(0x6A, 0x82.toByte())
        val SW_WRONG_P1P2 = byteArrayOf(0x6A, 0x86.toByte())
        val SW_WRONG_OFFSET = byteArrayOf(0x6B, 0x00)
        val SW_INS_NOT_SUPPORTED = byteArrayOf(0x6D, 0x00)
        val SW_CLA_NOT_SUPPORTED = byteArrayOf(0x6E, 0x00)

        fun ndefFileFor(message: ByteArray): ByteArray {
            require(message.size <= MAX_MESSAGE_SIZE) { "NDEF message too large" }
            return byteArrayOf((message.size ushr 8).toByte(), message.size.toByte()) + message
        }
    }
}
