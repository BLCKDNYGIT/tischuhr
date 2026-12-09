package app.tischuhr.clock

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/** Auswahl für die zweite Zeitzone: Anzeigename und IANA-Zeitzone. */
object TimeZones {
    val choices: List<Pair<String, String>> = listOf(
        "London" to "Europe/London",
        "Lissabon" to "Europe/Lisbon",
        "Istanbul" to "Europe/Istanbul",
        "Moskau" to "Europe/Moscow",
        "Dubai" to "Asia/Dubai",
        "Neu-Delhi" to "Asia/Kolkata",
        "Bangkok" to "Asia/Bangkok",
        "Peking" to "Asia/Shanghai",
        "Tokio" to "Asia/Tokyo",
        "Sydney" to "Australia/Sydney",
        "Auckland" to "Pacific/Auckland",
        "Honolulu" to "Pacific/Honolulu",
        "Los Angeles" to "America/Los_Angeles",
        "Denver" to "America/Denver",
        "Chicago" to "America/Chicago",
        "New York" to "America/New_York",
        "São Paulo" to "America/Sao_Paulo",
        "UTC" to "UTC",
    )

    fun label(id: String): String = choices.firstOrNull { it.second == id }?.first ?: id.substringAfterLast('/')

    /** Rechnet die lokale Zeit [local] in die Zeitzone [id] um. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    fun convert(local: LocalDateTime, id: String): LocalDateTime? = runCatching {
        local.toInstant(TimeZone.currentSystemDefault()).toLocalDateTime(TimeZone.of(id))
    }.getOrNull()
}
