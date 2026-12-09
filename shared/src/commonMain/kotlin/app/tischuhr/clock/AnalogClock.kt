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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import app.tischuhr.platform.BatteryState
import app.tischuhr.settings.ClockSettings
import app.tischuhr.settings.DialStyle
import app.tischuhr.theme.ClockColors
import kotlinx.datetime.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Zeichnet das Zifferblatt im gewählten [style]. Ziffern nutzen die gewählte Schriftart. */
@Composable
fun AnalogDial(
    now: LocalDateTime,
    showSeconds: Boolean,
    colors: ClockColors,
    style: DialStyle,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier) { drawDial(now, showSeconds, colors, style, measurer, fontFamily) }
}

fun DrawScope.drawDial(
    now: LocalDateTime,
    showSeconds: Boolean,
    colors: ClockColors,
    style: DialStyle,
    measurer: TextMeasurer,
    fontFamily: FontFamily,
) {
    val r = min(size.width, size.height) / 2f
    val c = center

    when (style) {
        DialStyle.CLASSIC -> for (i in 0 until 60) {
            val hourMark = i % 5 == 0
            tick(c, i / 60f, r * if (hourMark) 0.86f else 0.93f, r * 0.98f, r * if (hourMark) 0.025f else 0.009f,
                if (hourMark) colors.time else colors.secondary.copy(alpha = 0.6f))
        }
        DialStyle.PURE -> Unit
        DialStyle.LINES -> for (i in 0 until 12) {
            val cardinal = i % 3 == 0
            tick(c, i / 12f, r * if (cardinal) 0.8f else 0.88f, r * 0.97f, r * if (cardinal) 0.032f else 0.02f,
                if (cardinal) colors.time else colors.secondary)
        }
        DialStyle.ROMAN -> for (i in 0 until 12) {
            val cardinal = i % 3 == 0
            numeral(c, i / 12f, r * 0.8f, ROMAN[i], r * if (cardinal) 0.17f else 0.12f,
                if (cardinal) colors.time else colors.secondary, measurer, fontFamily, FontWeight.Light)
        }
        DialStyle.NUMBERS -> listOf(0 to "12", 3 to "3", 6 to "6", 9 to "9").forEach { (i, label) ->
            numeral(c, i / 12f, r * 0.8f, label, r * 0.24f, colors.time, measurer, fontFamily, FontWeight.Normal)
        }
        DialStyle.DOTS -> for (i in 0 until 12) {
            val cardinal = i % 3 == 0
            drawCircle(
                if (cardinal) colors.time else colors.secondary,
                radius = r * if (cardinal) 0.035f else 0.022f,
                center = c + polar(r * 0.9f, angle(i / 12f)),
            )
        }
        DialStyle.RING -> {
            drawCircle(colors.secondary.copy(alpha = 0.35f), radius = r * 0.95f, center = c, style = Stroke(r * 0.012f))
            val minuteFraction = (now.minute + now.second / 60f) / 60f
            drawArc(
                color = colors.time,
                startAngle = -90f,
                sweepAngle = 360f * minuteFraction,
                useCenter = false,
                topLeft = c - Offset(r * 0.95f, r * 0.95f),
                size = Size(r * 1.9f, r * 1.9f),
                style = Stroke(r * 0.035f, cap = StrokeCap.Round),
            )
        }
        DialStyle.BAUHAUS -> for (i in 0 until 12 step 3) {
            tick(c, i / 12f, r * 0.84f, r * 0.96f, r * 0.06f, colors.time, StrokeCap.Butt)
        }
    }

    val second = now.second
    val minute = now.minute + if (showSeconds) second / 60f else 0f
    val hour = (now.hour % 12) + minute / 60f

    if (style == DialStyle.BAUHAUS) {
        hand(c, angle(hour / 12f), r * 0.42f, r * 0.1f, colors.time, tail = 0f, cap = StrokeCap.Butt)
        hand(c, angle(minute / 60f), r * 0.66f, r * 0.07f, colors.time, tail = 0f, cap = StrokeCap.Butt)
        if (showSeconds) drawCircle(colors.accent, radius = r * 0.04f, center = c + polar(r * 0.76f, angle(second / 60f)))
        drawCircle(colors.background, radius = r * 0.03f, center = c)
        return
    }

    val (hourLen, minuteLen) = if (style == DialStyle.PURE) 0.58f to 0.88f else 0.5f to 0.76f
    hand(c, angle(hour / 12f), r * hourLen, r * 0.05f, colors.time, tail = r * 0.08f)
    hand(c, angle(minute / 60f), r * minuteLen, r * 0.032f, colors.time, tail = r * 0.1f)
    if (showSeconds) {
        hand(c, angle(second / 60f), r * 0.86f, r * 0.012f, colors.accent, tail = r * 0.16f)
    }
    drawCircle(colors.time, radius = r * 0.045f, center = c)
    drawCircle(if (showSeconds) colors.accent else colors.background, radius = r * 0.018f, center = c)
}

private val ROMAN = listOf("XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI")

private fun DrawScope.tick(
    c: Offset, fraction: Float, inner: Float, outer: Float, width: Float, color: Color, cap: StrokeCap = StrokeCap.Round,
) {
    val a = angle(fraction)
    drawLine(color, start = c + polar(inner, a), end = c + polar(outer, a), strokeWidth = width, cap = cap)
}

/** Ziffer aufrecht, mittig auf dem Radius [radius]; Größe in Pixeln. */
private fun DrawScope.numeral(
    c: Offset, fraction: Float, radius: Float, text: String, sizePx: Float, color: Color,
    measurer: TextMeasurer, fontFamily: FontFamily, weight: FontWeight,
) {
    val layout = measurer.measure(
        text,
        TextStyle(fontFamily = fontFamily, fontWeight = weight, fontSize = (sizePx / density).sp, color = color),
    )
    val p = c + polar(radius, angle(fraction))
    drawText(layout, topLeft = Offset(p.x - layout.size.width / 2f, p.y - layout.size.height / 2f))
}

private fun DrawScope.hand(
    c: Offset, a: Float, length: Float, width: Float, color: Color, tail: Float, cap: StrokeCap = StrokeCap.Round,
) {
    drawLine(color, start = c - polar(tail, a), end = c + polar(length, a), strokeWidth = width, cap = cap)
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
    val dialPx = (min(dialAreaW, dialAreaH) - 2 * shiftRangePx) * 0.92f * settings.size.scale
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
    val textSize = remember(longest, textAreaW, dialPx, secondaryStyle, settings.size) {
        val proportional = dialPx / density.density * 0.075f
        if (longest.isEmpty()) {
            proportional.sp
        } else {
            val fit = fitFontSize(measurer, longest, secondaryStyle, textAreaW * 0.9f, heightPx * 0.1f, density)
            (min(proportional, fit.value).coerceAtLeast(12f) + settings.size.secondaryExtraSp).sp
        }
    }
    val inline = batteryInlineContent(battery, colors)
    val dialDp = with(density) { dialPx.toDp() }

    val shifted = Modifier.offset { IntOffset(shift.value.x.roundToInt(), shift.value.y.roundToInt()) }
    val dial: @Composable (Modifier) -> Unit = { m ->
        Box(m, contentAlignment = Alignment.Center) {
            AnalogDial(now, settings.showSeconds, colors, settings.dial, secondaryStyle.fontFamily ?: FontFamily.Default, shifted.size(dialDp))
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
