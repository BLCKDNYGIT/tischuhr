package app.tischuhr.clock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import app.tischuhr.platform.BatteryState
import app.tischuhr.settings.ClockSettings
import app.tischuhr.theme.ClockColors
import kotlinx.datetime.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Schlichtes Zifferblatt: 60 Minutenstriche, 12 betonte Stundenstriche, Zeiger mit runden Enden. */
@Composable
fun AnalogDial(now: LocalDateTime, showSeconds: Boolean, colors: ClockColors, modifier: Modifier = Modifier) {
    Canvas(modifier) { drawDial(now, showSeconds, colors) }
}

fun DrawScope.drawDial(now: LocalDateTime, showSeconds: Boolean, colors: ClockColors) {
    val r = min(size.width, size.height) / 2f
    val c = center

    // Striche
    for (i in 0 until 60) {
        val hourMark = i % 5 == 0
        val outer = r * 0.98f
        val inner = r * if (hourMark) 0.86f else 0.93f
        val a = angle(i / 60f)
        drawLine(
            color = if (hourMark) colors.time else colors.secondary.copy(alpha = 0.6f),
            start = c + polar(inner, a),
            end = c + polar(outer, a),
            strokeWidth = r * if (hourMark) 0.025f else 0.009f,
            cap = StrokeCap.Round,
        )
    }

    val second = now.second
    val minute = now.minute + if (showSeconds) second / 60f else 0f
    val hour = (now.hour % 12) + minute / 60f

    hand(c, angle(hour / 12f), r * 0.5f, r * 0.05f, colors.time, tail = r * 0.08f)
    hand(c, angle(minute / 60f), r * 0.76f, r * 0.032f, colors.time, tail = r * 0.1f)
    if (showSeconds) {
        hand(c, angle(second / 60f), r * 0.86f, r * 0.012f, colors.accent, tail = r * 0.16f)
    }
    drawCircle(colors.time, radius = r * 0.045f, center = c)
    drawCircle(if (showSeconds) colors.accent else colors.background, radius = r * 0.018f, center = c)
}

private fun DrawScope.hand(c: Offset, a: Float, length: Float, width: Float, color: androidx.compose.ui.graphics.Color, tail: Float) {
    drawLine(color, start = c - polar(tail, a), end = c + polar(length, a), strokeWidth = width, cap = StrokeCap.Round)
}

/** 0 = 12 Uhr, im Uhrzeigersinn, Bruchteil einer Umdrehung -> Bogenmaß für den Bildschirm. */
private fun angle(fraction: Float): Float = (fraction * 2f * PI.toFloat()) - PI.toFloat() / 2f

private fun polar(radius: Float, a: Float) = Offset(cos(a) * radius, sin(a) * radius)

/**
 * Analoge Uhr: im Querformat links zwei Drittel der Breite, im Hochformat die oberen zwei Drittel.
 * Datum und Akku stehen im übrigen Drittel.
 */
@Composable
internal fun AnalogClockLayout(
    now: LocalDateTime,
    settings: ClockSettings,
    battery: BatteryState?,
    colors: ClockColors,
    secondaryStyle: TextStyle,
    landscape: Boolean,
    widthPx: Float,
    heightPx: Float,
) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val shiftRangePx = if (settings.burnInProtection) min(widthPx, heightPx) * 0.025f else 0f
    val shift = rememberBurnInShift(shiftRangePx)

    val dialAreaW = if (landscape) widthPx * 2f / 3f else widthPx
    val dialAreaH = if (landscape) heightPx else heightPx * 2f / 3f
    val dialPx = (min(dialAreaW, dialAreaH) - 2 * shiftRangePx) * 0.92f
    val textAreaW = (if (landscape) widthPx / 3f else widthPx) - 2 * shiftRangePx

    // Im schmalen Drittel des Querformats Wochentag und Datum auf zwei Zeilen.
    val lines = buildList {
        if (settings.showDate) {
            val date = TimeFormatter.date(now.date)
            if (landscape) addAll(date.split(", ")) else add(date)
        }
        if (battery != null && settings.showBattery) add("$BATTERY_MARKER ${battery.percent} %")
    }
    val longest = lines.map { it.replace(BATTERY_MARKER.toString(), "00") }.maxByOrNull { it.length } ?: ""
    val textSize = remember(longest, textAreaW, dialPx, secondaryStyle) {
        val proportional = dialPx / density.density * 0.075f
        if (longest.isEmpty()) {
            proportional.sp
        } else {
            val fit = fitFontSize(measurer, longest, secondaryStyle, textAreaW * 0.9f, heightPx * 0.1f, density)
            min(proportional, fit.value).coerceAtLeast(12f).sp
        }
    }
    val inline = batteryInlineContent(battery, colors)
    val dialDp = with(density) { dialPx.toDp() }

    val shifted = Modifier.offset { IntOffset(shift.value.x.roundToInt(), shift.value.y.roundToInt()) }
    val dial: @Composable (Modifier) -> Unit = { m ->
        Box(m, contentAlignment = Alignment.Center) {
            AnalogDial(now, settings.showSeconds, colors, shifted.size(dialDp))
        }
    }
    val text: @Composable (Modifier, Alignment.Horizontal) -> Unit = { m, align ->
        Column(m.then(shifted), horizontalAlignment = align, verticalArrangement = Arrangement.Center) {
            lines.forEach { line ->
                Text(
                    text = withBatteryIcon(line),
                    inlineContent = inline,
                    style = secondaryStyle.copy(fontSize = textSize),
                    color = colors.secondary,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }

    if (landscape) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            dial(Modifier.weight(2f).fillMaxSize())
            text(Modifier.weight(1f), Alignment.CenterHorizontally)
        }
    } else {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            dial(Modifier.weight(2f).fillMaxWidth())
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                text(Modifier, Alignment.CenterHorizontally)
            }
        }
    }
}
