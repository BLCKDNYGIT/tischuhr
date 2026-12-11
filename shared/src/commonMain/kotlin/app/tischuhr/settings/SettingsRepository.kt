package app.tischuhr.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

/** Speichert die Einstellungen dauerhaft (DataStore, auf Android und iOS). */
class SettingsRepository(private val store: DataStore<Preferences>) {

    val settings: Flow<ClockSettings> = store.data.map { it.toSettings() }

    suspend fun update(transform: (ClockSettings) -> ClockSettings) {
        store.edit { p -> p.write(transform(p.toSettings())) }
    }

    private fun Preferences.toSettings(): ClockSettings {
        val d = ClockSettings()
        fun b(k: String, def: Boolean) = this[booleanPreferencesKey(k)] ?: def
        fun s(k: String, def: String) = this[stringPreferencesKey(k)] ?: def
        fun i(k: String, def: Int) = this[intPreferencesKey(k)] ?: def
        return ClockSettings(
            analog = b("analog", d.analog),
            size = enumOr(s("size", ""), d.size),
            showSeconds = b("show_seconds", d.showSeconds),
            use24Hour = b("use_24h", d.use24Hour),
            showDate = b("show_date", d.showDate),
            showWeekday = b("show_weekday", d.showWeekday),
            showWeekNumber = b("show_week_number", d.showWeekNumber),
            showBattery = b("show_battery", d.showBattery),
            secondZoneEnabled = b("second_zone", d.secondZoneEnabled),
            secondZoneId = s("second_zone_id", d.secondZoneId),
            themeMode = enumOr(s("theme_mode", ""), d.themeMode),
            schemeId = s("scheme_id", d.schemeId),
            dial = enumOr(s("dial", ""), d.dial),
            font = enumOr(s("font", ""), d.font),
            customFontFile = s("custom_font_file", d.customFontFile),
            weight = enumOr(s("weight", ""), d.weight),
            keepScreenOn = b("keep_screen_on", d.keepScreenOn),
            // Einbrennschutz ist fest eingebaut; ein früher gespeichertes "aus" zählt nicht mehr.
            burnInProtection = true,
            nightMode = b("night_mode", d.nightMode),
            nightStartHour = i("night_start", d.nightStartHour),
            nightEndHour = i("night_end", d.nightEndHour),
            blueFilter = b("blue_filter", d.blueFilter),
            showNextEvent = b("show_next_event", d.showNextEvent),
            showWeather = b("show_weather", d.showWeather),
            weatherCity = s("weather_city", d.weatherCity),
            showNotificationDot = b("show_notification_dot", d.showNotificationDot),
            settingsTab = i("settings_tab", d.settingsTab),
        )
    }

    private fun MutablePreferences.write(n: ClockSettings) {
        fun b(k: String, v: Boolean) { this[booleanPreferencesKey(k)] = v }
        fun s(k: String, v: String) { this[stringPreferencesKey(k)] = v }
        fun i(k: String, v: Int) { this[intPreferencesKey(k)] = v }
        b("analog", n.analog); s("size", n.size.name); b("show_seconds", n.showSeconds); b("use_24h", n.use24Hour)
        b("show_date", n.showDate); b("show_weekday", n.showWeekday); b("show_week_number", n.showWeekNumber)
        b("show_battery", n.showBattery); b("second_zone", n.secondZoneEnabled); s("second_zone_id", n.secondZoneId)
        s("theme_mode", n.themeMode.name); s("scheme_id", n.schemeId); s("dial", n.dial.name); s("font", n.font.name)
        s("custom_font_file", n.customFontFile); s("weight", n.weight.name)
        b("keep_screen_on", n.keepScreenOn); b("night_mode", n.nightMode)
        i("night_start", n.nightStartHour); i("night_end", n.nightEndHour); b("blue_filter", n.blueFilter)
        b("show_next_event", n.showNextEvent); b("show_weather", n.showWeather); s("weather_city", n.weatherCity)
        b("show_notification_dot", n.showNotificationDot); i("settings_tab", n.settingsTab)
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String, default: E): E =
        enumValues<E>().firstOrNull { it.name == name } ?: default

    companion object {
        const val FILE_NAME = "tischuhr.preferences_pb"

        /** Legt den DataStore an. Pro Prozess nur einmal aufrufen! */
        fun create(absolutePath: String): SettingsRepository =
            SettingsRepository(PreferenceDataStoreFactory.createWithPath(produceFile = { absolutePath.toPath() }))
    }
}
