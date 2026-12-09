package app.tischuhr.clock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.tischuhr.resources.Res
import app.tischuhr.resources.hand_400
import app.tischuhr.resources.hand_500
import app.tischuhr.resources.hand_700
import app.tischuhr.resources.inter_100
import app.tischuhr.resources.inter_300
import app.tischuhr.resources.inter_400
import app.tischuhr.resources.inter_500
import app.tischuhr.resources.inter_700
import app.tischuhr.resources.mono_100
import app.tischuhr.resources.mono_300
import app.tischuhr.resources.mono_400
import app.tischuhr.resources.mono_500
import app.tischuhr.resources.mono_700
import app.tischuhr.resources.serif_200
import app.tischuhr.resources.serif_300
import app.tischuhr.resources.serif_400
import app.tischuhr.resources.serif_500
import app.tischuhr.resources.serif_700
import app.tischuhr.settings.ClockFont
import app.tischuhr.settings.ClockWeight
import org.jetbrains.compose.resources.Font

/**
 * Bis auf "Standard" werden die Schriften mit der App ausgeliefert (SIL Open Font License),
 * damit sie auf jedem Gerät gleich aussehen. Manche Hersteller ersetzen sonst die
 * Systemschriften (Serif, Monospace) durch ihre eigene Schrift.
 */
/** Vom Nutzer importierte Schrift, falls vorhanden (wird in TischuhrApp gesetzt). */
val LocalCustomFont = staticCompositionLocalOf<FontFamily?> { null }

@Composable
fun ClockFont.fontFamily(): FontFamily = when (this) {
    ClockFont.CUSTOM -> LocalCustomFont.current ?: FontFamily.SansSerif
    ClockFont.STANDARD -> FontFamily.SansSerif
    ClockFont.MODERN -> FontFamily(
        Font(Res.font.inter_100, FontWeight.Thin),
        Font(Res.font.inter_300, FontWeight.Light),
        Font(Res.font.inter_400, FontWeight.Normal),
        Font(Res.font.inter_500, FontWeight.Medium),
        Font(Res.font.inter_700, FontWeight.Bold),
    )
    ClockFont.SERIF -> FontFamily(
        Font(Res.font.serif_200, FontWeight.Thin),
        Font(Res.font.serif_300, FontWeight.Light),
        Font(Res.font.serif_400, FontWeight.Normal),
        Font(Res.font.serif_500, FontWeight.Medium),
        Font(Res.font.serif_700, FontWeight.Bold),
    )
    ClockFont.MONO -> FontFamily(
        Font(Res.font.mono_100, FontWeight.Thin),
        Font(Res.font.mono_300, FontWeight.Light),
        Font(Res.font.mono_400, FontWeight.Normal),
        Font(Res.font.mono_500, FontWeight.Medium),
        Font(Res.font.mono_700, FontWeight.Bold),
    )
    // Dancing Script gibt es erst ab Normal; Dünn und Leicht nutzen diese Stärke.
    ClockFont.HANDWRITING -> FontFamily(
        Font(Res.font.hand_400, FontWeight.Thin),
        Font(Res.font.hand_400, FontWeight.Light),
        Font(Res.font.hand_400, FontWeight.Normal),
        Font(Res.font.hand_500, FontWeight.Medium),
        Font(Res.font.hand_700, FontWeight.Bold),
    )
}

fun ClockWeight.fontWeight(): FontWeight = when (this) {
    ClockWeight.THIN -> FontWeight.Thin
    ClockWeight.LIGHT -> FontWeight.Light
    ClockWeight.REGULAR -> FontWeight.Normal
    ClockWeight.MEDIUM -> FontWeight.Medium
    ClockWeight.BOLD -> FontWeight.Bold
}
