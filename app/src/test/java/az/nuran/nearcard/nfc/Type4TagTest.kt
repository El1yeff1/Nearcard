package az.nuran.nearcard.nfc

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class Type4TagTest {

    private fun hex(s: String): ByteArray =
        s.replace(" ", "").chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    private fun ByteArray.hex(): String = joinToString("") { "%02X".format(it) }

    private val ok = "9000"

    private class Reader(url: String?) {
        var reads = 0
        val tag = Type4Tag(message = { url?.let { NdefUri.message(it) } }, onRead = { reads++ })
        fun send(apdu: ByteArray): ByteArray = tag.process(apdu)
    }

    private val selectApp = hex("00A4040007D276000085010100")
    private val selectAppNoLe = hex("00A4040007D2760000850101")
    private val selectCc = hex("00A4000C02E103")
    private val selectNdef = hex("00A4000C02E104")

    @Test
    fun capabilityContainerIsStandard() {
        assertEquals("000F20003B003404 06E1040800 00FF".replace(" ", ""), Type4Tag.CC_FILE.hex())
    }

    @Test
    fun uriRecordBytesForLinkedIn() {
        val url = "https://www.linkedin.com/in/nuran-eliyev"
        val body = "linkedin.com/in/nuran-eliyev".toByteArray()
        val expected = hex("D101") + byteArrayOf((body.size + 1).toByte()) + hex("55") + hex("02") + body
        assertArrayEquals(expected, NdefUri.message(url))
    }

    @Test
    fun httpsPrefixIsCode04() {
        assertEquals(0x04, NdefUri.prefixCode("https://github.com/nuran"))
        assertEquals(0x02, NdefUri.prefixCode("https://www.instagram.com/nuran"))
        assertEquals(0x03, NdefUri.prefixCode("http://example.com"))
        assertEquals(0x00, NdefUri.prefixCode("geo:40.4,49.8"))
        assertArrayEquals(hex("04") + "t.me/nuran".toByteArray(), NdefUri.payload("https://t.me/nuran"))
    }

    @Test
    fun longRecordUsesFourByteLength() {
        val url = "https://example.com/" + "a".repeat(300)
        val msg = NdefUri.message(url)
        assertEquals(0xC1.toByte(), msg[0])
        assertEquals(0x01.toByte(), msg[1])
        val len = ((msg[2].toInt() and 0xFF) shl 24) or ((msg[3].toInt() and 0xFF) shl 16) or
            ((msg[4].toInt() and 0xFF) shl 8) or (msg[5].toInt() and 0xFF)
        assertEquals(1 + "example.com/".length + 300, len)
        assertEquals('U'.code.toByte(), msg[6])
    }

    /** Sequence used by iPhone background tag reading. */
    @Test
    fun iphoneReadSequence() {
        val url = "https://www.linkedin.com/in/nuran-eliyev"
        val r = Reader(url)
        val msg = NdefUri.message(url)

        assertEquals(ok, r.send(selectApp).hex())
        assertEquals(ok, r.send(selectCc).hex())
        assertEquals(Type4Tag.CC_FILE.hex() + ok, r.send(hex("00B000000F")).hex())
        assertEquals(ok, r.send(selectNdef).hex())
        assertEquals("%04X".format(msg.size) + ok, r.send(hex("00B0000002")).hex())
        assertEquals(0, r.reads)
        val rest = r.send(hex("00B00002") + byteArrayOf(msg.size.toByte()))
        assertEquals(msg.hex() + ok, rest.hex())
        assertEquals(1, r.reads)
    }

    /** Android reads the NDEF file in chunks no larger than MLe. */
    @Test
    fun androidChunkedReadSequence() {
        val url = "https://www.linkedin.com/in/" + "nuran-eliyev-business-profile-".repeat(4)
        val r = Reader(url)
        val file = Type4Tag.ndefFileFor(NdefUri.message(url))

        assertEquals(ok, r.send(selectAppNoLe).hex())
        assertEquals(ok, r.send(hex("00A4000C02E103")).hex())
        val cc = r.send(hex("00B000000F"))
        assertEquals(17, cc.size)
        val mle = ((cc[3].toInt() and 0xFF) shl 8) or (cc[4].toInt() and 0xFF)
        assertEquals(0x3B, mle)
        assertEquals(ok, r.send(hex("00A4000C02E104")).hex())

        val nlen = r.send(hex("00B0000002"))
        val total = ((nlen[0].toInt() and 0xFF) shl 8) or (nlen[1].toInt() and 0xFF)
        val out = java.io.ByteArrayOutputStream()
        out.write(nlen, 0, 2)
        var offset = 2
        var chunks = 0
        while (offset < total + 2) {
            val le = minOf(mle, total + 2 - offset)
            val resp = r.send(byteArrayOf(0x00, 0xB0.toByte(), (offset ushr 8).toByte(), offset.toByte(), le.toByte()))
            assertEquals(ok, resp.copyOfRange(resp.size - 2, resp.size).hex())
            assertEquals(le, resp.size - 2)
            out.write(resp, 0, resp.size - 2)
            offset += le
            chunks++
        }
        assertArrayEquals(file, out.toByteArray())
        assertEquals(true, chunks > 1)
        assertEquals(1, r.reads)
    }

    @Test
    fun selectByFileIdWithP2Zero() {
        val r = Reader("https://x.com/nuran")
        r.send(selectApp)
        assertEquals(ok, r.send(hex("00A4000002E103")).hex())
    }

    @Test
    fun unknownCommandsAndErrors() {
        val r = Reader("https://x.com/nuran")
        assertEquals("6A82", r.send(hex("00A4040007D276000085010000")).hex()) // version 1 AID
        assertEquals("6A82", r.send(hex("00A4040007A000000003101000")).hex()) // payment AID
        assertEquals("6A82", r.send(selectCc).hex())                            // app not selected
        assertEquals("6986", r.send(hex("00B000000F")).hex())                   // no file selected
        assertEquals("6D00", r.send(hex("00CA000000")).hex())                   // GET DATA
        assertEquals("6E00", r.send(hex("80A4040007D276000085010100")).hex())
        assertEquals("6700", r.send(hex("00A4")).hex())
        r.send(selectApp)
        assertEquals("6A82", r.send(hex("00A4000C02E105")).hex())
        r.send(selectNdef)
        assertEquals("6982", r.send(hex("00D60000020000")).hex())               // write refused
        assertEquals("6B00", r.send(hex("00B0010010")).hex())                   // offset past end
    }

    @Test
    fun sharingOffHidesTheApplication() {
        val r = Reader(null)
        assertEquals("6A82", r.send(selectApp).hex())
        assertEquals("6A82", r.send(selectCc).hex())
    }

    @Test
    fun readEventFiresOncePerSessionAndResetsAfterDeactivation() {
        val url = "https://github.com/nuran"
        val r = Reader(url)
        val n = NdefUri.message(url).size + 2
        repeat(2) {
            r.send(selectApp); r.send(selectNdef)
            r.send(hex("00B00000") + byteArrayOf(n.toByte()))
            r.send(hex("00B00000") + byteArrayOf(n.toByte()))
        }
        assertEquals(1, r.reads)
        r.tag.reset()
        r.send(selectApp); r.send(selectNdef)
        r.send(hex("00B00000") + byteArrayOf(n.toByte()))
        assertEquals(2, r.reads)
    }

    @Test
    fun readingOnlyTheCapabilityContainerIsNotATap() {
        val r = Reader("https://github.com/nuran")
        r.send(selectApp); r.send(selectCc); r.send(hex("00B000000F"))
        assertEquals(0, r.reads)
    }
}
