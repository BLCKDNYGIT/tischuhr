package app.tischuhr.clock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.tischuhr.settings.ClockSettings
import app.tischuhr.theme.ClockColors
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

private val baseTimeStyle = TextStyle(
    fontFeatureSettings = "tnum",
    letterSpacing = (-0.02).em,
    textAlign = TextAlign.Center,
)
internal val baseSecondaryStyle = TextStyle(
    fontWeight = FontWeight.Normal,
    fontFeatureSettings = "tnum",
    textAlign = TextAlign.Center,
)

internal const val BATTERY_MARKER = '\uE000'
private const val BATTERY_ID = "battery"
private const val WEATHER_ID = "weather"

internal fun withBatteryIcon(line: String): AnnotatedString = buildAnnotatedString {
    for (ch in line) {
        when (ch) {
            BATTERY_MARKER -> appendInlineContent(BATTERY_ID, "Akku")
            WEATHER_MARKER -> appendInlineContent(WEATHER_ID, "Wetter")
            else -> append(ch)
        }
    }
}

/** Die Uhr: füllt die verfügbare Fläche, egal ob Smartphone, Tablet, Foldable oder Splitscreen. */
@Composable
fun ClockScreen(
    now: LocalDateTime,
    settings: ClockSettings,
    info: InfoData,
    colors: ClockColors,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(colors.background)) {
        if (settings.showNotificationDot && info.notificationCount > 0) {
            NotificationDot(colors, Modifier.align(Alignment.TopEnd))
        }
        BoxWithConstraints(
            Modifier.fillMaxSize().safeDrawingPadding().padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            val density = LocalDensity.current
            val measurer = rememberTextMeasurer()
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()
            val landscape = maxWidth > maxHeight

            val family = settings.font.fontFamily()
            val timeStyle = remember(family, settings.weight) {
                baseTimeStyle.copy(fontFamily = family, fontWeight = settings.weight.fontWeight())
            }
            val secondaryStyle = remember(family) { baseSecondaryStyle.copy(fontFamily = family) }

            if (settings.analog) {
                AnalogClockLayout(now, settings, info, colors, secondaryStyle, landscape, widthPx, heightPx)
                return@BoxWithConstraints
            }

            val time = TimeFormatter.time(now, settings.use24Hour, settings.showSeconds)
            val secondaryLines = infoLines(
                now, settings, info,
                layout = if (landscape) InfoLayout.WIDE else InfoLayout.TALL,
                includeAmPm = true,
            )
            val hasSecondary = secondaryLines.isNotEmpty()

            // Einbrennschutz braucht ein wenig Spielraum zum Verschieben.
            val shiftRangePx = if (settings.burnInProtection) min(widthPx, heightPx) * 0.025f else 0f

            val timeMaxW = (widthPx - 2 * shiftRangePx) * 0.94f
            val timeMaxH = heightPx * when {
                !hasSecondary -> 0.85f
                landscape -> 0.68f
                else -> 0.5f
            }
            val timeSample = TimeFormatter.layoutSample(time)
            val timeSize = remember(timeSample, timeMaxW, timeMaxH, timeStyle, settings.size) {
                (fitFontSize(measurer, timeSample, timeStyle, timeMaxW, timeMaxH, density).value * settings.size.scale).sp
            }

            // Nebentext proportional zur Uhrzeit, aber so, dass jede Zeile in die Breite passt.
            // Für die Größenberechnung steht das Symbol als zwei Ziffern Platz.
            val longestLine = secondaryLines.map(::measurable).maxByOrNull { it.length } ?: ""
            val secondarySize = remember(longestLine, timeSize, timeMaxW, secondaryStyle, settings.size) {
                val proportional = timeSize.value * 0.14f
                if (longestLine.isEmpty()) {
                    proportional.sp
                } else {
                    val fit = fitFontSize(measurer, longestLine, secondaryStyle, timeMaxW, heightPx * 0.12f, density)
                    (min(proportional, fit.value).coerceAtLeast(12f) + settings.size.secondaryExtraSp).sp
                }
            }

            val shift = rememberBurnInShift(shiftRangePx)

            Column(
                modifier = Modifier.offset {
                    IntOffset(shift.value.x.roundToInt(), shift.value.y.roundToInt())
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = time,
                    style = timeStyle.copy(fontSize = timeSize, lineHeight = timeSize),
                    color = colors.time,
                    maxLines = 1,
                    softWrap = false,
                )
                if (hasSecondary) {
                    Spacer(Modifier.height(with(density) { (secondarySize.toPx() * 0.4f).toDp() }))
                    val inline = infoInlineContent(info, colors)
                    secondaryLines.forEach { line ->
                        Text(
                            text = withBatteryIcon(line),
                            inlineContent = inline,
                            style = secondaryStyle.copy(fontSize = secondarySize),
                            color = colors.secondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

/** Verschiebt die Anzeige jede Minute zufällig um bis zu [rangePx] (Einbrennschutz). */
@Composable
internal fun rememberBurnInShift(rangePx: Float): Animatable<Offset, AnimationVector2D> {
    val shift = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    LaunchedEffect(rangePx) {
        if (rangePx == 0f) {
            shift.animateTo(Offset.Zero)
            return@LaunchedEffect
        }
        while (true) {
            delay(60_000)
            val target = Offset(
                Random.nextFloat() * 2 * rangePx - rangePx,
                Random.nextFloat() * 2 * rangePx - rangePx,
            )
            shift.animateTo(target, tween(durationMillis = 4_000))
        }
    }
    return shift
}

internal fun infoInlineContent(info: InfoData, colors: ClockColors): Map<String, InlineTextContent> = buildMap {
    info.battery?.let {
        put(
            BATTERY_ID,
            InlineTextContent(Placeholder((BATTERY_ICON_ASPECT * 1.1f).em, 1.1.em, PlaceholderVerticalAlign.TextCenter)) { _ ->
                BatteryIcon(it.percent, it.charging, colors.secondary, colors.background, Modifier.fillMaxSize())
            },
        )
    }
    info.weather?.let { w ->
        put(
            WEATHER_ID,
            InlineTextContent(Placeholder(1.25.em, 1.15.em, PlaceholderVerticalAlign.TextCenter)) { _ ->
                Canvas(Modifier.fillMaxSize()) { drawWeather(w.kind, colors.secondary) }
            },
        )
    }
}

/** Dezenter Punkt oben rechts, wenn ungelesene Benachrichtigungen da sind. */
@Composable
private fun NotificationDot(colors: ClockColors, modifier: Modifier) {
    Canvas(modifier.safeDrawingPadding().padding(20.dp).size(10.dp)) {
        drawCircle(colors.secondary)
    }
}
