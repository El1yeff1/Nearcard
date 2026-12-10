package az.nuran.nearcard.data

import java.net.URI

/** Turns user input (a username, a domain or a full link) into a clean https link. */
object LinkNormalizer {

    sealed interface Result {
        data class Ok(val url: String) : Result
        data class Error(val reason: Reason) : Result
    }

    enum class Reason { EMPTY, INVALID, WRONG_PLATFORM, TOO_LONG }

    const val MAX_LENGTH = 1000

    private val SCHEME = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://")
    private val DOMAIN_LIKE = Regex("^([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}([/?#:].*)?$")

    private val USERNAME = mapOf(
        Platform.LINKEDIN to Regex("^[\\p{L}0-9_%-]{3,100}$"),
        Platform.INSTAGRAM to Regex("^[A-Za-z0-9._]{1,30}$"),
        Platform.X to Regex("^[A-Za-z0-9_]{1,15}$"),
        Platform.GITHUB to Regex("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,38})$"),
        Platform.TELEGRAM to Regex("^[A-Za-z0-9_]{4,32}$"),
        Platform.FACEBOOK to Regex("^[A-Za-z0-9.]{3,50}$"),
        Platform.TIKTOK to Regex("^[A-Za-z0-9._]{2,24}$"),
        Platform.YOUTUBE to Regex("^[A-Za-z0-9._-]{3,30}$"),
    )

    fun normalize(platform: Platform, input: String): Result {
        val raw = input.trim()
        if (raw.isEmpty()) return Result.Error(Reason.EMPTY)
        if (raw.length > MAX_LENGTH) return Result.Error(Reason.TOO_LONG)

        val looksLikeUrl = when {
            SCHEME.containsMatchIn(raw) -> true
            !DOMAIN_LIKE.matches(raw) -> false
            !platform.takesUsername -> true
            raw.contains('/') -> true
            // "nuran.eliyev" is a valid username, "instagram.com" is a link.
            else -> raw.lowercase().removePrefix("www.").let { h -> platform.hosts.any { h == it } }
        }
        if (looksLikeUrl) return normalizeUrl(platform, raw)

        if (!platform.takesUsername) return Result.Error(Reason.INVALID)
        return fromUsername(platform, raw)
    }

    private fun fromUsername(platform: Platform, raw: String): Result {
        if (platform == Platform.WHATSAPP) {
            val digits = raw.filter { it.isDigit() }
            val allowed = raw.all { it.isDigit() || it in "+ -()" }
            if (!allowed || digits.length !in 7..15) return Result.Error(Reason.INVALID)
            return Result.Ok("https://wa.me/$digits")
        }
        val name = raw.removePrefix("@")
        val pattern = USERNAME[platform] ?: return Result.Error(Reason.INVALID)
        if (!pattern.matches(name)) return Result.Error(Reason.INVALID)
        val url = when (platform) {
            Platform.LINKEDIN -> "https://www.linkedin.com/in/$name"
            Platform.INSTAGRAM -> "https://www.instagram.com/$name"
            Platform.X -> "https://x.com/$name"
            Platform.GITHUB -> "https://github.com/$name"
            Platform.TELEGRAM -> "https://t.me/$name"
            Platform.FACEBOOK -> "https://www.facebook.com/$name"
            Platform.TIKTOK -> "https://www.tiktok.com/@$name"
            Platform.YOUTUBE -> "https://www.youtube.com/@$name"
            else -> return Result.Error(Reason.INVALID)
        }
        return Result.Ok(url)
    }

    private fun normalizeUrl(platform: Platform, raw: String): Result {
        val withScheme = if (SCHEME.containsMatchIn(raw)) raw else "https://$raw"
        val uri = try {
            URI(withScheme.replace(" ", "%20"))
        } catch (e: Exception) {
            return Result.Error(Reason.INVALID)
        }
        val scheme = uri.scheme?.lowercase() ?: return Result.Error(Reason.INVALID)
        if (scheme != "https" && scheme != "http") return Result.Error(Reason.INVALID)
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return Result.Error(Reason.INVALID)
        if (!host.contains('.') || host.startsWith('.') || host.endsWith('-')) return Result.Error(Reason.INVALID)

        if (platform.hosts.isNotEmpty()) {
            val ok = platform.hosts.any { host == it || host.endsWith(".$it") }
            if (!ok) return Result.Error(Reason.WRONG_PLATFORM)
        }

        val port = if (uri.port != -1) ":${uri.port}" else ""
        val path = uri.rawPath ?: ""
        val query = uri.rawQuery?.let { "?$it" } ?: ""
        val fragment = uri.rawFragment?.let { "#$it" } ?: ""
        // Links are always shared over https.
        return Result.Ok("https://$host$port$path$query$fragment")
    }

    /** Short human form: no scheme, no "www.", no trailing slash. */
    fun display(url: String): String =
        url.replace(SCHEME, "").removePrefix("www.").trimEnd('/')
}
