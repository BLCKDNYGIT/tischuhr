package app.tischuhr.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.tischuhr.settings.ClockSettings
import app.tischuhr.theme.ColorSchemeProvider

/** Einstellungen als Fenster in der Bildschirmmitte; der Inhalt scrollt, Titel und Schließen bleiben stehen. */
@Composable
fun SettingsDialog(
    settings: ClockSettings,
    schemes: List<ColorSchemeProvider>,
    onChange: ((ClockSettings) -> ClockSettings) -> Unit,
    onDismiss: () -> Unit,
    actions: SettingsActions = SettingsActions(),
    /** Nur für Vorschauen; sonst öffnet sich der zuletzt genutzte Reiter (beim ersten Mal "Uhrzeit"). */
    initialTab: SettingsTab? = null,
) {
    var tab by rememberSaveable {
        mutableStateOf(initialTab ?: SettingsTab.entries.getOrElse(settings.settingsTab) { SettingsTab.CLOCK })
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .heightIn(max = 720.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 6.dp,
        ) {
            Column {
                Row(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Einstellungen", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Fertig") }
                }
                PrimaryTabRow(
                    selectedTabIndex = tab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    SettingsTab.entries.forEach { t ->
                        Tab(selected = tab == t, onClick = {
                            tab = t
                            if (settings.settingsTab != t.ordinal) onChange { it.copy(settingsTab = t.ordinal) }
                        }, text = { Text(t.label) })
                    }
                }
                SettingsContent(
                    tab = tab,
                    settings = settings,
                    schemes = schemes,
                    actions = actions,
                    onChange = onChange,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }
    }
}
