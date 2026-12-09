package app.tischuhr.clock

import app.tischuhr.platform.BatteryState
import app.tischuhr.platform.CalendarEvent
import app.tischuhr.platform.WeatherInfo
import app.tischuhr.settings.ClockSettings
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus

/** Alles, was neben der Uhrzeit angezeigt werden kann. */
data class InfoData(
    val battery: BatteryState? = null,
    val weather: WeatherInfo? = null,
    val nextEvent: CalendarEvent? = null,
    val notificationCount: Int = 0,
)

/** Wie die Zeilen angeordnet werden. */
enum class InfoLayout {
    /** Querformat digital: möglichst wenige, lange Zeilen. */
    WIDE,

    /** Hochformat: kürzere Zeilen untereinander. */
    TALL,

    /** Schmale Spalte neben dem Zifferblatt: Wochentag und Datum getrennt. */
    COLUMN,
}

internal const val WEATHER_MARKER = ''
private const val SEP = "   ·   "
private const val MAX_TITLE = 28

/**
 * Baut die Textzeilen unter bzw. neben der Uhr. Akku und Wetter stehen als Platzhalterzeichen
 * im Text und werden beim Zeichnen durch Symbole ersetzt.
 */
fun infoLines(
    now: LocalDateTime,
    settings: ClockSettings,
    info: InfoData,
    layout: InfoLayout,
    includeAmPm: Boolean,
): List<String> {
    val date = if (settings.showDate) TimeFormatter.date(now.date, settings.showWeekday, settings.showWeekNumber) else null
    val battery = info.battery?.takeIf { settings.showBattery }?.let { "$BATTERY_MARKER ${it.percent} %" }
    val weather = info.weather?.takeIf { settings.showWeather }?.let { "$WEATHER_MARKER ${it.temperatureC} °C" }
    val zone = if (settings.secondZoneEnabled) {
        TimeZones.convert(now, settings.secondZoneId)?.let {
            "${TimeZones.label(settings.secondZoneId)} ${TimeFormatter.shortTime(it, settings.use24Hour)}"
        }
    } else {
        null
    }
    val event = info.nextEvent?.takeIf { settings.showNextEvent }?.let { eventText(it, now, settings.use24Hour) }
    val amPm = if (includeAmPm && !settings.use24Hour) TimeFormatter.amPm(now) else null

    return when (layout) {
        InfoLayout.WIDE -> listOf(
            listOfNotNull(amPm, date, battery, weather).joinToString(SEP),
            listOfNotNull(zone, event).joinToString(SEP),
        )
        InfoLayout.TALL -> listOf(
            listOfNotNull(amPm, date).joinToString(SEP),
            listOfNotNull(battery, weather).joinToString(SEP),
            zone.orEmpty(),
            event.orEmpty(),
        )
        InfoLayout.COLUMN -> buildList {
            if (settings.showDate) {
                if (settings.showWeekday) add(TimeFormatter.weekday(now.date))
                add(TimeFormatter.date(now.date, weekday = false, weekNumber = settings.showWeekNumber))
            }
            add(listOfNotNull(battery, weather).joinToString(SEP))
            add(zone.orEmpty())
            add(event.orEmpty())
        }
    }.filter { it.isNotEmpty() }
}

internal fun eventText(e: CalendarEvent, now: LocalDateTime, use24Hour: Boolean): String {
    val title = if (e.title.length > MAX_TITLE) e.title.take(MAX_TITLE - 1).trimEnd() + "…" else e.title
    val day = when (e.start.date) {
        now.date -> null
        now.date.plus(1, DateTimeUnit.DAY) -> "Morgen"
        else -> TimeFormatter.weekday(e.start.date)
    }
    return when {
        e.allDay -> (day ?: "Heute") + ": " + title
        day != null -> "$day ${TimeFormatter.shortTime(e.start, use24Hour)} $title"
        else -> "${TimeFormatter.shortTime(e.start, use24Hour)} $title"
    }
}

/** Für die Größenberechnung: Symbole durch zwei Ziffern Platz ersetzen. */
internal fun measurable(line: String): String =
    line.replace(BATTERY_MARKER.toString(), "00").replace(WEATHER_MARKER.toString(), "00")
