package app.tischuhr.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.tischuhr.clock.TimeZones
import app.tischuhr.clock.fontFamily
import app.tischuhr.clock.fontWeight
import app.tischuhr.settings.ClockFont
import app.tischuhr.settings.ClockSettings
import app.tischuhr.settings.ClockSize
import app.tischuhr.settings.ClockWeight
import app.tischuhr.settings.DialStyle
import app.tischuhr.settings.ThemeMode
import app.tischuhr.theme.ColorSchemeProvider
import app.tischuhr.theme.ImportedSchemeProvider
import app.tischuhr.theme.ClockColorScheme
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.FlowRow

enum class SettingsTab(val label: String) { CLOCK("Uhrzeit"), LOOK("Aussehen"), FEATURES("Funktionen") }

/** Was die Einstellungen außer Werte ändern noch auslösen können. */
class SettingsActions(
    /** Pro-Ausgabe: Farbschema-Editor, weitere Schriften, Import, Widget. */
    val isPro: Boolean = false,
    val supportsImport: Boolean = false,
    val saveScheme: (ClockColorScheme) -> Unit = {},
    val supportsWidget: Boolean = false,
    val supportsPersonalInfo: Boolean = true,
    val hasCalendarPermission: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val importMessage: String? = null,
    val importScheme: () -> Unit = {},
    val importFont: () -> Unit = {},
    val saveSchemeTemplate: () -> Unit = {},
    val importedFonts: List<String> = emptyList(),
    val loadFont: (String) -> FontFamily? = { null },
    val deleteFont: (String) -> Unit = {},
    val deleteScheme: (ImportedSchemeProvider) -> Unit = {},
    val requestCalendarPermission: () -> Unit = {},
    val openNotificationAccess: () -> Unit = {},
)

private typealias Change = ((ClockSettings) -> ClockSettings) -> Unit

