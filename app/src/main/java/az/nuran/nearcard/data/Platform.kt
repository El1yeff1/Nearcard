package az.nuran.nearcard.data

/**
 * Supported link kinds. [mark] is a short typographic monogram used instead of
 * third-party logos.
 */
enum class Platform(
    val key: String,
    val brand: String,
    val mark: String,
    val hosts: List<String>,
    val takesUsername: Boolean,
) {
    LINKEDIN("linkedin", "LinkedIn", "in", listOf("linkedin.com", "lnkd.in"), true),
    INSTAGRAM("instagram", "Instagram", "Ig", listOf("instagram.com", "instagr.am"), true),
    X("x", "X", "X", listOf("x.com", "twitter.com"), true),
    GITHUB("github", "GitHub", "Gh", listOf("github.com"), true),
    TELEGRAM("telegram", "Telegram", "Tg", listOf("t.me", "telegram.me"), true),
    WHATSAPP("whatsapp", "WhatsApp", "Wa", listOf("wa.me", "whatsapp.com"), true),
    FACEBOOK("facebook", "Facebook", "Fb", listOf("facebook.com", "fb.com", "fb.me"), true),
    TIKTOK("tiktok", "TikTok", "Tt", listOf("tiktok.com"), true),
    YOUTUBE("youtube", "YouTube", "Yt", listOf("youtube.com", "youtu.be"), true),
    WEBSITE("website", "Website", "www", emptyList(), false),
    CUSTOM("custom", "Link", "↗", emptyList(), false);

    companion object {
        fun fromKey(key: String?): Platform = entries.firstOrNull { it.key == key } ?: CUSTOM
    }
}

