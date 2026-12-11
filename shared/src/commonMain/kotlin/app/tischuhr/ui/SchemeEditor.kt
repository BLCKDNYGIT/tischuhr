package app.tischuhr.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.tischuhr.theme.ClockColorScheme
import app.tischuhr.theme.ClockColors
import app.tischuhr.theme.Hsv
import app.tischuhr.theme.SchemeGenerator
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/** Grundfarben zum schnellen Antippen. */
private val PALETTE = listOf(
    0xFFE53935, 0xFFD81B60, 0xFF8E24AA, 0xFF5E35B1, 0xFF3949AB, 0xFF1E88E5,
    0xFF039BE5, 0xFF00ACC1, 0xFF00897B, 0xFF43A047, 0xFF7CB342, 0xFFC0CA33,
    0xFFFDD835, 0xFFFFB300, 0xFFFB8C00, 0xFFF4511E, 0xFF6D4C41, 0xFF78909C,
    0xFF9E9E9E, 0xFF37474F,
).map { Color(it) }

private enum class Role(val label: String) { TIME("Uhrzeit"), SECONDARY("Datum und Infos"), ACCENT("Akzent (Zeiger)"), BACKGROUND("Hintergrund") }

private fun ClockColors.get(r: Role) = when (r) {
    Role.TIME -> time
    Role.SECONDARY -> secondary
    Role.ACCENT -> accent
    Role.BACKGROUND -> background
}

private fun ClockColors.with(r: Role, c: Color) = when (r) {
    Role.TIME -> copy(time = c)
    Role.SECONDARY -> copy(secondary = c)
    Role.ACCENT -> copy(accent = c)
    Role.BACKGROUND -> copy(background = c)
}

/**
 * Farbschema in der App bauen (Pro): eine Grundfarbe antippen, der Rest wird passend erzeugt.
 * Wer mag, stimmt danach jede Farbe einzeln mit dem Farbrad ab.
 */
