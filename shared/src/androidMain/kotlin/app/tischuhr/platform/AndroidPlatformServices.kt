package app.tischuhr.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import app.tischuhr.settings.SettingsRepository
import app.tischuhr.theme.ClockColorScheme
import app.tischuhr.theme.ClockColors
import app.tischuhr.theme.ColorSchemeProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class AndroidPlatformServices(
    context: Context,
    private val window: Window?,
) : PlatformServices {
    private val appContext = context.applicationContext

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

    override val extraSchemeProviders: List<ColorSchemeProvider> = listOf(MaterialYouSchemeProvider(appContext))

    override fun setKeepScreenOn(keepOn: Boolean) {
        val w = window ?: return
        if (keepOn) {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    companion object {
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
