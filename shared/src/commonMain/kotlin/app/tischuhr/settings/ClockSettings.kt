package app.tischuhr.settings

import app.tischuhr.theme.BuiltInSchemes

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Schriftfamilien, die auf Android und iOS ohne Zusatzdateien verfügbar sind. */
enum class ClockFont(val label: String) {
    STANDARD("Standard (System)"),
    MODERN("Modern"),
    SERIF("Serif"),
    MONO("Monospace"),
    HANDWRITING("Handschrift"),
}

/** Größe der Uhrzeit bzw. des Zifferblatts, relativ zur maximal möglichen Größe. */
enum class ClockSize(val label: String, val scale: Float, val secondaryExtraSp: Float) {
    LARGE("Groß", 1f, 0f),
    MEDIUM("Mittel", 0.75f, 0f),
    // Datum und Akku bei Klein etwas größer, damit sie gut lesbar bleiben (Wunsch Daniel).
    SMALL("Klein", 0.55f, 2f),
}

/** Zifferblatt-Designs der analogen Uhr. */
enum class DialStyle(val label: String) {
    CLASSIC("Klassisch"),
    PURE("Pur"),
    LINES("Striche"),
    ROMAN("Römisch"),
    NUMBERS("Ziffern"),
    DOTS("Punkte"),
    RING("Ring"),
    BAUHAUS("Bauhaus"),
}

enum class ClockWeight(val label: String) {
    THIN("Dünn"),
    LIGHT("Leicht"),
    REGULAR("Normal"),
    MEDIUM("Mittel"),
    BOLD("Fett"),
}

data class ClockSettings(
    val analog: Boolean = false,
    val size: ClockSize = ClockSize.LARGE,
    val dial: DialStyle = DialStyle.CLASSIC,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = true,
    val keepScreenOn: Boolean = true,
    val burnInProtection: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val font: ClockFont = ClockFont.STANDARD,
    val weight: ClockWeight = ClockWeight.LIGHT,
    val schemeId: String = BuiltInSchemes.GRAYSCALE_ID,
)
