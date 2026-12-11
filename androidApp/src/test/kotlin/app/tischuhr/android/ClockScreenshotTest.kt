package app.tischuhr.android

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onLast
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.tischuhr.clock.ClockScreen
import app.tischuhr.clock.InfoData
import app.tischuhr.clock.LocalCustomFont
import app.tischuhr.clock.ScreenFilters
import app.tischuhr.platform.CalendarEvent
import app.tischuhr.platform.WeatherInfo
import app.tischuhr.platform.WeatherKind
import app.tischuhr.theme.ColorSchemeJson
import app.tischuhr.theme.ImportedSchemeProvider
import app.tischuhr.ui.SettingsActions
import app.tischuhr.ui.SettingsTab
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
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
        info: InfoData = InfoData(battery = battery),
        colors: app.tischuhr.theme.ClockColors = BuiltInSchemes.grayscale.colors(dark),
        night: Boolean = false,
    ) {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.setContent {
            Box {
                ClockScreen(now, settings.copy(burnInProtection = false), info, colors)
                ScreenFilters(night = night, blueFilter = settings.blueFilter)
            }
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

    private fun actions(pro: Boolean, message: String? = null) = SettingsActions(
        isPro = pro,
        supportsImport = pro,
        supportsWidget = pro,
        supportsPersonalInfo = pro,
        importMessage = message,
        importedFonts = if (pro) listOf("MeineSchrift.ttf") else emptyList(),
        loadFont = { FontFamily(Font(File(HAND_FONT))) },
    )

    private fun schemes(pro: Boolean) =
        ThemeRegistry(
            if (pro) listOf(ImportedSchemeProvider(app.tischuhr.theme.SchemeGenerator.fromBase(Color(0xFF43A047), "mein-gruen", "Mein Grün"), "mein-gruen.json")) else emptyList(),
        ).available

    private fun settingsShot(name: String, tab: SettingsTab, settings: ClockSettings, height: Int = 891, message: String? = null) {
        RuntimeEnvironment.setQualifiers("w411dp-h${height}dp-port")
        compose.setContent {
            CompositionLocalProvider(LocalCustomFont provides FontFamily(Font(File(HAND_FONT)))) {
                MaterialTheme(colorScheme = darkColorScheme()) {
                    SettingsDialog(
                        settings,
                        schemes(true),
                        actions = actions(true, message),
                        initialTab = tab,
                        onChange = {},
                        onDismiss = {},
                    )
                }
            }
        }
        val bitmap = compose.onNode(isDialog()).captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Ganzer Inhalt eines Reiters, ohne Fensterbegrenzung. */
    private fun settingsFull(name: String, tab: SettingsTab, settings: ClockSettings, message: String? = null, pro: Boolean = true) {
        RuntimeEnvironment.setQualifiers("w380dp-h1500dp-port")
        compose.setContent {
            CompositionLocalProvider(LocalCustomFont provides FontFamily(Font(File(HAND_FONT)))) {
                MaterialTheme(colorScheme = darkColorScheme()) {
                    androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                        app.tischuhr.ui.SettingsContent(
                            tab, settings, schemes(pro), actions(pro, message),
                            onChange = {},
                            modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun fullClock() = settingsFull("settings_komplett_1_uhrzeit", SettingsTab.CLOCK, ClockSettings(secondZoneEnabled = true, showWeekNumber = true))
    @Test fun fullLook() = settingsFull("settings_komplett_2_aussehen", SettingsTab.LOOK,
        ClockSettings(schemeId = "import:mein-gruen", font = ClockFont.CUSTOM, customFontFile = "MeineSchrift.ttf"),
        message = "Schrift „MeineSchrift“ importiert.")
    @Test fun fullFeatures() = settingsFull("settings_komplett_3_funktionen", SettingsTab.FEATURES,
        ClockSettings(nightMode = true, blueFilter = true, showNextEvent = true, showWeather = true, showNotificationDot = true))
    @Test fun fullLookLite() = settingsFull("lite_settings_2_aussehen", SettingsTab.LOOK, ClockSettings(), pro = false)
    @Test fun fullFeaturesLite() = settingsFull("lite_settings_3_funktionen", SettingsTab.FEATURES,
        ClockSettings(showWeather = true), pro = false)

    @Test fun settingsDialog() = settingsShot("settings_1_uhrzeit", SettingsTab.CLOCK, ClockSettings(secondZoneEnabled = true, showWeekNumber = true), height = 1400)
    @Test fun settingsLook() = settingsShot(
        "settings_2_aussehen", SettingsTab.LOOK,
        ClockSettings(schemeId = "import:mein-gruen", font = ClockFont.CUSTOM, customFontFile = "MeineSchrift.ttf"),
        height = 1600, message = "Schrift „MeineSchrift“ importiert.",
    )
    @Test fun settingsFeatures() = settingsShot(
        "settings_3_funktionen", SettingsTab.FEATURES,
        ClockSettings(nightMode = true, blueFilter = true, showNextEvent = true, showWeather = true, showNotificationDot = true),
        height = 1600,
    )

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

    // --- Neue Infos ---

    private val weather = WeatherInfo(temperatureC = 3, kind = WeatherKind.PARTLY_CLOUDY)
    private val event = CalendarEvent("Zahnarzt Dr. Berger", LocalDateTime(2026, 12, 9, 19, 30), allDay = false)
    private val allInfo = InfoData(battery = battery, weather = weather, nextEvent = event, notificationCount = 3)
    private val allOn = ClockSettings(
        showWeekNumber = true,
        secondZoneEnabled = true,
        showNextEvent = true,
        showWeather = true,
        showNotificationDot = true,
    )

    @Test fun allInfoDigitalPort() = shoot("info_alles_digital_hoch", "w411dp-h891dp-port", dark = true, allOn, info = allInfo)
    @Test fun allInfoDigitalLand() = shoot("info_alles_digital_quer", "w891dp-h411dp-land", dark = true, allOn, info = allInfo)
    @Test fun allInfoDigitalLandLight() = shoot("info_alles_digital_quer_hell", "w891dp-h411dp-land", dark = false, allOn, info = allInfo)
    @Test fun allInfoAnalogPort() = shoot("info_alles_analog_hoch", "w411dp-h891dp-port", dark = true, allOn.copy(analog = true), info = allInfo)
    @Test fun allInfoAnalogLand() = shoot("info_alles_analog_quer", "w891dp-h411dp-land", dark = true, allOn.copy(analog = true), info = allInfo)
    @Test fun allInfoTablet() = shoot("info_alles_tablet", "w1280dp-h800dp-land", dark = true, allOn, info = allInfo)
    @Test fun weekNumberOnly() = shoot("info_kw", "w891dp-h411dp-land", dark = true, ClockSettings(showWeekNumber = true))
    @Test fun noWeekday() = shoot("info_ohne_wochentag", "w891dp-h411dp-land", dark = true, ClockSettings(showWeekday = false))
    @Test fun secondZoneOnly() =
        shoot("info_zweite_zeitzone", "w891dp-h411dp-land", dark = true, ClockSettings(secondZoneEnabled = true, secondZoneId = "Asia/Tokyo"))
    @Test fun weatherRain() = shoot("wetter_regen", "w891dp-h411dp-land", dark = true, ClockSettings(showWeather = true),
        info = InfoData(battery, WeatherInfo(8, WeatherKind.RAIN)))
    @Test fun weatherSnow() = shoot("wetter_schnee", "w891dp-h411dp-land", dark = true, ClockSettings(showWeather = true),
        info = InfoData(battery, WeatherInfo(-2, WeatherKind.SNOW)))
    @Test fun weatherSun() = shoot("wetter_sonne", "w891dp-h411dp-land", dark = false, ClockSettings(showWeather = true),
        info = InfoData(battery, WeatherInfo(24, WeatherKind.CLEAR)))
    @Test fun weatherThunder() = shoot("wetter_gewitter", "w891dp-h411dp-land", dark = true, ClockSettings(showWeather = true),
        info = InfoData(battery, WeatherInfo(17, WeatherKind.THUNDER)))
    @Test fun weatherFog() = shoot("wetter_nebel", "w891dp-h411dp-land", dark = true, ClockSettings(showWeather = true),
        info = InfoData(battery, WeatherInfo(1, WeatherKind.FOG)))
    @Test fun eventAllDayTomorrow() = shoot("termin_morgen_ganztags", "w891dp-h411dp-land", dark = true, ClockSettings(showNextEvent = true),
        info = InfoData(battery, nextEvent = CalendarEvent("Geburtstag Anna", LocalDateTime(2026, 12, 10, 0, 0), allDay = true)))
    @Test fun notificationDot() = shoot("benachrichtigungs_punkt", "w891dp-h411dp-land", dark = true, ClockSettings(showNotificationDot = true),
        info = InfoData(battery, notificationCount = 2))
    @Test fun nightMode() = shoot("nachtmodus", "w891dp-h411dp-land", dark = true, ClockSettings(nightMode = true), night = true)
    @Test fun nightModeAnalog() = shoot("nachtmodus_analog", "w891dp-h411dp-land", dark = true, ClockSettings(nightMode = true, analog = true), night = true)
    @Test fun blueFilterDark() = shoot("blaufilter_dunkel", "w891dp-h411dp-land", dark = true, ClockSettings(blueFilter = true))
    @Test fun blueFilterLight() = shoot("blaufilter_hell", "w891dp-h411dp-land", dark = false, ClockSettings(blueFilter = true))
    @Test fun nightAndBlue() = shoot("nachtmodus_und_blaufilter", "w891dp-h411dp-land", dark = true, ClockSettings(nightMode = true, blueFilter = true), night = true)
    @Test fun customSchemeDark() = shoot("eigenes_farbschema_dunkel", "w891dp-h411dp-land", dark = true, allOn, info = allInfo,
        colors = ColorSchemeJson.parse(NACHTBLAU).colors(true))
    @Test fun customSchemeLight() = shoot("eigenes_farbschema_hell", "w411dp-h891dp-port", dark = false, allOn.copy(analog = true), info = allInfo,
        colors = ColorSchemeJson.parse(NACHTBLAU).colors(false))

    @Test fun customFont() {
        RuntimeEnvironment.setQualifiers("w891dp-h411dp-land")
        compose.setContent {
            CompositionLocalProvider(LocalCustomFont provides FontFamily(Font(File(HAND_FONT)))) {
                ClockScreen(now, ClockSettings(font = ClockFont.CUSTOM, customFontFile = "x.ttf", burnInProtection = false),
                    InfoData(battery), BuiltInSchemes.grayscale.colors(true))
            }
        }
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "eigene_schrift.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun widget() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val density = context.resources.displayMetrics.density
        val root = FrameLayout(context)
        LayoutInflater.from(context).inflate(R.layout.widget_clock, root, true)
        val w = (300 * density).toInt()
        val h = (160 * density).toInt()
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, w, h)
        // TextClock setzt seinen Text erst im laufenden System; für das Bild feste Werte.
        root.findViewById<android.widget.TextView>(R.id.widget_time).text = "18:42"
        root.findViewById<android.widget.TextView>(R.id.widget_date).text = "Mittwoch, 9. Dezember"
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, w, h)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(0xFF5B7C99.toInt()) // Beispiel-Hintergrundbild
        root.draw(canvas)
        File(File("build/screenshots").apply { mkdirs() }, "widget.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private companion object {
        const val HAND_FONT = "../shared/src/commonMain/composeResources/font/hand_500.ttf"
        val NACHTBLAU = """
            {
              "formatVersion": 1, "id": "nachtblau", "name": "Nachtblau",
              "light": { "background": "#F4F6FA", "time": "#1B2A41", "secondary": "#5A6B85", "accent": "#3A6EA5" },
              "dark":  { "background": "#000000", "time": "#C9D6EA", "secondary": "#7D8DA6", "accent": "#6FA3DB" }
            }
        """.trimIndent()
    }

    // --- Farbschema-Editor, Schriftliste, Vorlagen ---

    private fun dialogShot(name: String, height: Int = 1000, content: @androidx.compose.runtime.Composable () -> Unit) {
        RuntimeEnvironment.setQualifiers("w411dp-h${height}dp-port")
        compose.setContent { MaterialTheme(colorScheme = darkColorScheme()) { content() } }
        compose.waitForIdle()
        val bitmap = compose.onAllNodes(isDialog()).fetchSemanticsNodes().size.let { compose.onAllNodes(isDialog())[it - 1] }
            .captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun editorNew() = dialogShot("editor_1_neu", height = 1700) {
        app.tischuhr.ui.SchemeEditorDialog(null, FontFamily.SansSerif, onSave = {}, onDismiss = {})
    }

    @Test fun editorAfterPick() {
        RuntimeEnvironment.setQualifiers("w411dp-h1700dp-port")
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                app.tischuhr.ui.SchemeEditorDialog(null, FontFamily.SansSerif, onSave = {}, onDismiss = {})
            }
        }
        compose.onNode(androidx.compose.ui.test.hasSetTextAction()).performTextInput("Mein Grün")
        // Feinabstimmung "Hell" wählen (der zweite Text "Hell" ist der Umschalter)
        compose.onAllNodes(androidx.compose.ui.test.hasText("Hell")).onLast().performClick()
        compose.waitForIdle()
        val bitmap = compose.onNode(isDialog()).captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "editor_2_hell_gewaehlt.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun editorEditExisting() {
        RuntimeEnvironment.setQualifiers("w411dp-h900dp-port")
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                app.tischuhr.ui.SchemeEditorDialog(
                    app.tischuhr.theme.SchemeGenerator.fromBase(Color(0xFFFB8C00), "x", "Sonnenuntergang"),
                    FontFamily.SansSerif, onSave = {}, onDismiss = {},
                )
            }
        }
        compose.onNodeWithText("Helligkeit").performScrollTo()
        compose.waitForIdle()
        val bitmap = compose.onNode(isDialog()).captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "editor_3_farbrad.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun fontDropdownOpen() {
        RuntimeEnvironment.setQualifiers("w411dp-h1200dp-port")
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                SettingsDialog(ClockSettings(font = ClockFont.MONTSERRAT), schemes(true), actions = actions(true),
                    initialTab = SettingsTab.LOOK, onChange = {}, onDismiss = {})
            }
        }
        compose.onNodeWithText("Montserrat", substring = true).performScrollTo().performClick()
        compose.waitForIdle()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(File("build/screenshots").apply { mkdirs() }, "schriften_pro_liste.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun presetBernstein() = shoot("vorlage_bernstein", "w891dp-h411dp-land", dark = true, ClockSettings(),
        colors = BuiltInSchemes.presets.first { it.id == "bernstein" }.colors(true))
    @Test fun presetWald() = shoot("vorlage_waldgruen_hell", "w891dp-h411dp-land", dark = false, ClockSettings(analog = true),
        colors = BuiltInSchemes.presets.first { it.id == "waldgruen" }.colors(false))
    @Test fun presetBordeaux() = shoot("vorlage_bordeaux", "w891dp-h411dp-land", dark = true, ClockSettings(analog = true, dial = DialStyle.ROMAN),
        colors = BuiltInSchemes.presets.first { it.id == "bordeaux" }.colors(true))
    @Test fun proFontOswald() = shoot("schrift_oswald", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.OSWALD))
    @Test fun proFontPlayfair() = shoot("schrift_playfair", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.PLAYFAIR))
    @Test fun proFontOrbitron() = shoot("schrift_orbitron", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.ORBITRON))
    @Test fun proFontLobster() = shoot("schrift_lobster", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.LOBSTER))
    @Test fun proFontBebas() = shoot("schrift_bebas", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.BEBAS))
    @Test fun proFontComfortaa() = shoot("schrift_comfortaa", "w891dp-h411dp-land", dark = true, ClockSettings(font = ClockFont.COMFORTAA))
}
