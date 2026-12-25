package az.nuran.nearcard.nfc

import org.junit.Assert.assertEquals
import org.junit.Test

class NdefUriTest {

    @Test
    fun contactSchemesUseShortCodes() {
        assertEquals(0x05, NdefUri.prefixCode("tel:+994501234567"))
        assertEquals(0x06, NdefUri.prefixCode("mailto:nuran@example.com"))
    }

    @Test
    fun longestPrefixWins() {
        assertEquals(30, NdefUri.prefixCode("urn:epc:id:123"))
        assertEquals(34, NdefUri.prefixCode("urn:epc:other"))
        assertEquals(19, NdefUri.prefixCode("urn:isbn:123"))
    }

    @Test
    fun shortRecordBoundaryIs255Bytes() {
        // Payload is one prefix byte plus the rest of the URI.
        val short = NdefUri.message("https://" + "a".repeat(254))
        val long = NdefUri.message("https://" + "a".repeat(255))
        assertEquals(0xD1.toByte(), short[0])
        assertEquals(0xC1.toByte(), long[0])
    }
}
