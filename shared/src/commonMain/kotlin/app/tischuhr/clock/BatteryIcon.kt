package app.tischuhr.clock

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** Breite zu Höhe des Symbols. */
const val BATTERY_ICON_ASPECT = 1.55f

/**
 * Schlichtes, liegendes Batteriesymbol: Umriss mit Pluspol, Füllung nach Ladestand.
 * Beim Laden ein Blitz in der Mitte, aus der Füllung ausgespart, damit er immer sichtbar ist.
 */
@Composable
fun BatteryIcon(percent: Int, charging: Boolean, color: Color, background: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) { drawBattery(percent, charging, color, background) }
}

fun DrawScope.drawBattery(percent: Int, charging: Boolean, color: Color, background: Color) {
    val h = size.height * 0.7f
    val top = (size.height - h) / 2f
    val stroke = (h * 0.1f).coerceAtLeast(1f)
    val nubW = size.width * 0.07f
    val bodyW = size.width - nubW - stroke
    val left = stroke / 2f
    val radius = CornerRadius(h * 0.18f)

    // Umriss
    drawRoundRect(
        color = color,
        topLeft = Offset(left, top + stroke / 2f),
        size = Size(bodyW, h - stroke),
        cornerRadius = radius,
        style = Stroke(width = stroke),
    )
    // Pluspol
    val nubH = h * 0.4f
    drawRoundRect(
        color = color,
        topLeft = Offset(left + bodyW + stroke * 0.3f, top + (h - nubH) / 2f),
        size = Size(nubW, nubH),
        cornerRadius = CornerRadius(nubW * 0.4f),
    )
    // Füllung
    val gap = stroke * 1.1f
    val innerLeft = left + stroke / 2f + gap
    val innerTop = top + stroke + gap
    val innerW = bodyW - stroke - 2 * gap
    val innerH = h - 2 * stroke - 2 * gap
    val fillW = innerW * (percent.coerceIn(0, 100) / 100f)
    if (fillW > 0f) {
        drawRoundRect(
            color = color,
            topLeft = Offset(innerLeft, innerTop),
            size = Size(fillW, innerH),
            cornerRadius = CornerRadius(radius.x * 0.5f),
        )
    }
    if (charging) {
        val cx = left + bodyW / 2f
        val cy = top + h / 2f
        val bh = h * 0.92f
        val bw = bh * 0.62f
        val x0 = cx - bw / 2f
        val y0 = cy - bh / 2f
        // Aufrechter Blitz, Punkte im Einheitsquadrat
        val points = listOf(0.5f to 0f, 0.12f to 0.56f, 0.44f to 0.56f, 0.5f to 1f, 0.88f to 0.44f, 0.56f to 0.44f)
        val bolt = Path().apply {
            points.forEachIndexed { i, (px, py) ->
                if (i == 0) moveTo(x0 + px * bw, y0 + py * bh) else lineTo(x0 + px * bw, y0 + py * bh)
            }
            close()
        }
        // Rand in Hintergrundfarbe, damit der Blitz sich von der Füllung abhebt.
        drawPath(bolt, background, style = Stroke(width = stroke * 1.8f))
        drawPath(bolt, color)
    }
}
