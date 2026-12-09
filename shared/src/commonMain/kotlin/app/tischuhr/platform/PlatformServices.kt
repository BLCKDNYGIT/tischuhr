package app.tischuhr.platform

import app.tischuhr.theme.ColorSchemeProvider
import kotlinx.coroutines.flow.Flow

data class BatteryState(val percent: Int, val charging: Boolean)

/** Alles, was je Plattform (Android, iOS) anders umgesetzt wird. */
interface PlatformServices {
    /** Akkustand, oder null wenn unbekannt. */
    val battery: Flow<BatteryState?>

    /** Zusätzliche Farbschema-Quellen der Plattform, z. B. Material You auf Android. */
    val extraSchemeProviders: List<ColorSchemeProvider>

    /** Bildschirm anlassen, solange die Uhr sichtbar ist. */
    fun setKeepScreenOn(keepOn: Boolean)
}
