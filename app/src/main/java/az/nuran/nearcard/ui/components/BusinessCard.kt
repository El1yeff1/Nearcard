package az.nuran.nearcard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import az.nuran.nearcard.R
import az.nuran.nearcard.data.Profile
import az.nuran.nearcard.ui.theme.CardColors
import az.nuran.nearcard.ui.theme.TextStyles

private val CardShape = RoundedCornerShape(26.dp)

@Composable
fun BusinessCard(
    profile: Profile,
    photo: ImageBitmap?,
    live: Boolean,
    modifier: Modifier = Modifier,
    glyphPhase: Float? = null,
) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1.586f)
            .shadow(28.dp, CardShape, ambientColor = Color(0xFF0A1226), spotColor = Color(0xFF0A1226))
            .clip(CardShape)
            .background(
                Brush.linearGradient(
                    listOf(CardColors.top, CardColors.mid, CardColors.bottom),
                    start = Offset(0f, 0f), end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                ),
            )
            .border(1.dp, CardColors.edge, CardShape),
    ) {
        CardTexture(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(profile, photo, 46)
                Spacer(Modifier.weight(1f))
                TapGlyph(CardColors.brass, live, Modifier.size(34.dp), phaseOverride = glyphPhase)
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = profile.name.ifBlank { stringResource(R.string.placeholder_name) },
                style = TextStyles.cardName,
                color = if (profile.name.isBlank()) CardColors.inkMuted.copy(alpha = 0.6f) else CardColors.ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            val role = listOf(profile.title, profile.company).filter { it.isNotBlank() }.joinToString("  ·  ")
            Text(
                text = role.ifBlank { stringResource(R.string.placeholder_title) },
                style = TextStyles.small.copy(fontSize = 13.sp),
                color = CardColors.inkMuted.copy(alpha = if (role.isBlank()) 0.55f else 1f),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(CardColors.edge))
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val link = profile.activeLink
                if (link != null) {
                    PlatformMark(link.platform, CardColors.brass.copy(alpha = 0.14f), CardColors.brass, size = 24.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        link.display, style = TextStyles.bodyMedium.copy(fontSize = 12.5.sp),
                        color = CardColors.ink.copy(alpha = 0.92f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Text(
                        stringResource(R.string.no_active_link), style = TextStyles.small,
                        color = CardColors.inkMuted.copy(alpha = 0.6f), modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text("NEARCARD", style = TextStyles.brand, color = CardColors.brass.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun Avatar(profile: Profile, photo: ImageBitmap?, sizeDp: Int) {
    Box(
        Modifier
            .size(sizeDp.dp)
            .border(1.dp, CardColors.brass.copy(alpha = 0.55f), CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(CardColors.brass.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) {
        if (photo != null) {
            Image(photo, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else if (profile.initials.isBlank()) {
            Icon(Icons.Filled.Person, null, tint = CardColors.brass.copy(alpha = 0.7f), modifier = Modifier.size(22.dp))
        } else {
            Text(
                profile.initials,
                style = TextStyles.wordmark.copy(fontSize = 17.sp, lineHeight = 20.sp),
                color = CardColors.brass,
            )
        }
    }
}

/** Faint engraved arcs and a soft light spot, like brushed metal. */
@Composable
private fun CardTexture(modifier: Modifier) {
    Canvas(modifier) {
        drawRect(
            Brush.radialGradient(
                listOf(CardColors.brass.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.05f), radius = size.width * 0.7f,
            ),
        )
        val c = Offset(size.width * 1.05f, size.height * 1.1f)
        for (i in 1..14) {
            val r = size.width * (0.18f + i * 0.055f)
            drawArc(
                CardColors.brass.copy(alpha = 0.045f), 180f, 90f, false,
                topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2), style = Stroke(1.1f),
            )
        }
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = 0.035f), Color.Transparent),
                start = Offset(size.width * 0.15f, 0f), end = Offset(size.width * 0.6f, size.height),
            ),
        )
    }
}
