package app.tischuhr.theme

import androidx.compose.ui.graphics.Color

/** Die vier Farben, die die Uhr tatsächlich benutzt. */
data class ClockColors(
    val background: Color,
    val time: Color,
    val secondary: Color,
    val accent: Color,
)

/** Ein vollständiges Farbschema mit je einer Variante für hell und dunkel. */
data class ClockColorScheme(
    val id: String,
    val name: String,
    val light: ClockColors,
    val dark: ClockColors,
) {
    fun colors(dark: Boolean): ClockColors = if (dark) this.dark else light
}
