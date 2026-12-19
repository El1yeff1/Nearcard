package az.nuran.nearcard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class Palette(
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val hairline: Color,
    val ink: Color,
    val inkMuted: Color,
    val inkFaint: Color,
    val accent: Color,
    val onAccent: Color,
    val positive: Color,
    val caution: Color,
    val isDark: Boolean,
)

/** The card itself always looks like a dark metal card, in both themes. */
object CardColors {
    val top = Color(0xFF16213A)
    val mid = Color(0xFF0F1830)
    val bottom = Color(0xFF080D1A)
    val ink = Color(0xFFF2EEE6)
    val inkMuted = Color(0xFFA3A9B8)
    val brass = Color(0xFFD4B47C)
    val brassDeep = Color(0xFF9C7D48)
    val edge = Color(0x33D4B47C)
}

val DarkPalette = Palette(
    background = Color(0xFF0A0C10),
    surface = Color(0xFF12151B),
    surfaceRaised = Color(0xFF1A1E26),
    hairline = Color(0xFF242934),
    ink = Color(0xFFEDE9E2),
    inkMuted = Color(0xFF9198A4),
    inkFaint = Color(0xFF5C6370),
    accent = Color(0xFFD4B47C),
    onAccent = Color(0xFF16120A),
    positive = Color(0xFF86C29A),
    caution = Color(0xFFE0A47E),
    isDark = true,
)

val LightPalette = Palette(
    background = Color(0xFFF4F1EB),
    surface = Color(0xFFFBFAF7),
    surfaceRaised = Color(0xFFEFEBE3),
    hairline = Color(0xFFE0DACE),
    ink = Color(0xFF12151C),
    inkMuted = Color(0xFF5F6571),
    inkFaint = Color(0xFF9EA2AA),
    accent = Color(0xFF94733C),
    onAccent = Color(0xFFFFFFFF),
    positive = Color(0xFF2F7A4A),
    caution = Color(0xFFB0643A),
    isDark = false,
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }

object Nearcard {
    val colors: Palette @Composable get() = LocalPalette.current
}

@Composable
fun NearcardTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            secondary = p.accent, onSecondary = p.onAccent,
            background = p.background, onBackground = p.ink,
            surface = p.surface, onSurface = p.ink,
            surfaceVariant = p.surfaceRaised, onSurfaceVariant = p.inkMuted,
            surfaceContainer = p.surface, surfaceContainerHigh = p.surfaceRaised,
            surfaceContainerLow = p.surface,
            outline = p.hairline, outlineVariant = p.hairline,
            error = p.caution,
        )
    } else {
        lightColorScheme(
            primary = p.accent, onPrimary = p.onAccent,
            secondary = p.accent, onSecondary = p.onAccent,
            background = p.background, onBackground = p.ink,
            surface = p.surface, onSurface = p.ink,
            surfaceVariant = p.surfaceRaised, onSurfaceVariant = p.inkMuted,
            surfaceContainer = p.surface, surfaceContainerHigh = p.surfaceRaised,
            surfaceContainerLow = p.surface,
            outline = p.hairline, outlineVariant = p.hairline,
            error = p.caution,
        )
    }
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, typography = NearcardTypography, content = content)
    }
}

