package app.tischuhr.clock

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.tischuhr.platform.WeatherKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Schlichte Wettersymbole als Linienzeichnung in einer Farbe. */
fun DrawScope.drawWeather(kind: WeatherKind, color: Color) {
    val s = min(size.width, size.height)
    val stroke = Stroke(width = s * 0.08f, cap = StrokeCap.Round)
    val c = center

    fun sun(center: Offset, r: Float, rays: Boolean = true) {
        drawCircle(color, radius = r, center = center, style = stroke)
        if (rays) {
            for (i in 0 until 8) {
                val a = i * PI.toFloat() / 4f
                val d = Offset(cos(a), sin(a))
                drawLine(color, center + d * (r * 1.45f), center + d * (r * 1.9f), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
            }
        }
    }

    fun cloud(topLeft: Offset, w: Float) {
        val h = w * 0.55f
        val p = Path().apply {
            moveTo(topLeft.x + w * 0.2f, topLeft.y + h)
            lineTo(topLeft.x + w * 0.82f, topLeft.y + h)
            arcTo(androidx.compose.ui.geometry.Rect(topLeft.x + w * 0.64f, topLeft.y + h * 0.38f, topLeft.x + w, topLeft.y + h), 90f, -180f, false)
            arcTo(androidx.compose.ui.geometry.Rect(topLeft.x + w * 0.28f, topLeft.y, topLeft.x + w * 0.78f, topLeft.y + h * 0.82f), -10f, -150f, false)
            arcTo(androidx.compose.ui.geometry.Rect(topLeft.x, topLeft.y + h * 0.36f, topLeft.x + w * 0.4f, topLeft.y + h), -90f, -180f, false)
            close()
        }
        drawPath(p, color, style = stroke)
    }

    when (kind) {
        WeatherKind.CLEAR -> sun(c, s * 0.2f)
        WeatherKind.PARTLY_CLOUDY -> {
            sun(Offset(c.x - s * 0.14f, c.y - s * 0.14f), s * 0.14f)
            cloud(Offset(c.x - s * 0.3f, c.y - s * 0.08f), s * 0.75f)
        }
        WeatherKind.CLOUDY -> cloud(Offset(c.x - s * 0.42f, c.y - s * 0.25f), s * 0.84f)
        WeatherKind.FOG -> for (i in 0 until 3) {
            val y = c.y - s * 0.22f + i * s * 0.22f
            drawLine(color, Offset(c.x - s * 0.38f, y), Offset(c.x + s * 0.38f, y), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
        }
        WeatherKind.RAIN, WeatherKind.SNOW, WeatherKind.THUNDER -> {
            cloud(Offset(c.x - s * 0.42f, c.y - s * 0.42f), s * 0.84f)
            val y = c.y + s * 0.16f
            when (kind) {
                WeatherKind.RAIN -> for (i in -1..1) {
                    val x = c.x + i * s * 0.2f
                    drawLine(color, Offset(x + s * 0.04f, y), Offset(x - s * 0.04f, y + s * 0.2f), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
                }
                WeatherKind.SNOW -> for (i in -1..1) {
                    drawCircle(color, radius = s * 0.045f, center = Offset(c.x + i * s * 0.2f, y + s * 0.1f))
                }
                else -> {
                    val p = Path().apply {
                        moveTo(c.x + s * 0.04f, y - s * 0.02f)
                        lineTo(c.x - s * 0.08f, y + s * 0.15f)
                        lineTo(c.x + s * 0.04f, y + s * 0.15f)
                        lineTo(c.x - s * 0.06f, y + s * 0.32f)
                    }
                    drawPath(p, color, style = Stroke(width = s * 0.07f, cap = StrokeCap.Round))
                }
            }
        }
    }
}

