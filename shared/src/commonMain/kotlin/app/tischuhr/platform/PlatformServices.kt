package app.tischuhr.platform

import androidx.compose.ui.text.font.FontFamily
import app.tischuhr.theme.ColorSchemeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDateTime

data class BatteryState(val percent: Int, val charging: Boolean)

enum class WeatherKind { CLEAR, PARTLY_CLOUDY, CLOUDY, FOG, RAIN, SNOW, THUNDER }

data class WeatherInfo(val temperatureC: Int, val kind: WeatherKind)

data class CalendarEvent(val title: String, val start: LocalDateTime, val allDay: Boolean)

/** Eine vom Nutzer gewählte Datei. */
class PickedFile(val name: String, val bytes: ByteArray)

/**
 * Alles, was je Plattform (Android, iOS) anders umgesetzt wird.
 * Funktionen mit Standardwert sind optional; eine Plattform ohne Umsetzung zeigt sie einfach nicht an.
 */
interface PlatformServices {
    /** Akkustand, oder null wenn unbekannt. */
    val battery: Flow<BatteryState?>

    /** Zusätzliche Farbschema-Quellen der Plattform, z. B. Material You und importierte Dateien. Wird bei jedem Zugriff neu gelesen. */
    val extraSchemeProviders: List<ColorSchemeProvider>

    /** Bildschirm anlassen, solange die Uhr sichtbar ist. */
    fun setKeepScreenOn(keepOn: Boolean)

    // --- Zusatzinfos ---

    /** Aktuelles Wetter für [city], regelmäßig aktualisiert; null solange unbekannt. */
    fun weather(city: String): Flow<WeatherInfo?> = flowOf(null)

    /** Pro-Ausgabe (Farbschema-Editor, weitere Schriften, Import, Widget). */
    val isPro: Boolean get() = false

    /** false, wenn diese Ausgabe keinen Kalender- und Benachrichtigungszugriff hat (Lite). */
    val supportsPersonalInfo: Boolean get() = false

    /** Nächster Termin der kommenden 24 Stunden, oder null. */
    val nextCalendarEvent: Flow<CalendarEvent?> get() = flowOf(null)

    /** Anzahl ungelesener Benachrichtigungen anderer Apps. */
    val notificationCount: Flow<Int> get() = flowOf(0)

    /** Zählt hoch, wenn sich Berechtigungen geändert haben könnten (z. B. nach Rückkehr in die App). */
    val permissionChanges: Flow<Int> get() = flowOf(0)

    val hasCalendarPermission: Boolean get() = false
    fun requestCalendarPermission() {}

    val hasNotificationAccess: Boolean get() = false
    fun openNotificationAccessSettings() {}

    // --- Pro: Import ---

    val supportsImport: Boolean get() = false

    /** Öffnet die Dateiauswahl; [onPicked] wird nur bei Auswahl aufgerufen. */
    fun pickFile(mimeTypes: List<String>, onPicked: (PickedFile) -> Unit) {}

    /** Speichert eine importierte Datei im App-Speicher und liefert ihren Namen dort zurück. */
    fun storeImportedFile(folder: String, name: String, bytes: ByteArray): String = name

    /** Lädt eine importierte Schrift, oder null wenn das nicht geht. */
    fun loadImportedFont(fileName: String): FontFamily? = null

    /** Dateinamen aller importierten Schriften. */
    fun importedFonts(): List<String> = emptyList()

    /** Löscht eine importierte Datei. */
    fun deleteImportedFile(folder: String, name: String) {}

    /** Speichert [bytes] an einem Ort, den der Nutzer wählt; [onDone] meldet Erfolg. */
    fun saveFile(suggestedName: String, bytes: ByteArray, onDone: (Boolean) -> Unit) {}

    /** true, wenn die Plattform ein Startbildschirm-Widget anbietet. */
    val supportsWidget: Boolean get() = false
}