@Composable
fun SettingsContent(
    tab: SettingsTab,
    settings: ClockSettings,
    schemes: List<ColorSchemeProvider>,
    actions: SettingsActions,
    onChange: Change,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        when (tab) {
            SettingsTab.CLOCK -> ClockTab(settings, onChange)
            SettingsTab.LOOK -> LookTab(settings, schemes, actions, onChange)
            SettingsTab.FEATURES -> FeaturesTab(settings, actions, onChange)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ClockTab(settings: ClockSettings, onChange: Change) {
    SectionTitle("Darstellung")
    SwitchRow("Analoge Uhr", settings.analog, hint = if (settings.analog) "Zeiger-Uhr" else "Digitale Ziffern") { v ->
        onChange { it.copy(analog = v) }
    }
    Text("Größe", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
    Segmented(ClockSize.entries, settings.size, { it.label }) { v -> onChange { it.copy(size = v) } }
    SwitchRow(if (settings.analog) "Sekundenzeiger" else "Sekunden anzeigen", settings.showSeconds) { v ->
        onChange { it.copy(showSeconds = v) }
    }
    SwitchRow("24-Stunden-Format", settings.use24Hour) { v -> onChange { it.copy(use24Hour = v) } }

    SectionTitle("Datum")
    SwitchRow("Datum anzeigen", settings.showDate) { v -> onChange { it.copy(showDate = v) } }
    if (settings.showDate) {
        SwitchRow("Wochentag", settings.showWeekday) { v -> onChange { it.copy(showWeekday = v) } }
        SwitchRow("Kalenderwoche", settings.showWeekNumber, hint = "z. B. „KW 50“") { v ->
            onChange { it.copy(showWeekNumber = v) }
        }
    }

    SectionTitle("Weitere Anzeigen")
    SwitchRow("Akkustand", settings.showBattery) { v -> onChange { it.copy(showBattery = v) } }
    SwitchRow("Zweite Zeitzone", settings.secondZoneEnabled) { v -> onChange { it.copy(secondZoneEnabled = v) } }
    if (settings.secondZoneEnabled) {
        Dropdown(
            label = "Stadt",
            value = TimeZones.label(settings.secondZoneId),
            options = TimeZones.choices.map { it.first },
        ) { index -> onChange { it.copy(secondZoneId = TimeZones.choices[index].second) } }
    }
}

@Composable
private fun LookTab(settings: ClockSettings, schemes: List<ColorSchemeProvider>, actions: SettingsActions, onChange: Change) {
    SectionTitle("Modus")
    Segmented(
        listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK),
        settings.themeMode,
        { mapOf(ThemeMode.SYSTEM to "System", ThemeMode.LIGHT to "Hell", ThemeMode.DARK to "Dunkel").getValue(it) },
    ) { v -> onChange { it.copy(themeMode = v) } }

    SectionTitle("Farbschema")
    var editorOpen by remember { mutableStateOf(false) }
    var editorScheme by remember { mutableStateOf<ClockColorScheme?>(null) }
    schemes.forEach { provider ->
        val own = provider as? ImportedSchemeProvider
        ChoiceRow(
            settings.schemeId == provider.id,
            { onChange { it.copy(schemeId = provider.id) } },
            trailing = own?.let { p ->
                {
                    Row {
                        if (actions.isPro) SmallTextButton("Bearbeiten") { editorScheme = p.load(); editorOpen = true }
                        SmallTextButton("Entfernen") { actions.deleteScheme(p) }
                    }
                }
            },
        ) {
            Text(provider.displayName, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    ProButtons(actions.isPro) {
        ProButton("Neues Farbschema …", actions.isPro) { editorScheme = null; editorOpen = true }
    }
    if (actions.isPro && actions.supportsImport) {
        AdvancedRow("Für Fortgeschrittene:") {
            SmallTextButton("Datei importieren", actions.importScheme)
            SmallTextButton("Vorlage speichern", actions.saveSchemeTemplate)
        }
    }
    if (editorOpen) {
        SchemeEditorDialog(
            initial = editorScheme,
            previewFont = settings.font.fontFamily(),
            onSave = {
                actions.saveScheme(it)
                editorOpen = false
            },
            onDismiss = { editorOpen = false },
        )
    }

    if (settings.analog) {
        SectionTitle("Zifferblatt")
        DialStyle.entries.forEach { style ->
            ChoiceRow(settings.dial == style, { onChange { it.copy(dial = style) } }) {
                Text(style.label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

    SectionTitle("Schriftart")
    ClockFont.entries.filter { !it.pro }.forEach { font ->
        ChoiceRow(settings.font == font, { onChange { it.copy(font = font) } }) {
            Text("${font.label}  12:34", style = MaterialTheme.typography.bodyLarge.copy(fontFamily = font.fontFamily()))
        }
    }
    val proFonts = ClockFont.entries.filter { it.pro && it != ClockFont.CUSTOM }
    val proSelected = settings.font in proFonts
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = proSelected,
            enabled = actions.isPro,
            onClick = { if (!proSelected) onChange { it.copy(font = proFonts.first()) } },
        )
        FontDropdown(
            current = settings.font.takeIf { proSelected },
            fonts = proFonts,
            enabled = actions.isPro,
            modifier = Modifier.weight(1f),
        ) { f -> onChange { it.copy(font = f) } }
        if (!actions.isPro) {
            ProBadge()
            Spacer(Modifier.width(12.dp))
        }
    }
    actions.importedFonts.forEach { name ->
        val family = remember(name) { actions.loadFont(name) }
        ChoiceRow(
            settings.font == ClockFont.CUSTOM && settings.customFontFile == name,
            { onChange { it.copy(font = ClockFont.CUSTOM, customFontFile = name) } },
            trailing = { SmallTextButton("Entfernen") { actions.deleteFont(name) } },
        ) {
            Text(
                "${name.substringBeforeLast('.')}  12:34",
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = family ?: FontFamily.SansSerif),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    if (actions.isPro && actions.supportsImport) {
        AdvancedRow("Für Fortgeschrittene:") {
            SmallTextButton("Schriftdatei importieren", actions.importFont)
        }
    }
    actions.importMessage?.let {
        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    SectionTitle("Schriftstärke")
    ClockWeight.entries.forEach { weight ->
        ChoiceRow(settings.weight == weight, { onChange { it.copy(weight = weight) } }) {
            Text(
                weight.label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = settings.font.fontFamily(),
                    fontWeight = weight.fontWeight(),
                ),
            )
        }
    }
}

@Composable
private fun FeaturesTab(settings: ClockSettings, actions: SettingsActions, onChange: Change) {
    SectionTitle("Nacht")
    SwitchRow("Nachtmodus", settings.nightMode, hint = "Dunkel und gedimmt im gewählten Zeitraum") { v ->
        onChange { it.copy(nightMode = v) }
    }
    if (settings.nightMode) {
        HourStepper("Von", settings.nightStartHour) { h -> onChange { it.copy(nightStartHour = h) } }
        HourStepper("Bis", settings.nightEndHour) { h -> onChange { it.copy(nightEndHour = h) } }
    }
    SwitchRow("Blaufilter", settings.blueFilter, hint = "Warmer Farbton, angenehmer am Abend") { v ->
        onChange { it.copy(blueFilter = v) }
    }

    SectionTitle("Informationen")
    if (actions.supportsPersonalInfo) {
        SwitchRow(
            "Nächster Termin",
            settings.showNextEvent,
            hint = "Aus deinem Kalender, nächste 24 Stunden",
        ) { v ->
            onChange { it.copy(showNextEvent = v) }
            if (v && !actions.hasCalendarPermission) actions.requestCalendarPermission()
        }
        if (settings.showNextEvent && !actions.hasCalendarPermission) {
            TextButton(onClick = actions.requestCalendarPermission) { Text("Kalenderzugriff erlauben …") }
        }
    }
    SwitchRow("Wetter", settings.showWeather, hint = "Temperatur und Symbol, Daten von Open-Meteo") { v ->
        onChange { it.copy(showWeather = v) }
    }
    if (settings.showWeather) {
        CityField(settings.weatherCity) { city -> onChange { it.copy(weatherCity = city) } }
    }
    if (actions.supportsPersonalInfo) {
        SwitchRow(
            "Benachrichtigungs-Punkt",
            settings.showNotificationDot,
            hint = "Dezenter Punkt bei ungelesenen Nachrichten",
        ) { v ->
            onChange { it.copy(showNotificationDot = v) }
            if (v && !actions.hasNotificationAccess) actions.openNotificationAccess()
        }
        if (settings.showNotificationDot && !actions.hasNotificationAccess) {
            TextButton(onClick = actions.openNotificationAccess) { Text("Benachrichtigungszugriff erlauben …") }
        }
    }

    SectionTitle("Bildschirm")
    SwitchRow("Bildschirm anlassen", settings.keepScreenOn) { v -> onChange { it.copy(keepScreenOn = v) } }

    if (actions.supportsWidget) {
        SectionTitle("Widget")
        Text(
            "Lange auf den Startbildschirm drücken, „Widgets“ wählen und „Tischuhr“ hinzufügen.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        SectionTitle("Widget")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Startbildschirm-Widget",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            )
            Spacer(Modifier.width(8.dp))
            ProBadge()
        }
    }
}

@Composable
private fun <T> Segmented(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
            ) { Text(label(option)) }
        }
    }
}

@Composable
private fun Dropdown(label: String, value: String, options: List<String>, onSelect: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Column {
            TextButton(onClick = { open = true }) { Text("$value  ▾") }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                options.forEachIndexed { i, o ->
                    DropdownMenuItem(text = { Text(o) }, onClick = { open = false; onSelect(i) })
                }
            }
        }
    }
}

@Composable
private fun HourStepper(label: String, hour: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        TextButton(onClick = { onChange((hour + 23) % 24) }) { Text("–") }
        Text("${hour.toString().padStart(2, '0')}:00", style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = { onChange((hour + 1) % 24) }) { Text("+") }
    }
}

@Composable
private fun CityField(city: String, onDone: (String) -> Unit) {
    var text by remember(city) { mutableStateOf(city) }
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text("Stadt") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone(text.trim()) }),
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
    )
}

