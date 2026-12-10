package az.nuran.nearcard.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import az.nuran.nearcard.R
import az.nuran.nearcard.data.CardLink
import az.nuran.nearcard.data.Profile
import az.nuran.nearcard.ui.components.BusinessCard
import az.nuran.nearcard.ui.components.PlatformMark
import az.nuran.nearcard.ui.components.QrGlyph
import az.nuran.nearcard.ui.theme.Nearcard
import az.nuran.nearcard.ui.theme.TextStyles

enum class NfcHardware { READY, OFF, UNSUPPORTED }

enum class CardStatus { READY, PAUSED, NFC_OFF, NO_NFC, NO_LINK }

fun cardStatus(profile: Profile, nfc: NfcHardware): CardStatus = when {
    nfc == NfcHardware.UNSUPPORTED -> CardStatus.NO_NFC
    profile.links.isEmpty() -> CardStatus.NO_LINK
    nfc == NfcHardware.OFF -> CardStatus.NFC_OFF
    !profile.sharing -> CardStatus.PAUSED
    else -> CardStatus.READY
}

class HomeActions(
    val onEdit: () -> Unit = {},
    val onAddLink: () -> Unit = {},
    val onSelectLink: (CardLink) -> Unit = {},
    val onToggleSharing: (Boolean) -> Unit = {},
    val onOpenNfcSettings: () -> Unit = {},
    val onShowQr: () -> Unit = {},
)

@Composable
fun HomeScreen(
    profile: Profile,
    photo: ImageBitmap?,
    nfc: NfcHardware,
    actions: HomeActions,
    cardScale: Float = 1f,
    glyphPhase: Float? = null,
) {
    val c = Nearcard.colors
    val status = cardStatus(profile, nfc)
    Column(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.app_name), style = TextStyles.wordmark, color = c.ink)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(5.dp).background(c.accent, CircleShape))
            Spacer(Modifier.weight(1f))
            GhostButton(actions.onEdit) {
                Text(stringResource(R.string.edit), style = TextStyles.bodyMedium)
            }
        }
        Spacer(Modifier.height(26.dp))
        BusinessCard(
            profile, photo, live = status == CardStatus.READY,
            modifier = Modifier.scale(cardScale), glyphPhase = glyphPhase,
        )
        Spacer(Modifier.height(24.dp))
        StatusPanel(status, profile.sharing, actions)
        Spacer(Modifier.height(12.dp))
        if (profile.activeLink != null) {
            QrRow(actions.onShowQr)
            Spacer(Modifier.height(30.dp))
        } else {
            Spacer(Modifier.height(18.dp))
        }
        LinksSection(profile, actions)
        Spacer(Modifier.height(28.dp))
        Text(
            stringResource(R.string.footer), style = TextStyles.small, color = c.inkFaint,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun StatusPanel(status: CardStatus, sharing: Boolean, actions: HomeActions) {
    val c = Nearcard.colors
    val (title, hint) = when (status) {
        CardStatus.READY -> R.string.status_ready to R.string.status_ready_hint
        CardStatus.PAUSED -> R.string.status_paused to R.string.status_paused_hint
        CardStatus.NFC_OFF -> R.string.status_nfc_off to R.string.status_nfc_off_hint
        CardStatus.NO_NFC -> R.string.status_no_nfc to R.string.status_no_nfc_hint
        CardStatus.NO_LINK -> R.string.status_no_link to R.string.status_no_link_hint
    }
    val dot = when (status) {
        CardStatus.READY -> c.positive
        CardStatus.NFC_OFF, CardStatus.NO_NFC -> c.caution
        else -> c.inkFaint
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.surface)
            .border(1.dp, c.hairline, RoundedCornerShape(22.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusDot(dot, pulsing = status == CardStatus.READY)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(title), style = TextStyles.title, color = c.ink)
        }
        Spacer(Modifier.height(6.dp))
        Text(stringResource(hint), style = TextStyles.body, color = c.inkMuted, modifier = Modifier.padding(start = 22.dp))
        when (status) {
            CardStatus.NFC_OFF -> {
                Spacer(Modifier.height(16.dp))
                PrimaryButton(actions.onOpenNfcSettings, Modifier.padding(start = 22.dp)) {
                    Text(stringResource(R.string.open_nfc_settings), style = TextStyles.bodyMedium)
                }
            }
            CardStatus.NO_LINK -> {
                Spacer(Modifier.height(16.dp))
                PrimaryButton(actions.onAddLink, Modifier.padding(start = 22.dp)) {
                    Icon(Icons.Filled.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.add_first_link), style = TextStyles.bodyMedium)
                }
            }
            CardStatus.READY, CardStatus.PAUSED -> {
                Spacer(Modifier.height(14.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.hairline))
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth().padding(start = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.share_toggle), style = TextStyles.bodyMedium, color = c.ink, modifier = Modifier.weight(1f))
                    NearcardSwitch(sharing, actions.onToggleSharing)
                }
            }
            CardStatus.NO_NFC -> Unit
        }
    }
}

@Composable
private fun StatusDot(color: Color, pulsing: Boolean) {
    val t = rememberInfiniteTransition(label = "dot")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "p")
    Box(Modifier.size(10.dp), contentAlignment = Alignment.Center) {
        if (pulsing) {
            Box(
                Modifier.size((10 + 10 * p).dp).clip(CircleShape)
                    .background(color.copy(alpha = 0.35f * (1f - p))),
            )
        }
        Box(Modifier.size(10.dp).background(color, CircleShape))
    }
}

@Composable
private fun QrRow(onClick: () -> Unit) {
    val c = Nearcard.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.surface)
            .border(1.dp, c.hairline, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QrGlyph(c.ink, Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.show_qr), style = TextStyles.bodyMedium, color = c.ink)
            Text(stringResource(R.string.qr_row_hint), style = TextStyles.small, color = c.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.inkFaint)
    }
}

@Composable
private fun LinksSection(profile: Profile, actions: HomeActions) {
    val c = Nearcard.colors
    if (profile.links.isEmpty()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.links_header), style = TextStyles.overline, color = c.inkMuted, modifier = Modifier.weight(1f))
        QuietButton("+  " + stringResource(R.string.add), actions.onAddLink)
    }
    Text(stringResource(R.string.links_hint), style = TextStyles.small, color = c.inkFaint)
    Spacer(Modifier.height(12.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.surface)
            .border(1.dp, c.hairline, RoundedCornerShape(22.dp)),
    ) {
        val activeId = profile.activeLink?.id
        profile.links.forEachIndexed { i, link ->
            if (i > 0) Box(Modifier.padding(start = 72.dp).fillMaxWidth().height(1.dp).background(c.hairline))
            LinkRow(link, link.id == activeId) { actions.onSelectLink(link) }
        }
    }
}

@Composable
private fun LinkRow(link: CardLink, active: Boolean, onClick: () -> Unit) {
    val c = Nearcard.colors
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlatformMark(
            link.platform,
            fill = if (active) c.accent.copy(alpha = 0.14f) else c.surfaceRaised,
            ink = if (active) c.accent else c.ink,
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(link.title, style = TextStyles.bodyMedium, color = c.ink)
            Text(link.display, style = TextStyles.small, color = c.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(10.dp))
        if (active) {
            Text(
                stringResource(R.string.active), style = TextStyles.overline.copy(letterSpacing = TextStyles.overline.letterSpacing * 0.5f),
                color = c.accent,
                modifier = Modifier
                    .border(1.dp, c.accent.copy(alpha = 0.5f), PillShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        } else {
            Box(Modifier.size(18.dp).border(1.5.dp, c.hairline, CircleShape))
        }
    }
}
