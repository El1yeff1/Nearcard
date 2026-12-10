package az.nuran.nearcard.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.max

/**
 * Tap indicator: a dot with three arcs. While [live] a soft wave travels
 * outward through the arcs and a faint ring ripples beyond them.
 */
@Composable
fun TapGlyph(color: Color, live: Boolean, modifier: Modifier = Modifier, phaseOverride: Float? = null) {
    val transition = rememberInfiniteTransition(label = "tap")
    val animated by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    val phase = phaseOverride ?: animated
    Canvas(modifier) {
        val s = size.minDimension
        val stroke = s * 0.065f
        val origin = Offset(size.width * 0.22f, size.height / 2f)
        drawCircle(color, radius = stroke * 0.95f, center = origin)
        for (i in 0 until 3) {
            val r = s * (0.22f + i * 0.17f)
            val alpha = if (live) {
                val d = (phase * 1.6f - i * 0.28f)
                val wave = if (d in 0f..1f) (1f - kotlin.math.abs(d - 0.35f) / 0.65f).coerceIn(0f, 1f) else 0f
                0.35f + 0.65f * wave
            } else 0.35f
            drawArc(
                color = color.copy(alpha = color.alpha * alpha),
                startAngle = -48f, sweepAngle = 96f, useCenter = false,
                topLeft = Offset(origin.x - r, origin.y - r), size = Size(r * 2, r * 2),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        if (live) {
            val rr = s * (0.25f + phase * 0.75f)
            drawCircle(
                color = color.copy(alpha = color.alpha * 0.22f * (1f - phase)),
                radius = rr, center = origin, style = Stroke(width = max(1f, stroke * 0.5f)),
            )
        }
    }
}

/** A small square QR-style glyph. */
@Composable
fun QrGlyph(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        val u = s / 7f
        val st = Stroke(width = u * 0.9f)
        fun finder(x: Float, y: Float) {
            drawRoundRect(color, Offset(x + u * 0.45f, y + u * 0.45f), Size(u * 2.1f, u * 2.1f), CornerRadius(u * 0.6f), style = st)
        }
        finder(0f, 0f); finder(4f * u, 0f); finder(0f, 4f * u)
        drawRoundRect(color, Offset(4.4f * u, 4.4f * u), Size(u * 1.1f, u * 1.1f), CornerRadius(u * 0.3f))
        drawRoundRect(color, Offset(5.9f * u, 5.9f * u), Size(u * 1.1f, u * 1.1f), CornerRadius(u * 0.3f))
        drawRoundRect(color, Offset(5.9f * u, 4.4f * u), Size(u * 1.1f, u * 1.1f), CornerRadius(u * 0.3f))
    }
}
