package app.tischuhr.clock

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

object TimeFormatter {
    private val weekdays = mapOf(
        DayOfWeek.MONDAY to "Montag",
        DayOfWeek.TUESDAY to "Dienstag",
        DayOfWeek.WEDNESDAY to "Mittwoch",
        DayOfWeek.THURSDAY to "Donnerstag",
        DayOfWeek.FRIDAY to "Freitag",
        DayOfWeek.SATURDAY to "Samstag",
        DayOfWeek.SUNDAY to "Sonntag",
    )
    private val months = listOf(
        "Januar", "Februar", "März", "April", "Mai", "Juni",
        "Juli", "August", "September", "Oktober", "November", "Dezember",
    )

    /** z. B. "09:41", "09:41:07" oder im 12-h-Format "9:41". */
    fun time(t: LocalDateTime, use24Hour: Boolean, showSeconds: Boolean): String {
        val hour = if (use24Hour) {
            t.hour.toString().padStart(2, '0')
        } else {
            (if (t.hour % 12 == 0) 12 else t.hour % 12).toString()
        }
        val base = "$hour:${t.minute.toString().padStart(2, '0')}"
        return if (showSeconds) base + ":" + t.second.toString().padStart(2, '0') else base
    }

    fun amPm(t: LocalDateTime): String = if (t.hour < 12) "AM" else "PM"

    /** z. B. "Mittwoch, 9. Dezember 2026". */
    fun date(d: LocalDate): String =
        "${weekdays.getValue(d.dayOfWeek)}, ${d.day}. ${months[d.month.ordinal]} ${d.year}"

    /**
     * Platzhalter mit gleicher Zeichenanzahl, damit die Schriftgröße sich nicht
     * bei jedem Minutenwechsel ändert (Ziffern haben feste Breite).
     */
    fun layoutSample(time: String): String = time.map { if (it.isDigit()) '0' else it }.joinToString("")
}
