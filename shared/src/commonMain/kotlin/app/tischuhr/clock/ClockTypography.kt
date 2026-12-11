package app.tischuhr.clock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.tischuhr.resources.Res
import app.tischuhr.resources.bebas_400
import app.tischuhr.resources.comfortaa_300
import app.tischuhr.resources.comfortaa_400
import app.tischuhr.resources.comfortaa_500
import app.tischuhr.resources.comfortaa_700
import app.tischuhr.resources.lobster_400
import app.tischuhr.resources.merriweather_300
import app.tischuhr.resources.merriweather_400
import app.tischuhr.resources.merriweather_500
import app.tischuhr.resources.merriweather_700
import app.tischuhr.resources.montserrat_100
import app.tischuhr.resources.montserrat_300
import app.tischuhr.resources.montserrat_400
import app.tischuhr.resources.montserrat_500
import app.tischuhr.resources.montserrat_700
import app.tischuhr.resources.nunito_200
import app.tischuhr.resources.nunito_300
import app.tischuhr.resources.nunito_400
import app.tischuhr.resources.nunito_500
import app.tischuhr.resources.nunito_700
import app.tischuhr.resources.orbitron_400
import app.tischuhr.resources.orbitron_500
import app.tischuhr.resources.orbitron_700
import app.tischuhr.resources.oswald_200
import app.tischuhr.resources.oswald_300
import app.tischuhr.resources.oswald_400
import app.tischuhr.resources.oswald_500
import app.tischuhr.resources.oswald_700
import app.tischuhr.resources.pixel_400
import app.tischuhr.resources.playfair_400
import app.tischuhr.resources.playfair_500
import app.tischuhr.resources.playfair_700
import app.tischuhr.resources.poppins_100
import app.tischuhr.resources.poppins_300
import app.tischuhr.resources.poppins_400
import app.tischuhr.resources.poppins_500
import app.tischuhr.resources.poppins_700
import app.tischuhr.resources.raleway_100
import app.tischuhr.resources.raleway_300
import app.tischuhr.resources.raleway_400
import app.tischuhr.resources.raleway_500
import app.tischuhr.resources.raleway_700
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
    ClockFont.MONTSERRAT -> FontFamily(
        Font(Res.font.montserrat_100, FontWeight.Thin),
        Font(Res.font.montserrat_300, FontWeight.Light),
        Font(Res.font.montserrat_400, FontWeight.Normal),
        Font(Res.font.montserrat_500, FontWeight.Medium),
        Font(Res.font.montserrat_700, FontWeight.Bold),
    )
    ClockFont.POPPINS -> FontFamily(
        Font(Res.font.poppins_100, FontWeight.Thin),
        Font(Res.font.poppins_300, FontWeight.Light),
        Font(Res.font.poppins_400, FontWeight.Normal),
        Font(Res.font.poppins_500, FontWeight.Medium),
        Font(Res.font.poppins_700, FontWeight.Bold),
    )
    ClockFont.RALEWAY -> FontFamily(
        Font(Res.font.raleway_100, FontWeight.Thin),
        Font(Res.font.raleway_300, FontWeight.Light),
        Font(Res.font.raleway_400, FontWeight.Normal),
        Font(Res.font.raleway_500, FontWeight.Medium),
        Font(Res.font.raleway_700, FontWeight.Bold),
    )
    ClockFont.OSWALD -> FontFamily(
        Font(Res.font.oswald_200, FontWeight.Thin),
        Font(Res.font.oswald_300, FontWeight.Light),
        Font(Res.font.oswald_400, FontWeight.Normal),
        Font(Res.font.oswald_500, FontWeight.Medium),
        Font(Res.font.oswald_700, FontWeight.Bold),
    )
    ClockFont.NUNITO -> FontFamily(
        Font(Res.font.nunito_200, FontWeight.Thin),
        Font(Res.font.nunito_300, FontWeight.Light),
        Font(Res.font.nunito_400, FontWeight.Normal),
        Font(Res.font.nunito_500, FontWeight.Medium),
        Font(Res.font.nunito_700, FontWeight.Bold),
    )
    ClockFont.PLAYFAIR -> FontFamily(
        Font(Res.font.playfair_400, FontWeight.Thin),
        Font(Res.font.playfair_400, FontWeight.Light),
        Font(Res.font.playfair_400, FontWeight.Normal),
        Font(Res.font.playfair_500, FontWeight.Medium),
        Font(Res.font.playfair_700, FontWeight.Bold),
    )
    ClockFont.MERRIWEATHER -> FontFamily(
        Font(Res.font.merriweather_300, FontWeight.Thin),
        Font(Res.font.merriweather_300, FontWeight.Light),
        Font(Res.font.merriweather_400, FontWeight.Normal),
        Font(Res.font.merriweather_500, FontWeight.Medium),
        Font(Res.font.merriweather_700, FontWeight.Bold),
    )
    ClockFont.BEBAS -> FontFamily(
        Font(Res.font.bebas_400, FontWeight.Thin),
        Font(Res.font.bebas_400, FontWeight.Light),
        Font(Res.font.bebas_400, FontWeight.Normal),
        Font(Res.font.bebas_400, FontWeight.Medium),
        Font(Res.font.bebas_400, FontWeight.Bold),
    )
    ClockFont.LOBSTER -> FontFamily(
        Font(Res.font.lobster_400, FontWeight.Thin),
        Font(Res.font.lobster_400, FontWeight.Light),
        Font(Res.font.lobster_400, FontWeight.Normal),
        Font(Res.font.lobster_400, FontWeight.Medium),
        Font(Res.font.lobster_400, FontWeight.Bold),
    )
    ClockFont.ORBITRON -> FontFamily(
        Font(Res.font.orbitron_400, FontWeight.Thin),
        Font(Res.font.orbitron_400, FontWeight.Light),
        Font(Res.font.orbitron_400, FontWeight.Normal),
        Font(Res.font.orbitron_500, FontWeight.Medium),
        Font(Res.font.orbitron_700, FontWeight.Bold),
    )
    ClockFont.COMFORTAA -> FontFamily(
        Font(Res.font.comfortaa_300, FontWeight.Thin),
        Font(Res.font.comfortaa_300, FontWeight.Light),
        Font(Res.font.comfortaa_400, FontWeight.Normal),
        Font(Res.font.comfortaa_500, FontWeight.Medium),
        Font(Res.font.comfortaa_700, FontWeight.Bold),
    )
    ClockFont.PIXEL -> FontFamily(
        Font(Res.font.pixel_400, FontWeight.Thin),
        Font(Res.font.pixel_400, FontWeight.Light),
        Font(Res.font.pixel_400, FontWeight.Normal),
        Font(Res.font.pixel_400, FontWeight.Medium),
        Font(Res.font.pixel_400, FontWeight.Bold),
    )
}

fun ClockWeight.fontWeight(): FontWeight = when (this) {
    ClockWeight.THIN -> FontWeight.Thin
    ClockWeight.LIGHT -> FontWeight.Light
    ClockWeight.REGULAR -> FontWeight.Normal
    ClockWeight.MEDIUM -> FontWeight.Medium
    ClockWeight.BOLD -> FontWeight.Bold
}
