package app.tischuhr

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import app.tischuhr.clock.ClockScreen
import app.tischuhr.clock.InfoData
import app.tischuhr.clock.LocalCustomFont
import app.tischuhr.clock.ScreenFilters
import app.tischuhr.platform.CalendarEvent
import app.tischuhr.platform.WeatherInfo
import app.tischuhr.settings.ClockFont
import app.tischuhr.theme.BuiltInSchemes
import app.tischuhr.theme.ColorSchemeJson
import app.tischuhr.theme.ImportedSchemeProvider
import app.tischuhr.theme.SchemeTemplate
import app.tischuhr.ui.SettingsActions
import kotlinx.coroutines.flow.flowOf
import app.tischuhr.clock.clockTicks
import app.tischuhr.clock.currentLocalDateTime
import app.tischuhr.platform.PlatformServices
import app.tischuhr.settings.ClockSettings
import app.tischuhr.settings.SettingsRepository
import app.tischuhr.settings.ThemeMode
import app.tischuhr.theme.ClockColors
import app.tischuhr.theme.ThemeRegistry
import app.tischuhr.ui.SettingsButton
import app.tischuhr.ui.SettingsDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val GEAR_VISIBLE_MS = 4_000L

/**
 * Einstieg für alle Plattformen.
 * @param interactive false für den Bildschirmschoner: keine Einstellungen per Antippen.
 */
@Composable
fun TischuhrApp(
    services: PlatformServices,
    repository: SettingsRepository,
    interactive: Boolean = true,
) {
    val settings by repository.settings.collectAsState(initial = null)
    val stored = settings ?: run {
        // Bis die Einstellungen geladen sind (wenige Millisekunden): schwarzer Bildschirm statt Aufblitzen.
        Box(Modifier.fillMaxSize())
        return
    }
    // Free: Pro-Schriften fallen auf Standard zurück.
    val current = if (!services.isPro && stored.font.pro) stored.copy(font = ClockFont.STANDARD) else stored

    // Wird nach einem Import hochgezählt, damit neue Farbschemata und Schriften geladen werden.
    var importVersion by remember { mutableIntStateOf(0) }
    val registry = remember(services, importVersion) { ThemeRegistry(services.extraSchemeProviders) }

    val now by remember(current.showSeconds) { clockTicks(current.showSeconds) }
        .collectAsState(initial = currentLocalDateTime())
    val night = current.isNight(now.hour)

    val dark = night || when (current.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val scheme = remember(current.schemeId, registry) { registry.resolve(current.schemeId) }
    val colors = scheme.colors(dark).let {
        // Einbrennschutz: im Dunkelmodus immer reines Schwarz als Hintergrund.
        if (dark && current.burnInProtection) it.copy(background = Color.Black) else it
    }

    LaunchedEffect(current.keepScreenOn) { services.setKeepScreenOn(current.keepScreenOn) }

    val battery by services.battery.collectAsState(initial = null)
    val permissionVersion by services.permissionChanges.collectAsState(initial = 0)
    val weather by remember(current.showWeather, current.weatherCity) {
        if (current.showWeather && current.weatherCity.isNotBlank()) services.weather(current.weatherCity) else flowOf(null)
    }.collectAsState(initial = null as WeatherInfo?)
    val nextEvent by remember(current.showNextEvent, permissionVersion) {
        if (current.showNextEvent && services.supportsPersonalInfo) services.nextCalendarEvent else flowOf(null)
    }.collectAsState(initial = null as CalendarEvent?)
    val notificationCount by remember(current.showNotificationDot) {
        if (current.showNotificationDot && services.supportsPersonalInfo) services.notificationCount else flowOf(0)
    }.collectAsState(initial = 0)
    val info = InfoData(battery, weather, nextEvent, notificationCount)

    val customFont = remember(current.customFontFile, importVersion) {
        current.customFontFile.takeIf { it.isNotEmpty() }?.let { services.loadImportedFont(it) }
    }

    var showSettings by rememberSaveable { mutableStateOf(false) }
    // Antippen blendet nur das Zahnrad ein; erst ein Tipp darauf öffnet die Einstellungen.
    var gearVisible by remember { mutableStateOf(false) }
    LaunchedEffect(gearVisible) {
        if (gearVisible) {
            delay(GEAR_VISIBLE_MS)
            gearVisible = false
        }
    }
    val scope = rememberCoroutineScope()
    val onChange: ((ClockSettings) -> ClockSettings) -> Unit = { transform ->
        scope.launch { repository.update(transform) }
    }

    var importMessage by remember { mutableStateOf<String?>(null) }
    val importedFonts = remember(importVersion) { services.importedFonts() }
    val actions = SettingsActions(
        isPro = services.isPro,
        supportsImport = services.supportsImport,
        saveScheme = { scheme ->
            services.storeImportedFile(IMPORT_SCHEMES, ImportedSchemeProvider.fileNameFor(scheme), ColorSchemeJson.encode(scheme).encodeToByteArray())
            importVersion++
            onChange { it.copy(schemeId = ImportedSchemeProvider.PREFIX + scheme.id) }
            importMessage = "Farbschema „${scheme.name}“ gespeichert."
        },
        supportsWidget = services.supportsWidget,
        supportsPersonalInfo = services.supportsPersonalInfo,
        // permissionVersion lesen, damit sich die Hinweise nach Rückkehr aus den Systemeinstellungen aktualisieren.
        hasCalendarPermission = permissionVersion >= 0 && services.hasCalendarPermission,
        hasNotificationAccess = permissionVersion >= 0 && services.hasNotificationAccess,
        importMessage = importMessage,
        importedFonts = importedFonts,
        loadFont = services::loadImportedFont,
        // Alle Dateitypen zulassen: viele Dateimanager kennen den Typ von .json/.ttf nicht und grauen sie sonst aus.
        // Ob die Datei passt, prüfen wir selbst.
        importScheme = {
            services.pickFile(listOf("*/*")) { file ->
                importMessage = importScheme(services, file.bytes) { id ->
                    importVersion++
                    onChange { it.copy(schemeId = id) }
                }
            }
        },
        importFont = {
            services.pickFile(listOf("*/*")) { file ->
                importMessage = importFont(services, file.name, file.bytes) { stored ->
                    importVersion++
                    onChange { it.copy(font = ClockFont.CUSTOM, customFontFile = stored) }
                }
            }
        },
        saveSchemeTemplate = {
            services.saveFile(SchemeTemplate.FILE_NAME, SchemeTemplate.json.encodeToByteArray()) { ok ->
                importMessage = if (ok) {
                    "Vorlage gespeichert. Farben anpassen, „id“ und „name“ ändern, dann importieren."
                } else {
                    "Vorlage konnte nicht gespeichert werden."
                }
            }
        },
        deleteScheme = { provider ->
            services.deleteImportedFile(IMPORT_SCHEMES, provider.fileName)
            importVersion++
            if (current.schemeId == provider.id) onChange { it.copy(schemeId = BuiltInSchemes.GRAYSCALE_ID) }
            importMessage = "Farbschema „${provider.displayName}“ entfernt."
        },
        deleteFont = { name ->
            services.deleteImportedFile(IMPORT_FONTS, name)
            importVersion++
            if (current.font == ClockFont.CUSTOM && current.customFontFile == name) {
                onChange { it.copy(font = ClockFont.STANDARD, customFontFile = "") }
            }
            importMessage = "Schrift „${name.substringBeforeLast('.')}“ entfernt."
        },
        requestCalendarPermission = services::requestCalendarPermission,
        openNotificationAccess = services::openNotificationAccessSettings,
    )

    CompositionLocalProvider(LocalCustomFont provides customFont) {
    MaterialTheme(colorScheme = materialColors(colors, dark)) {
        Box(Modifier.fillMaxSize()) {
            val clickModifier = if (interactive) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { gearVisible = !gearVisible }
            } else {
                Modifier
            }
            ClockScreen(
                now = now,
                settings = current,
                info = info,
                colors = colors,
                modifier = clickModifier,
            )
            ScreenFilters(night = night, blueFilter = current.blueFilter)

            if (interactive) {
                AnimatedVisibility(
                    visible = gearVisible && !showSettings,
                    modifier = Modifier.align(Alignment.BottomEnd).safeDrawingPadding().padding(16.dp),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    SettingsButton(color = colors.time.copy(alpha = 0.85f)) {
                        gearVisible = false
                        showSettings = true
                    }
                }
            }

            if (interactive && showSettings) {
                SettingsDialog(
                    settings = current,
                    schemes = registry.available,
                    actions = actions,
                    onChange = onChange,
                    onDismiss = {
                        showSettings = false
                        importMessage = null
                    },
                )
            }
        }
    }
    }
}

