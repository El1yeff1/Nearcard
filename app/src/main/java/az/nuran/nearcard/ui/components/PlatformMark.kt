package az.nuran.nearcard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import az.nuran.nearcard.data.Platform
import az.nuran.nearcard.ui.theme.TextStyles

/** Typographic monogram for a platform, drawn instead of third-party logos. */
@Composable
fun PlatformMark(
    platform: Platform,
    fill: Color,
    ink: Color,
    border: Color = Color.Transparent,
    size: Dp = 40.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(fill, CircleShape)
            .border(1.dp, border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val scale = size.value / 40f
        val len = platform.mark.length
        val fs = when {
            len >= 3 -> 11.5f
            len == 2 -> 14f
            else -> 16f
        } * scale
        Text(platform.mark, style = TextStyles.mark.copy(fontSize = fs.sp, lineHeight = (fs + 2).sp), color = ink)
    }
}
