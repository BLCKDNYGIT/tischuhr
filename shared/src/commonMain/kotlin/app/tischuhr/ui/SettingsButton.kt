package app.tischuhr.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Dezentes Zahnrad, das die Einstellungen öffnet. */
@Composable
fun SettingsButton(color: Color, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(56.dp).semantics { contentDescription = "Einstellungen" },
    ) {
        Canvas(Modifier.size(28.dp)) {
            val r = size.minDimension / 2f
            val stroke = r * 0.16f
            // Zähne
            for (i in 0 until 8) {
                val a = i * PI.toFloat() / 4f
                val dir = Offset(cos(a), sin(a))
                drawLine(color, center + dir * (r * 0.62f), center + dir * (r * 0.92f), strokeWidth = r * 0.26f, cap = StrokeCap.Butt)
            }
            drawCircle(color, radius = r * 0.62f, style = Stroke(stroke))
            drawCircle(color, radius = r * 0.24f, style = Stroke(stroke))
        }
    }
}