private fun materialColors(c: ClockColors, dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = c.accent,
        onPrimary = c.background,
        background = c.background,
        onBackground = c.time,
        surface = c.background,
        onSurface = c.time,
        onSurfaceVariant = c.secondary,
        surfaceContainerLow = lerp(c.background, c.time, 0.08f),
        outline = c.secondary,
    )
} else {
    lightColorScheme(
        primary = c.accent,
        onPrimary = c.background,
        background = c.background,
        onBackground = c.time,
        surface = c.background,
        onSurface = c.time,
        onSurfaceVariant = c.secondary,
        surfaceContainerLow = lerp(c.background, c.time, 0.05f),
        outline = c.secondary,
    )
}

private const val IMPORT_SCHEMES = "schemes"
private const val IMPORT_FONTS = "fonts"

/** Prüft und speichert eine Farbschema-Datei; liefert die Meldung für den Nutzer. */
fun importScheme(services: PlatformServices, bytes: ByteArray, onImported: (String) -> Unit): String =
    try {
        val scheme = ColorSchemeJson.parse(bytes.decodeToString())
        services.storeImportedFile(IMPORT_SCHEMES, ImportedSchemeProvider.fileNameFor(scheme), bytes)
        onImported(ImportedSchemeProvider.PREFIX + scheme.id)
        "Farbschema „${scheme.name}“ importiert."
    } catch (e: Exception) {
        "Kein gültiges Farbschema: ${e.message}"
    }

/** Prüft und speichert eine Schriftdatei; liefert die Meldung für den Nutzer. */
fun importFont(services: PlatformServices, name: String, bytes: ByteArray, onImported: (String) -> Unit): String {
    val ext = name.substringAfterLast('.', "").lowercase()
    // TrueType beginnt mit 00 01 00 00 oder "true", OpenType mit "OTTO".
    val head = bytes.take(4).map { it.toInt() and 0xFF }
    val looksLikeFont = head == listOf(0, 1, 0, 0) || head == "OTTO".map { it.code } || head == "true".map { it.code }
    if (!looksLikeFont) return "„$name“ ist keine TTF- oder OTF-Schrift."
    val fileName = if (ext in setOf("ttf", "otf")) name else "$name.${if (head[0] == 'O'.code) "otf" else "ttf"}"
    val stored = services.storeImportedFile(IMPORT_FONTS, fileName, bytes)
    if (services.loadImportedFont(stored) == null) {
        services.deleteImportedFile(IMPORT_FONTS, stored)
        return "Die Schrift „$name“ konnte nicht gelesen werden."
    }
    onImported(stored)
    return "Schrift „${stored.substringBeforeLast('.')}“ importiert."
}
