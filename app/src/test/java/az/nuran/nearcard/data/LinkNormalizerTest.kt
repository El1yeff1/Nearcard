package az.nuran.nearcard.data

import az.nuran.nearcard.data.LinkNormalizer.Reason
import az.nuran.nearcard.data.LinkNormalizer.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class LinkNormalizerTest {

    private fun ok(p: Platform, input: String) = (LinkNormalizer.normalize(p, input) as Result.Ok).url
    private fun err(p: Platform, input: String) = (LinkNormalizer.normalize(p, input) as Result.Error).reason

    @Test
    fun usernames() {
        assertEquals("https://www.linkedin.com/in/nuran-eliyev", ok(Platform.LINKEDIN, "nuran-eliyev"))
        assertEquals("https://www.instagram.com/nuran.eliyev", ok(Platform.INSTAGRAM, "@nuran.eliyev"))
        assertEquals("https://x.com/nuran_e", ok(Platform.X, "@nuran_e"))
        assertEquals("https://github.com/El1yeff1", ok(Platform.GITHUB, "El1yeff1"))
        assertEquals("https://t.me/nuranel", ok(Platform.TELEGRAM, "@nuranel"))
        assertEquals("https://wa.me/994501234567", ok(Platform.WHATSAPP, "+994 (50) 123-45-67"))
        assertEquals("https://www.tiktok.com/@nuran", ok(Platform.TIKTOK, "nuran"))
    }

    @Test
    fun links() {
        assertEquals("https://linkedin.com/in/nuran", ok(Platform.LINKEDIN, "linkedin.com/in/nuran"))
        assertEquals("https://www.linkedin.com/in/nuran", ok(Platform.LINKEDIN, "HTTPS://WWW.LinkedIn.com/in/nuran"))
        assertEquals("https://linktr.ee/nuran", ok(Platform.WEBSITE, "linktr.ee/nuran"))
        assertEquals("https://example.az", ok(Platform.WEBSITE, "  example.az "))
        assertEquals("https://example.com/a?b=1#c", ok(Platform.CUSTOM, "http://example.com/a?b=1#c"))
        assertEquals("https://instagram.com", ok(Platform.INSTAGRAM, "instagram.com"))
    }

    @Test
    fun rejects() {
        assertEquals(Reason.EMPTY, err(Platform.LINKEDIN, "   "))
        assertEquals(Reason.WRONG_PLATFORM, err(Platform.LINKEDIN, "https://github.com/nuran"))
        assertEquals(Reason.INVALID, err(Platform.WEBSITE, "not a link"))
        assertEquals(Reason.INVALID, err(Platform.CUSTOM, "ftp://example.com"))
        assertEquals(Reason.INVALID, err(Platform.X, "this_name_is_far_too_long"))
        assertEquals(Reason.INVALID, err(Platform.WHATSAPP, "12345"))
        assertEquals(Reason.TOO_LONG, err(Platform.CUSTOM, "https://e.com/" + "a".repeat(1000)))
    }

    @Test
    fun hostRules() {
        assertEquals("https://az.linkedin.com/in/nuran", ok(Platform.LINKEDIN, "https://az.linkedin.com/in/nuran"))
        assertEquals("https://twitter.com/nuran", ok(Platform.X, "twitter.com/nuran"))
        assertEquals("https://example.com:8443/a", ok(Platform.WEBSITE, "https://example.com:8443/a"))
        // A look-alike domain must not pass as the real platform.
        assertEquals(Reason.WRONG_PLATFORM, err(Platform.GITHUB, "https://github.com.evil.com/nuran"))
    }

    @Test
    fun display() {
        assertEquals("linkedin.com/in/nuran", LinkNormalizer.display("https://www.linkedin.com/in/nuran/"))
    }
}
