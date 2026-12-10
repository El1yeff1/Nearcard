package az.nuran.nearcard.nfc

/**
 * Builds an NDEF message that holds a single URI record (NFC Forum RTD URI).
 */
object NdefUri {

    /** URI identifier codes, index == code. */
    private val PREFIXES = listOf(
        "", "http://www.", "https://www.", "http://", "https://", "tel:", "mailto:",
        "ftp://anonymous:anonymous@", "ftp://ftp.", "ftps://", "sftp://", "smb://",
        "nfs://", "ftp://", "dav://", "news:", "telnet://", "imap:", "rtsp://", "urn:",
        "pop:", "sip:", "sips:", "tftp:", "btspp://", "btl2cap://", "btgoep://",
        "tcpobex://", "irdaobex://", "file://", "urn:epc:id:", "urn:epc:tag:",
        "urn:epc:pat:", "urn:epc:raw:", "urn:epc:", "urn:nfc:",
    )

    /** Returns the identifier code with the longest matching prefix. */
    fun prefixCode(uri: String): Int {
        var best = 0
        for (i in 1 until PREFIXES.size) {
            if (uri.startsWith(PREFIXES[i]) && PREFIXES[i].length > PREFIXES[best].length) best = i
        }
        return best
    }

    /** URI record payload: identifier code followed by the remaining UTF-8 bytes. */
    fun payload(uri: String): ByteArray {
        val code = prefixCode(uri)
        val rest = uri.substring(PREFIXES[code].length).toByteArray(Charsets.UTF_8)
        return byteArrayOf(code.toByte()) + rest
    }

    /** A complete NDEF message with one well-known "U" record (MB and ME set). */
    fun message(uri: String): ByteArray {
        val payload = payload(uri)
        val type = byteArrayOf('U'.code.toByte())
        return if (payload.size <= 255) {
            // MB | ME | SR | TNF=0x01 (well-known)
            byteArrayOf(0xD1.toByte(), type.size.toByte(), payload.size.toByte()) + type + payload
        } else {
            val n = payload.size
            byteArrayOf(
                0xC1.toByte(), type.size.toByte(),
                (n ushr 24).toByte(), (n ushr 16).toByte(), (n ushr 8).toByte(), n.toByte(),
            ) + type + payload
        }
    }
}
