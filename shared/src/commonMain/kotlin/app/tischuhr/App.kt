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
    val current = settings ?: run {
        // Bis die Einstellungen geladen sind (wenige Millisekunden): schwarzer Bildschirm statt Aufblitzen.
        Box(Modifier.fillMaxSize())
        return
    }

    val registry = remember(services) { ThemeRegistry(services.extraSchemeProviders) }
    val dark = when (current.themeMode) {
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

    val now by remember(current.showSeconds) { clockTicks(current.showSeconds) }
        .collectAsState(initial = currentLocalDateTime())
    val battery by services.battery.collectAsState(initial = null)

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
                battery = battery,
                colors = colors,
                modifier = clickModifier,
            )

            if (interactive) {
                AnimatedVisibility(
                    visible = gearVisible && !showSettings,
                    modifier = Modifier.align(Alignment.BottomEnd).safeDrawingPadding().padding(16.dp),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    SettingsButton(color = colors.secondary) {
                        gearVisible = false
                        showSettings = true
                    }
                }
            }

            if (interactive && showSettings) {
                SettingsDialog(
                    settings = current,
                    schemes = registry.available,
                    onChange = onChange,
                    onDismiss = { showSettings = false },
                )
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
