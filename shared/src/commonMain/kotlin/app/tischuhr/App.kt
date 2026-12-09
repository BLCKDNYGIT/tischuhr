package app.tischuhr

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import app.tischuhr.clock.ClockScreen
import app.tischuhr.clock.clockTicks
import app.tischuhr.clock.currentLocalDateTime
import app.tischuhr.platform.PlatformServices
import app.tischuhr.settings.ClockSettings
import app.tischuhr.settings.SettingsRepository
import app.tischuhr.settings.ThemeMode
import app.tischuhr.theme.ClockColors
import app.tischuhr.theme.ThemeRegistry
import app.tischuhr.ui.SettingsContent
import kotlinx.coroutines.launch

/**
 * Einstieg für alle Plattformen.
 * @param interactive false für den Bildschirmschoner: keine Einstellungen per Antippen.
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    val scope = rememberCoroutineScope()
    val onChange: ((ClockSettings) -> ClockSettings) -> Unit = { transform ->
        scope.launch { repository.update(transform) }
    }

    MaterialTheme(colorScheme = materialColors(colors, dark)) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 840.dp
            val clickModifier = if (interactive) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { showSettings = !showSettings }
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

            if (interactive && wide) {
                // Tablets: schmales Panel am rechten Rand, die Uhr bleibt sichtbar.
                AnimatedVisibility(
                    visible = showSettings,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    enter = slideInHorizontally { it },
                    exit = slideOutHorizontally { it },
                ) {
                    Surface(
                        modifier = Modifier.width(380.dp).fillMaxHeight(),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                    ) {
                        SettingsContent(
                            settings = current,
                            schemes = registry.available,
                            onChange = onChange,
                            modifier = Modifier.safeDrawingPadding(),
                        )
                    }
                }
            } else if (interactive && showSettings) {
                // Smartphones: Blatt von unten.
                ModalBottomSheet(onDismissRequest = { showSettings = false }) {
                    SettingsContent(settings = current, schemes = registry.available, onChange = onChange)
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
