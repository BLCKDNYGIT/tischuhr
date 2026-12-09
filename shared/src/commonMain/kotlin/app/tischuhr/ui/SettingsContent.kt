package app.tischuhr.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.tischuhr.clock.fontFamily
import app.tischuhr.clock.fontWeight
import app.tischuhr.settings.ClockFont
import app.tischuhr.settings.ClockSettings
import app.tischuhr.settings.ClockSize
import app.tischuhr.settings.ClockWeight
import app.tischuhr.settings.DialStyle
import app.tischuhr.settings.ThemeMode
import app.tischuhr.theme.ColorSchemeProvider

@Composable
fun SettingsContent(
    settings: ClockSettings,
    schemes: List<ColorSchemeProvider>,
    onChange: ((ClockSettings) -> ClockSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SectionTitle("Anzeige")
        SwitchRow(
            "Analoge Uhr",
            settings.analog,
            hint = if (settings.analog) "Zeiger-Uhr" else "Digitale Ziffern",
        ) { v -> onChange { it.copy(analog = v) } }
        Text("Größe", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ClockSize.entries.forEachIndexed { index, size ->
                SegmentedButton(
                    selected = settings.size == size,
                    onClick = { onChange { it.copy(size = size) } },
                    shape = SegmentedButtonDefaults.itemShape(index, ClockSize.entries.size),
                ) { Text(size.label) }
            }
        }
        if (settings.analog) {
            SectionTitle("Zifferblatt")
            DialStyle.entries.forEach { style ->
                ChoiceRow(
                    selected = settings.dial == style,
                    onSelect = { onChange { it.copy(dial = style) } },
                ) { Text(style.label, style = MaterialTheme.typography.bodyLarge) }
            }
            SectionTitle("Inhalt")
        }
        SwitchRow("Datum anzeigen", settings.showDate) { v -> onChange { it.copy(showDate = v) } }
        SwitchRow("Akkustand anzeigen", settings.showBattery) { v -> onChange { it.copy(showBattery = v) } }
        SwitchRow(if (settings.analog) "Sekundenzeiger" else "Sekunden anzeigen", settings.showSeconds) { v -> onChange { it.copy(showSeconds = v) } }
        SwitchRow("24-Stunden-Format", settings.use24Hour) { v -> onChange { it.copy(use24Hour = v) } }

        SectionTitle("Schriftart")
        ClockFont.entries.forEach { font ->
            ChoiceRow(
                selected = settings.font == font,
                onSelect = { onChange { it.copy(font = font) } },
            ) {
                Text(
                    "${font.label}  12:34",
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = font.fontFamily()),
                )
            }
        }

        SectionTitle("Schriftstärke")
        ClockWeight.entries.forEach { weight ->
            ChoiceRow(
                selected = settings.weight == weight,
                onSelect = { onChange { it.copy(weight = weight) } },
            ) {
                Text(
                    weight.label,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = settings.font.fontFamily(),
                        fontWeight = weight.fontWeight(),
                    ),
                )
            }
        }

        SectionTitle("Modus")
        val modes = listOf(ThemeMode.SYSTEM to "System", ThemeMode.LIGHT to "Hell", ThemeMode.DARK to "Dunkel")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, (mode, label) ->
                SegmentedButton(
                    selected = settings.themeMode == mode,
                    onClick = { onChange { it.copy(themeMode = mode) } },
                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                ) { Text(label) }
            }
        }

        SectionTitle("Farbschema")
        schemes.forEach { provider ->
            ChoiceRow(
                selected = settings.schemeId == provider.id,
                onSelect = { onChange { it.copy(schemeId = provider.id) } },
            ) {
                Text(provider.displayName, style = MaterialTheme.typography.bodyLarge)
            }
        }

        SectionTitle("Bildschirm")
        SwitchRow("Bildschirm anlassen", settings.keepScreenOn) { v -> onChange { it.copy(keepScreenOn = v) } }
        SwitchRow(
            "Einbrennschutz",
            settings.burnInProtection,
            hint = "Verschiebt die Anzeige jede Minute leicht; im Dunkelmodus reines Schwarz.",
        ) { v -> onChange { it.copy(burnInProtection = v) } }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ChoiceRow(selected: Boolean, onSelect: () -> Unit, content: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        content()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, hint: String? = null, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChecked(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (hint != null) {
                Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