@Composable
fun SchemeEditorDialog(
    initial: ClockColorScheme?,
    previewFont: FontFamily,
    onSave: (ClockColorScheme) -> Unit,
    onDismiss: () -> Unit,
) {
    val start = remember { initial ?: SchemeGenerator.fromBase(PALETTE[5], "", "") }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var light by remember { mutableStateOf(start.light) }
    var dark by remember { mutableStateOf(start.dark) }
    var editDark by remember { mutableStateOf(true) }
    var role by remember { mutableStateOf(Role.TIME) }

    val editing = if (editDark) dark else light
    fun set(c: Color) {
        if (editDark) dark = dark.with(role, c) else light = light.with(role, c)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        Surface(
            modifier = Modifier.padding(16.dp).widthIn(max = 560.dp).fillMaxWidth().heightIn(max = 760.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 8.dp,
        ) {
            Column {
                Row(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (initial == null) "Neues Farbschema" else "Farbschema bearbeiten",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismiss) { Text("Abbrechen") }
                    Button(
                        enabled = name.isNotBlank(),
                        onClick = {
                            val id = initial?.id ?: SchemeGenerator.idFor(name)
                            onSave(ClockColorScheme(id, name.trim(), light, dark))
                        },
                    ) { Text("Speichern") }
                }
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(30) },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SchemePreview("Hell", light, previewFont, !editDark, Modifier.weight(1f)) { editDark = false }
                        SchemePreview("Dunkel", dark, previewFont, editDark, Modifier.weight(1f)) { editDark = true }
                    }

                    EditorTitle("Grundfarbe")
                    Text(
                        "Eine Farbe antippen – alle anderen Farben passen sich an.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PALETTE.forEach { c ->
                            Swatch(c, selected = false, size = 36) {
                                val s = SchemeGenerator.fromBase(c, "", "")
                                light = s.light
                                dark = s.dark
                            }
                        }
                    }

                    EditorTitle("Feinabstimmung")
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        listOf(false to "Hell", true to "Dunkel").forEachIndexed { i, (d, label) ->
                            SegmentedButton(
                                selected = editDark == d,
                                onClick = { editDark = d },
                                shape = SegmentedButtonDefaults.itemShape(i, 2),
                            ) { Text(label) }
                        }
                    }
                    Role.entries.forEach { r ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    if (r == role) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { role = r }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(r.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Swatch(editing.get(r), selected = r == role, size = 28) { role = r }
                        }
                    }

                    val hsv = Hsv.of(editing.get(role))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ColorWheel(hsv, Modifier.size(220.dp)) { h, s -> set(Hsv(h, s, hsv.v.coerceAtLeast(0.05f)).toColor()) }
                    }
                    Text("Helligkeit", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = hsv.v, onValueChange = { set(Hsv(hsv.h, hsv.s, it).toColor()) })

                    val contrast = SchemeGenerator.contrast(editing.time, editing.background)
                    if (contrast < 3f) {
                        Text(
                            "Hinweis: Die Uhrzeit hebt sich im Modus „${if (editDark) "Dunkel" else "Hell"}“ kaum vom Hintergrund ab.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun EditorTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun SchemePreview(
    label: String,
    colors: ClockColors,
    font: FontFamily,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f)
                .border(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    RoundedCornerShape(14.dp),
                )
                .padding(3.dp)
                .background(colors.background, RoundedCornerShape(11.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("18:42", color = colors.time, fontSize = 30.sp, fontFamily = font, fontWeight = FontWeight.Light)
                Text("Fr, 11. Dezember", color = colors.secondary, fontSize = 10.sp, fontFamily = font)
                Spacer(Modifier.height(4.dp))
                Box(Modifier.size(width = 24.dp, height = 3.dp).background(colors.accent, RoundedCornerShape(2.dp)))
            }
        }
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun Swatch(color: Color, selected: Boolean, size: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .size(size.dp)
            .border(
                if (selected) 3.dp else 1.dp,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                CircleShape,
            )
            .padding(if (selected) 4.dp else 1.dp)
            .background(color, CircleShape)
            .clickable(onClick = onClick),
    )
}

/** Farbrad: Winkel = Farbton, Abstand zur Mitte = Sättigung. */
@Composable
private fun ColorWheel(hsv: Hsv, modifier: Modifier, onPick: (Float, Float) -> Unit) {
    val pick by rememberUpdatedState(onPick)
    fun handle(pos: Offset, w: Float, h: Float) {
        val r = min(w, h) / 2f
        val dx = pos.x - w / 2f
        val dy = pos.y - h / 2f
        val hue = ((atan2(dy, dx) * 180f / PI.toFloat()) + 360f) % 360f
        pick(hue, (hypot(dx, dy) / r).coerceIn(0f, 1f))
    }
    Canvas(
        modifier
            .pointerInput(Unit) { detectTapGestures { handle(it, size.width.toFloat(), size.height.toFloat()) } }
            .pointerInput(Unit) {
                detectDragGestures(onDragStart = { handle(it, size.width.toFloat(), size.height.toFloat()) }) { change, _ ->
                    handle(change.position, size.width.toFloat(), size.height.toFloat())
                }
            },
    ) {
        val r = size.minDimension / 2f
        val hues = (0..6).map { Color.hsv((it * 60f) % 360f, 1f, 1f) }
        drawCircle(Brush.sweepGradient(hues, center), r)
        drawCircle(Brush.radialGradient(listOf(Color.White, Color.White.copy(alpha = 0f)), center, r), r)
        drawCircle(Color.Black.copy(alpha = 1f - hsv.v), r)
        val a = hsv.h * PI.toFloat() / 180f
        val p = center + Offset(cos(a), sin(a)) * (hsv.s * r)
        drawCircle(Color.White, 11.dp.toPx(), p, style = Stroke(3.dp.toPx()))
        drawCircle(Color.Black, 13.dp.toPx(), p, style = Stroke(1.dp.toPx()))
    }
}
