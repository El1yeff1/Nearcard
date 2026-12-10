package az.nuran.nearcard.data

data class CardLink(
    val id: String,
    val platform: Platform,
    val url: String,
    val label: String = "",
) {
    val title: String get() = label.ifBlank { platform.brand }
    val display: String get() = LinkNormalizer.display(url)
}

data class Profile(
    val name: String = "",
    val title: String = "",
    val company: String = "",
    val photoVersion: Long = 0,
    val links: List<CardLink> = emptyList(),
    val activeId: String? = null,
    val sharing: Boolean = true,
) {
    val activeLink: CardLink? get() = links.firstOrNull { it.id == activeId } ?: links.firstOrNull()
    val hasPhoto: Boolean get() = photoVersion > 0
    val isEmpty: Boolean get() = name.isBlank() && links.isEmpty()

    val initials: String
        get() = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            .take(2).joinToString("") { it.first().uppercase() }
}
