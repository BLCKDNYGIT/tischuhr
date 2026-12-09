package app.tischuhr.android

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.tischuhr.clock.ClockScreen
import app.tischuhr.platform.BatteryState
import app.tischuhr.settings.ClockFont
import app.tischuhr.settings.ClockSettings
import app.tischuhr.settings.ClockSize
import app.tischuhr.settings.ClockWeight
import app.tischuhr.settings.DialStyle
import app.tischuhr.theme.ThemeRegistry
import app.tischuhr.ui.SettingsDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.test.isDialog
import app.tischuhr.theme.BuiltInSchemes
import kotlinx.datetime.LocalDateTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Rendert die Uhr in verschiedenen Bildschirmgrößen als PNG nach
 * androidApp/build/screenshots/, damit man das Layout ohne Gerät prüfen kann.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class ClockScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val now = LocalDateTime(2026, 12, 9, 18, 42, 7)
    private val battery = BatteryState(percent = 76, charging = true)

    private fun shoot(
        name: String,
        qualifiers: String,
        dark: Boolean,
        settings: ClockSettings = ClockSettings(),
        battery: BatteryState = this.battery,
    ) {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.setContent {
            ClockScreen(now, settings.copy(burnInProtection = false), battery, BuiltInSchemes.grayscale.colors(dark))
        }
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun phonePortraitDark() = shoot("phone_portrait_dark", "w411dp-h891dp-port", dark = true)
    @Test fun phoneLandscapeLight() = shoot("phone_landscape_light", "w891dp-h411dp-land", dark = false)
    @Test fun phoneLandscapeSeconds() =
        shoot("phone_landscape_seconds_12h", "w891dp-h411dp-land", dark = true, ClockSettings(showSeconds = true, use24Hour = false))
    @Test fun tabletLandscapeDark() = shoot("tablet_landscape_dark", "w1280dp-h800dp-land", dark = true)
    @Test fun tabletPortraitLight() = shoot("tablet_portrait_light", "w800dp-h1280dp-port", dark = false)
    @Test fun fontSerifThin() =
        shoot("font_serif_thin", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.SERIF, weight = ClockWeight.THIN))
    @Test fun fontMonoBold() =
        shoot("font_mono_bold", "w891dp-h411dp-land", dark = false, ClockSettings(font = ClockFont.MONO, weight = ClockWeight.BOLD))
    @Test fun fontModernThin() =
        shoot("font_modern_thin", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.MODERN, weight = ClockWeight.THIN))
    @Test fun fontHandwriting() =
        shoot("font_handwriting", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.HANDWRITING, weight = ClockWeight.REGULAR))

    @Test fun settingsDialog() {
        RuntimeEnvironment.setQualifiers("w411dp-h891dp-port")
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                SettingsDialog(ClockSettings(), ThemeRegistry().available, onChange = {}, onDismiss = {})
            }
        }
        val bitmap = compose.onNode(isDialog()).captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "settings_dialog.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun batteryNotCharging() =
        shoot("battery_discharging", "w891dp-h411dp-land", dark = true, battery = BatteryState(percent = 42, charging = false))
    @Test fun batteryLowPortraitLight() =
        shoot("battery_low_portrait_light", "w411dp-h891dp-port", dark = false, battery = BatteryState(percent = 12, charging = false))
    @Test fun batteryChargingPortraitLight() =
        shoot("battery_charging_portrait_light", "w411dp-h891dp-port", dark = false, battery = BatteryState(percent = 88, charging = true))

    @Test fun analogPortraitDark() =
        shoot("analog_portrait_dark", "w411dp-h891dp-port", dark = true, ClockSettings(analog = true))
    @Test fun analogPortraitLightSeconds() =
        shoot("analog_portrait_light_seconds", "w411dp-h891dp-port", dark = false, ClockSettings(analog = true, showSeconds = true))
    @Test fun analogLandscapeDarkSeconds() =
        shoot("analog_landscape_dark_seconds", "w891dp-h411dp-land", dark = true, ClockSettings(analog = true, showSeconds = true))
    @Test fun analogTabletLight() =
        shoot("analog_tablet_light", "w1280dp-h800dp-land", dark = false, ClockSettings(analog = true))
    @Test fun analogTabletPortraitDark() =
        shoot("analog_tablet_portrait_dark", "w800dp-h1280dp-port", dark = true, ClockSettings(analog = true))

    @Test fun dialClassic() = dial(DialStyle.CLASSIC)
    @Test fun dialPure() = dial(DialStyle.PURE)
    @Test fun dialLines() = dial(DialStyle.LINES)
    @Test fun dialRoman() = dial(DialStyle.ROMAN)
    @Test fun dialNumbers() = dial(DialStyle.NUMBERS)
    @Test fun dialDots() = dial(DialStyle.DOTS)
    @Test fun dialRing() = dial(DialStyle.RING)
    @Test fun dialBauhaus() = dial(DialStyle.BAUHAUS)
    @Test fun dialRomanSerifLight() =
        shoot("dial_roman_serif_light", "w411dp-h891dp-port", dark = false,
            ClockSettings(analog = true, dial = DialStyle.ROMAN, font = ClockFont.SERIF))

    private fun dial(style: DialStyle) =
        shoot("dial_${style.name.lowercase()}", "w891dp-h411dp-land", dark = true,
            ClockSettings(analog = true, dial = style, showSeconds = true))

    @Test fun sizeLargeDigitalLand() = shoot("size_large_digital_land", "w891dp-h411dp-land", dark = true, ClockSettings(size = ClockSize.LARGE))
    @Test fun sizeLargeDigitalPort() = shoot("size_large_digital_port", "w411dp-h891dp-port", dark = true, ClockSettings(size = ClockSize.LARGE))
    @Test fun sizeLargeAnalogLand() = shoot("size_large_analog_land", "w891dp-h411dp-land", dark = true, ClockSettings(size = ClockSize.LARGE, analog = true))
    @Test fun sizeMediumDigitalLand() = shoot("size_medium_digital_land", "w891dp-h411dp-land", dark = true, ClockSettings(size = ClockSize.MEDIUM))
    @Test fun sizeMediumDigitalPort() = shoot("size_medium_digital_port", "w411dp-h891dp-port", dark = true, ClockSettings(size = ClockSize.MEDIUM))
    @Test fun sizeMediumAnalogLand() = shoot("size_medium_analog_land", "w891dp-h411dp-land", dark = true, ClockSettings(size = ClockSize.MEDIUM, analog = true))
    @Test fun sizeSmallDigitalLand() = shoot("size_small_digital_land", "w891dp-h411dp-land", dark = true, ClockSettings(size = ClockSize.SMALL))
    @Test fun sizeSmallDigitalPort() = shoot("size_small_digital_port", "w411dp-h891dp-port", dark = true, ClockSettings(size = ClockSize.SMALL))
    @Test fun sizeSmallAnalogLand() = shoot("size_small_analog_land", "w891dp-h411dp-land", dark = true, ClockSettings(size = ClockSize.SMALL, analog = true))

    @Test fun timeOnly() =
        shoot("phone_portrait_time_only", "w411dp-h891dp-port", dark = true, ClockSettings(showDate = false, showBattery = false))
}
