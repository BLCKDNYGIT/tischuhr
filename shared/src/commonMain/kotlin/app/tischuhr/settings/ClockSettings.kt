package app.tischuhr.settings

import app.tischuhr.theme.BuiltInSchemes

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Schriftfamilien, die auf Android und iOS ohne Zusatzdateien verfügbar sind. */
/** Schriften der Uhr. Free hat die ersten vier, Pro zusätzlich die beliebtesten freien Schriften. */
enum class ClockFont(val label: String, val pro: Boolean = false) {
    STANDARD("Standard (System)"),
    MODERN("Modern"),
    SERIF("Serif"),
    HANDWRITING("Handschrift"),
    MONO("Monospace", pro = true),
    MONTSERRAT("Montserrat", pro = true),
    POPPINS("Poppins", pro = true),
    RALEWAY("Raleway", pro = true),
    OSWALD("Oswald", pro = true),
    NUNITO("Nunito", pro = true),
    PLAYFAIR("Playfair Display", pro = true),
    MERRIWEATHER("Merriweather", pro = true),
    BEBAS("Bebas Neue", pro = true),
    LOBSTER("Lobster", pro = true),
    ORBITRON("Orbitron", pro = true),
    COMFORTAA("Comfortaa", pro = true),
    PIXEL("Press Start 2P", pro = true),
    CUSTOM("Eigene Schrift", pro = true),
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
    // Uhrzeit
    val analog: Boolean = false,
    val size: ClockSize = ClockSize.LARGE,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = true,
    val showDate: Boolean = true,
    val showWeekday: Boolean = true,
    val showWeekNumber: Boolean = false,
    val showBattery: Boolean = true,
    val secondZoneEnabled: Boolean = false,
    val secondZoneId: String = "America/New_York",

    // Aussehen
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val schemeId: String = BuiltInSchemes.GRAYSCALE_ID,
    val dial: DialStyle = DialStyle.CLASSIC,
    val font: ClockFont = ClockFont.STANDARD,
    val customFontFile: String = "",
    val weight: ClockWeight = ClockWeight.LIGHT,

    // Funktionen
    val keepScreenOn: Boolean = true,
    /** Immer an; nur Tests schalten ihn aus, damit die Bilder nicht verschoben sind. */
    val burnInProtection: Boolean = true,
    val nightMode: Boolean = false,
    val nightStartHour: Int = 22,
    val nightEndHour: Int = 7,
    val blueFilter: Boolean = false,
    val showNextEvent: Boolean = false,
    val showWeather: Boolean = false,
    val weatherCity: String = "Berlin",
    val showNotificationDot: Boolean = false,

    /** Zuletzt genutzter Reiter der Einstellungen (0 = Uhrzeit). */
    val settingsTab: Int = 0,
) {
    /** Liegt [hour] im Nachtzeitraum? Der Zeitraum darf über Mitternacht gehen. */
    fun isNight(hour: Int): Boolean = when {
        !nightMode -> false
        nightStartHour == nightEndHour -> true
        nightStartHour < nightEndHour -> hour in nightStartHour until nightEndHour
        else -> hour >= nightStartHour || hour < nightEndHour
    }
}
