package app.tischuhr.clock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color

/** Wie stark der Nachtmodus abdunkelt (0 = gar nicht, 1 = schwarz). */
const val NIGHT_DIM = 0.55f

/** Warmton für den Blaufilter: wird multipliziert, Weiß wird dadurch bernsteinfarben, Schwarz bleibt Schwarz. */
val BLUE_FILTER_TINT = Color(0xFFFFD9A0)

/** Legt Nacht-Abdunklung und Blaufilter über alles darunter. Fängt keine Berührungen ab. */
@Composable
fun ScreenFilters(night: Boolean, blueFilter: Boolean, modifier: Modifier = Modifier) {
    if (!night && !blueFilter) return
    Canvas(modifier.fillMaxSize()) {
        if (blueFilter) drawRect(BLUE_FILTER_TINT, blendMode = BlendMode.Multiply)
        if (night) drawRect(Color.Black.copy(alpha = NIGHT_DIM))
    }
}
