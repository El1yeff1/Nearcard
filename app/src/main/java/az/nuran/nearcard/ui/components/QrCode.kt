package az.nuran.nearcard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

fun encodeQr(content: String): BitMatrix =
    QRCodeWriter().encode(
        content, BarcodeFormat.QR_CODE, 0, 0,
        mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 0),
    )

/** QR code with rounded modules and softened finder patterns. */
@Composable
fun QrCode(content: String, color: Color, modifier: Modifier = Modifier) {
    val matrix = remember(content) { encodeQr(content) }
    Canvas(modifier) {
        val n = matrix.width
        val cell = size.minDimension / n
        fun inFinder(x: Int, y: Int) =
            (x < 7 && y < 7) || (x >= n - 7 && y < 7) || (x < 7 && y >= n - 7)
        for (y in 0 until n) for (x in 0 until n) {
            if (!matrix.get(x, y) || inFinder(x, y)) continue
            drawRoundRect(
                color, Offset(x * cell + cell * 0.08f, y * cell + cell * 0.08f),
                Size(cell * 0.84f, cell * 0.84f), CornerRadius(cell * 0.3f),
            )
        }
        fun finder(fx: Int, fy: Int) {
            val o = Offset(fx * cell, fy * cell)
            drawRoundRect(color, o + Offset(cell * 0.5f, cell * 0.5f), Size(cell * 6f, cell * 6f), CornerRadius(cell * 1.8f), style = Stroke(cell))
            drawRoundRect(color, o + Offset(cell * 2f, cell * 2f), Size(cell * 3f, cell * 3f), CornerRadius(cell * 0.9f))
        }
        finder(0, 0); finder(n - 7, 0); finder(0, n - 7)
    }
}
