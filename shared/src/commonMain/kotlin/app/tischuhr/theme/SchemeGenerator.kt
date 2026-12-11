package app.tischuhr.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/** Farbton (0–360), Sättigung und Helligkeit (0–1). */
data class Hsv(val h: Float, val s: Float, val v: Float) {
    fun toColor(): Color = Color.hsv(h.mod(360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))

    companion object {
        fun of(c: Color): Hsv {
            val r = c.red; val g = c.green; val b = c.blue
            val mx = max(r, max(g, b)); val mn = min(r, min(g, b)); val d = mx - mn
            val h = when {
                d == 0f -> 0f
                mx == r -> 60f * (((g - b) / d).mod(6f))
                mx == g -> 60f * (((b - r) / d) + 2f)
                else -> 60f * (((r - g) / d) + 4f)
            }
            return Hsv(h, if (mx == 0f) 0f else d / mx, mx)
        }
    }
}

/** Baut aus einer einzigen Grundfarbe ein gut lesbares Schema für hell und dunkel. */
object SchemeGenerator {
    fun fromBase(base: Color, id: String, name: String): ClockColorScheme {
        val c = Hsv.of(base)
        val gray = c.s < 0.08f
        val dark = ClockColors(
            background = Color.Black,
            time = Hsv(c.h, min(c.s, 0.75f), max(c.v, 0.9f)).toColor(),
            secondary = Hsv(c.h, if (gray) 0f else c.s * 0.3f, 0.6f).toColor(),
            accent = Hsv(c.h, min(c.s, 0.85f), max(c.v, 0.75f)).toColor(),
        )
        val light = ClockColors(
            background = Hsv(c.h, if (gray) 0f else 0.05f, 0.97f).toColor(),
            time = Hsv(c.h, max(c.s, if (gray) 0f else 0.5f), min(c.v, 0.4f)).toColor(),
            secondary = Hsv(c.h, if (gray) 0f else c.s * 0.35f, 0.45f).toColor(),
            accent = Hsv(c.h, c.s, min(c.v, 0.65f)).toColor(),
        )
        return ClockColorScheme(id, name, light, dark)
    }

    /** Kontrast nach WCAG (1 bis 21). Ab etwa 3 ist große Schrift gut lesbar. */
    fun contrast(a: Color, b: Color): Float {
        val la = a.luminance() + 0.05f
        val lb = b.luminance() + 0.05f
        return max(la, lb) / min(la, lb)
    }

    /** Gültige, eindeutige ID aus dem Namen. */
    fun idFor(name: String, random: Random = Random.Default): String {
        val slug = name.lowercase()
            .replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
            .replace(Regex("[^a-z0-9]+"), "-").trim('-').take(24).ifEmpty { "schema" }
        return "$slug-${abs(random.nextInt()) % 10000}"
    }
}
