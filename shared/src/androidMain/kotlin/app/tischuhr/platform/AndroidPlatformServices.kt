package app.tischuhr.platform

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.CalendarContract
import android.provider.OpenableColumns
import android.provider.Settings
import android.view.Window
import android.view.WindowManager
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.text.font.FontFamily
import app.tischuhr.settings.SettingsRepository
import app.tischuhr.theme.ClockColorScheme
import app.tischuhr.theme.ClockColors
import app.tischuhr.theme.ColorSchemeJson
import app.tischuhr.theme.ColorSchemeProvider
import app.tischuhr.theme.ImportedSchemeProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.io.File
import kotlin.time.Instant

/**
 * Was nur eine Activity kann (Berechtigungen anfragen, Dateien auswählen).
 * Der Bildschirmschoner hat keine; dann gehen diese Funktionen einfach nicht.
 */
interface ActivityHost {
    fun requestPermission(permission: String)
    fun pickFile(mimeTypes: Array<String>, onPicked: (Uri) -> Unit)
    fun createFile(suggestedName: String, onCreated: (Uri) -> Unit)
}

class AndroidPlatformServices(
    context: Context,
    private val window: Window?,
    private val host: ActivityHost? = null,
    /** Pro-Ausgabe: Kalender, Benachrichtigungs-Punkt, Import und Widget. In Lite aus. */
    private val pro: Boolean = true,
) : PlatformServices {
    override val supportsPersonalInfo: Boolean get() = pro
    override val isPro: Boolean get() = pro

    private val appContext = context.applicationContext
    private val permissionCounter = MutableStateFlow(0)

    /** Aufrufen, wenn der Nutzer aus den Systemeinstellungen zurückkommt oder eine Berechtigung erteilt hat. */
    fun onPermissionsMaybeChanged() {
        permissionCounter.value++
    }

    override val permissionChanges: Flow<Int> get() = permissionCounter

    override val battery: Flow<BatteryState?> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                trySend(intent?.toBatteryState())
            }
        }
        // ACTION_BATTERY_CHANGED ist "sticky": der aktuelle Stand kommt sofort zurück.
        val sticky = appContext.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        trySend(sticky?.toBatteryState())
        awaitClose { appContext.unregisterReceiver(receiver) }
    }.distinctUntilChanged()

    override val extraSchemeProviders: List<ColorSchemeProvider>
        get() = listOf(MaterialYouSchemeProvider(appContext)) + importedSchemes()

    private fun importedSchemes(): List<ColorSchemeProvider> =
        (folder(SCHEMES).listFiles { f -> f.extension == "json" } ?: emptyArray())
            .sortedBy { it.name }
            .mapNotNull { file -> runCatching { ImportedSchemeProvider(ColorSchemeJson.parse(file.readText()), file.name) }.getOrNull() }

    private fun folder(name: String) = File(appContext.filesDir, name).apply { mkdirs() }

    // --- Wetter ---

    override fun weather(city: String): Flow<WeatherInfo?> = flow {
        var location: Pair<Double, Double>? = null
        while (true) {
            val result = runCatching {
                val loc = location ?: OpenMeteo.geocode(city).also { location = it }
                loc?.let { OpenMeteo.current(it.first, it.second) }
            }.getOrNull()
            if (result != null) emit(result)
            delay(if (result != null) WEATHER_REFRESH_MS else WEATHER_RETRY_MS)
        }
    }.flowOn(Dispatchers.IO)

    // --- Kalender ---

    override val hasCalendarPermission: Boolean
        get() = appContext.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    override fun requestCalendarPermission() {
        host?.requestPermission(Manifest.permission.READ_CALENDAR)
    }

    override val nextCalendarEvent: Flow<CalendarEvent?> = flow {
        while (true) {
            emit(if (supportsPersonalInfo && hasCalendarPermission) runCatching { queryNextEvent() }.getOrNull() else null)
            delay(CALENDAR_REFRESH_MS)
        }
    }.distinctUntilChanged().flowOn(Dispatchers.IO)

    private fun queryNextEvent(): CalendarEvent? {
        val now = System.currentTimeMillis()
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .appendPath(now.toString())
            .appendPath((now + DAY_MS).toString())
            .build()
        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.ALL_DAY,
        )
        appContext.contentResolver.query(uri, projection, null, null, "${CalendarContract.Instances.BEGIN} ASC")?.use { c ->
            val local = TimeZone.currentSystemDefault()
            var allDayFallback: CalendarEvent? = null
            while (c.moveToNext()) {
                val title = c.getString(0)?.takeIf { it.isNotBlank() } ?: "(Ohne Titel)"
                val begin = c.getLong(1)
                val allDay = c.getInt(2) == 1
                if (allDay) {
                    // Ganztägige Termine sind in UTC gespeichert; nur nehmen, wenn kein Termin mit Uhrzeit folgt.
                    if (allDayFallback == null) {
                        allDayFallback = CalendarEvent(title, Instant.fromEpochMilliseconds(begin).toLocalDateTime(TimeZone.UTC), true)
                    }
                } else if (begin >= now) {
                    return CalendarEvent(title, Instant.fromEpochMilliseconds(begin).toLocalDateTime(local), false)
                }
            }
            return allDayFallback
        }
        return null
    }

    // --- Benachrichtigungen ---

    override val notificationCount: Flow<Int> get() = TischuhrNotificationListener.count

    override val hasNotificationAccess: Boolean
        get() = Settings.Secure.getString(appContext.contentResolver, "enabled_notification_listeners")
            ?.contains(appContext.packageName) == true

    override fun openNotificationAccessSettings() {
        appContext.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    // --- Import ---

    override val supportsImport: Boolean get() = pro && host != null

    override fun pickFile(mimeTypes: List<String>, onPicked: (PickedFile) -> Unit) {
        host?.pickFile(mimeTypes.toTypedArray()) { uri ->
            val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@pickFile
            onPicked(PickedFile(displayName(uri) ?: uri.lastPathSegment.orEmpty(), bytes))
        }
    }

    private fun displayName(uri: Uri): String? =
        appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }

    override fun storeImportedFile(folder: String, name: String, bytes: ByteArray): String {
        val safe = name.replace(Regex("[^A-Za-z0-9._ -]"), "_").ifBlank { "datei" }
        File(folder(folder), safe).writeBytes(bytes)
        return safe
    }

    override fun loadImportedFont(fileName: String): FontFamily? {
        val file = File(folder(FONTS), fileName)
        if (!file.isFile) return null
        val typeface = runCatching { Typeface.Builder(file).build() }.getOrNull() ?: return null
        return FontFamily(androidx.compose.ui.text.font.Typeface(typeface))
    }

    override val supportsWidget: Boolean get() = pro

    override fun importedFonts(): List<String> =
        (folder(FONTS).listFiles { f -> f.isFile } ?: emptyArray()).map { it.name }.sorted()

    override fun deleteImportedFile(folder: String, name: String) {
        File(folder(folder), name).delete()
    }

    override fun saveFile(suggestedName: String, bytes: ByteArray, onDone: (Boolean) -> Unit) {
        val h = host ?: return onDone(false)
        h.createFile(suggestedName) { uri ->
            val ok = runCatching {
                appContext.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(bytes) }
            }.isSuccess
            onDone(ok)
        }
    }

    override fun setKeepScreenOn(keepOn: Boolean) {
        val w = window ?: return
        if (keepOn) {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    companion object {
        const val SCHEMES = "schemes"
        const val FONTS = "fonts"
        private const val WEATHER_REFRESH_MS = 30 * 60_000L
        private const val WEATHER_RETRY_MS = 5 * 60_000L
        private const val CALENDAR_REFRESH_MS = 5 * 60_000L
        private const val DAY_MS = 24 * 60 * 60_000L

        @Volatile
        private var repository: SettingsRepository? = null

        /** DataStore darf es pro Prozess nur einmal geben; Activity und Bildschirmschoner teilen sich dieses. */
        fun settingsRepository(context: Context): SettingsRepository =
            repository ?: synchronized(this) {
                repository ?: SettingsRepository.create(
                    context.applicationContext.filesDir.resolve(SettingsRepository.FILE_NAME).absolutePath,
                ).also { repository = it }
            }
    }
}

private fun Intent.toBatteryState(): BatteryState? {
    val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    if (level < 0 || scale <= 0) return null
    val status = getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryState(percent = (level * 100f / scale).toInt(), charging = charging)
}

/** Material You: Farben aus dem Hintergrundbild, ab Android 12. */
class MaterialYouSchemeProvider(private val context: Context) : ColorSchemeProvider {
    override val id = "material_you"
    override val displayName = "Android-Systemfarben"
    override val isAvailable: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    override fun load(): ClockColorScheme {
        val light = dynamicLightColorScheme(context)
        val dark = dynamicDarkColorScheme(context)
        return ClockColorScheme(
            id = id,
            name = displayName,
            light = ClockColors(
                background = light.surface,
                time = light.primary,
                secondary = light.onSurfaceVariant,
                accent = light.tertiary,
            ),
            dark = ClockColors(
                background = dark.surface,
                time = dark.primary,
                secondary = dark.onSurfaceVariant,
                accent = dark.tertiary,
            ),
        )
    }
}