@Composable
private fun ProButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled) { Text(text) }
}

/** Import-Knöpfe; ohne Pro ausgegraut und mit "Pro"-Hinweis. */
@Composable
private fun ProButtons(enabled: Boolean, content: @Composable () -> Unit) {
    FlowRow(
        Modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        content()
        if (!enabled) ProBadge()
    }
}

@Composable
private fun ProBadge() {
    Text("Pro", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun SmallTextButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun AdvancedRow(label: String, content: @Composable () -> Unit) {
    FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

/** Auswahlliste der Pro-Schriften; jeder Eintrag wird in seiner eigenen Schrift gezeigt. */
@Composable
private fun FontDropdown(
    current: ClockFont?,
    fonts: List<ClockFont>,
    enabled: Boolean,
    modifier: Modifier,
    onSelect: (ClockFont) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        val label = current?.let { "${it.label}  12:34" } ?: "Weitere Schriften (${fonts.size}) …"
        TextButton(onClick = { open = true }, enabled = enabled) {
            Text(
                "$label  ▾",
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = current?.fontFamily()),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            fonts.forEach { f ->
                DropdownMenuItem(
                    text = { Text("${f.label}  12:34", style = MaterialTheme.typography.bodyLarge.copy(fontFamily = f.fontFamily())) },
                    onClick = {
                        open = false
                        onSelect(f)
                    },
                )
            }
        }
    }
}

@Composable
private fun ChoiceRow(
    selected: Boolean,
    onSelect: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Box(Modifier.weight(1f)) { content() }
        trailing?.invoke()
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
