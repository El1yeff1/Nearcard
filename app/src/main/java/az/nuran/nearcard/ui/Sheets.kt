package az.nuran.nearcard.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import az.nuran.nearcard.R
import az.nuran.nearcard.data.CardLink
import az.nuran.nearcard.data.LinkNormalizer
import az.nuran.nearcard.data.Platform
import az.nuran.nearcard.data.Profile
import az.nuran.nearcard.ui.components.QrCode
import az.nuran.nearcard.ui.theme.Nearcard
import az.nuran.nearcard.ui.theme.TextStyles

@Composable
fun QrSheetContent(profile: Profile) {
    val c = Nearcard.colors
    val link = profile.activeLink ?: return
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp).padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(profile.name.ifBlank { link.title }, style = TextStyles.wordmark, color = c.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(link.display, style = TextStyles.small, color = c.inkMuted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Box(
            Modifier
                .fillMaxWidth(0.82f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFFBFAF7))
                .padding(22.dp),
        ) {
            QrCode(link.url, Color(0xFF0E1624), Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(18.dp))
        Text(stringResource(R.string.qr_hint), style = TextStyles.body, color = c.inkMuted, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinkEditorContent(
    initial: CardLink?,
    onSave: (Platform, String, String) -> Unit,
    onDelete: (() -> Unit)?,
    onCancel: () -> Unit,
) {
    val c = Nearcard.colors
    var platform by rememberSaveable { mutableStateOf(initial?.platform ?: Platform.LINKEDIN) }
    var input by rememberSaveable { mutableStateOf(initial?.url ?: "") }
    var label by rememberSaveable { mutableStateOf(initial?.label ?: "") }
    var touched by rememberSaveable { mutableStateOf(initial != null) }
    val result = LinkNormalizer.normalize(platform, input)

    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 24.dp)) {
        Text(
            stringResource(if (initial == null) R.string.new_link else R.string.edit_link),
            style = TextStyles.wordmark, color = c.ink,
        )
        Spacer(Modifier.height(18.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Platform.entries.forEach { p ->
                val selected = p == platform
                Text(
                    if (p == Platform.CUSTOM) stringResource(R.string.link_input_url) else p.brand,
                    style = TextStyles.bodyMedium,
                    color = if (selected) c.background else c.ink,
                    modifier = Modifier
                        .clip(PillShape)
                        .background(if (selected) c.ink else Color.Transparent)
                        .border(1.dp, if (selected) c.ink else c.hairline, PillShape)
                        .clickable { platform = p }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        val inputLabel = when {
            platform == Platform.WHATSAPP -> R.string.link_input_phone
            platform.takesUsername -> R.string.link_input_username
            else -> R.string.link_input_url
        }
        val error = (result as? LinkNormalizer.Result.Error)?.takeIf { touched && input.isNotEmpty() }?.let {
            when (it.reason) {
                LinkNormalizer.Reason.EMPTY -> stringResource(R.string.error_empty)
                LinkNormalizer.Reason.INVALID -> stringResource(R.string.error_invalid)
                LinkNormalizer.Reason.WRONG_PLATFORM -> stringResource(R.string.error_wrong_platform, platform.brand)
                LinkNormalizer.Reason.TOO_LONG -> stringResource(R.string.error_too_long)
            }
        }
        val ok = result as? LinkNormalizer.Result.Ok
        NearcardField(
            value = input, onChange = { input = it; touched = true },
            label = stringResource(inputLabel), modifier = Modifier.fillMaxWidth(),
            isError = error != null,
            supporting = error ?: ok?.let { stringResource(R.string.link_preview) + ":  " + LinkNormalizer.display(it.url) },
            keyboardType = if (platform == Platform.WHATSAPP) KeyboardType.Phone else KeyboardType.Uri,
        )
        if (platform == Platform.CUSTOM || platform == Platform.WEBSITE) {
            Spacer(Modifier.height(10.dp))
            NearcardField(label, { label = it }, stringResource(R.string.link_label), Modifier.fillMaxWidth(), capitalize = true)
        }
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onDelete != null) {
                QuietButton(stringResource(R.string.delete), onDelete)
            }
            Spacer(Modifier.weight(1f))
            GhostButton(onCancel) { Text(stringResource(R.string.cancel), style = TextStyles.bodyMedium) }
            Spacer(Modifier.width(10.dp))
            PrimaryButton(onClick = { ok?.let { onSave(platform, it.url, label.trim()) } }, enabled = ok != null) {
                Text(stringResource(R.string.save), style = TextStyles.bodyMedium)
            }
        }
    }
}

/** Full-screen confirmation shown when a reader finished reading the card. */
@Composable
fun TapConfirmation(key: Long, onFinished: () -> Unit, staticProgress: Float? = null) {
    val c = Nearcard.colors
    val progress = remember(key) { Animatable(staticProgress ?: 0f) }
    val fade = remember(key) { Animatable(if (staticProgress != null) 1f else 0f) }
    LaunchedEffect(key) {
        if (staticProgress != null) return@LaunchedEffect
        fade.animateTo(1f, tween(180))
        progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        kotlinx.coroutines.delay(900)
        fade.animateTo(0f, tween(300))
        onFinished()
    }
    val a = fade.value
    Box(
        Modifier.fillMaxSize().background(c.background.copy(alpha = 0.97f * a)).clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(112.dp)) {
                val p = progress.value
                val s = size.minDimension
                val stroke = s * 0.035f
                drawCircle(c.accent.copy(alpha = 0.12f * a), radius = s / 2 * (0.6f + 0.4f * p))
                drawArc(
                    c.accent.copy(alpha = a), -90f, 360f * p, false,
                    topLeft = Offset(stroke, stroke), size = Size(s - 2 * stroke, s - 2 * stroke),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                val check = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
                if (check > 0f) {
                    val p1 = Offset(s * 0.31f, s * 0.52f)
                    val p2 = Offset(s * 0.45f, s * 0.65f)
                    val p3 = Offset(s * 0.70f, s * 0.38f)
                    val path = Path().apply {
                        moveTo(p1.x, p1.y)
                        val first = (check / 0.4f).coerceAtMost(1f)
                        lineTo(p1.x + (p2.x - p1.x) * first, p1.y + (p2.y - p1.y) * first)
                        if (check > 0.4f) {
                            val second = (check - 0.4f) / 0.6f
                            lineTo(p2.x + (p3.x - p2.x) * second, p2.y + (p3.y - p2.y) * second)
                        }
                    }
                    drawPath(path, c.accent.copy(alpha = a), style = Stroke(stroke * 1.3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.tap_done), style = TextStyles.display, color = c.ink.copy(alpha = a))
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.tap_done_hint), style = TextStyles.body, color = c.inkMuted.copy(alpha = a))
        }
    }
}
