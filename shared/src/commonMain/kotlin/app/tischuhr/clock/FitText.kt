package app.tischuhr.clock

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.math.min

/** Reine Rechenlogik: wie stark muss ein Text skaliert werden, damit er in die Fläche passt? */
fun fitScale(textWidth: Float, textHeight: Float, maxWidth: Float, maxHeight: Float): Float {
    if (textWidth <= 0f || textHeight <= 0f) return 1f
    return min(maxWidth / textWidth, maxHeight / textHeight)
}

/**
 * Größte Schriftgröße, bei der [text] einzeilig in [maxWidthPx] x [maxHeightPx] passt,
 * höchstens [maxSize].
 */
fun fitFontSize(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    maxWidthPx: Float,
    maxHeightPx: Float,
    density: Density,
    maxSize: TextUnit = 1000.sp,
): TextUnit {
    val reference = 100.sp
    val result = measurer.measure(text, style.copy(fontSize = reference), softWrap = false, maxLines = 1, density = density)
    val scale = fitScale(result.size.width.toFloat(), result.size.height.toFloat(), maxWidthPx, maxHeightPx)
    val fitted = reference.value * scale
    return min(fitted, maxSize.value).coerceAtLeast(1f).sp
}
