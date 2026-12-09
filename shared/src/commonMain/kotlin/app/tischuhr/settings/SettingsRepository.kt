package app.tischuhr.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

/** Speichert die Einstellungen dauerhaft (DataStore, auf Android und iOS). */
class SettingsRepository(private val store: DataStore<Preferences>) {

    val settings: Flow<ClockSettings> = store.data.map { it.toSettings() }

    suspend fun update(transform: (ClockSettings) -> ClockSettings) {
        store.edit { p ->
            val n = transform(p.toSettings())
            p[ANALOG] = n.analog
            p[SIZE] = n.size.name
            p[DIAL] = n.dial.name
            p[SHOW_DATE] = n.showDate
            p[SHOW_BATTERY] = n.showBattery
            p[SHOW_SECONDS] = n.showSeconds
            p[USE_24H] = n.use24Hour
            p[KEEP_SCREEN_ON] = n.keepScreenOn
            p[BURN_IN] = n.burnInProtection
            p[THEME_MODE] = n.themeMode.name
            p[FONT] = n.font.name
            p[WEIGHT] = n.weight.name
            p[SCHEME_ID] = n.schemeId
        }
    }

    private fun Preferences.toSettings(): ClockSettings {
        val d = ClockSettings()
        return ClockSettings(
            analog = this[ANALOG] ?: d.analog,
            size = this[SIZE]?.let { v -> ClockSize.entries.firstOrNull { it.name == v } } ?: d.size,
            dial = this[DIAL]?.let { v -> DialStyle.entries.firstOrNull { it.name == v } } ?: d.dial,
            showDate = this[SHOW_DATE] ?: d.showDate,
            showBattery = this[SHOW_BATTERY] ?: d.showBattery,
            showSeconds = this[SHOW_SECONDS] ?: d.showSeconds,
            use24Hour = this[USE_24H] ?: d.use24Hour,
            keepScreenOn = this[KEEP_SCREEN_ON] ?: d.keepScreenOn,
            burnInProtection = this[BURN_IN] ?: d.burnInProtection,
            themeMode = this[THEME_MODE]?.let { v -> ThemeMode.entries.firstOrNull { it.name == v } } ?: d.themeMode,
            schemeId = this[SCHEME_ID] ?: d.schemeId,
            font = this[FONT]?.let { v -> ClockFont.entries.firstOrNull { it.name == v } } ?: d.font,
            weight = this[WEIGHT]?.let { v -> ClockWeight.entries.firstOrNull { it.name == v } } ?: d.weight,
        )
    }

    companion object {
        const val FILE_NAME = "tischuhr.preferences_pb"

        private val DIAL = stringPreferencesKey("dial")
        private val SIZE = stringPreferencesKey("size")
        private val ANALOG = booleanPreferencesKey("analog")
        private val SHOW_DATE = booleanPreferencesKey("show_date")
        private val SHOW_BATTERY = booleanPreferencesKey("show_battery")
        private val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        private val USE_24H = booleanPreferencesKey("use_24h")
        private val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        private val BURN_IN = booleanPreferencesKey("burn_in_protection")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val SCHEME_ID = stringPreferencesKey("scheme_id")
        private val FONT = stringPreferencesKey("font")
        private val WEIGHT = stringPreferencesKey("weight")

        /** Legt den DataStore an. Pro Prozess nur einmal aufrufen! */
        fun create(absolutePath: String): SettingsRepository =
            SettingsRepository(PreferenceDataStoreFactory.createWithPath(produceFile = { absolutePath.toPath() }))
    }
}
