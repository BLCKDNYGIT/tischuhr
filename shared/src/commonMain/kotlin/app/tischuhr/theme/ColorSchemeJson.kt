package app.tischuhr.theme

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Dateiformat für Farbschemata (Version 1):
 *
 * {
 *   "formatVersion": 1,
 *   "id": "nachtblau",
 *   "name": "Nachtblau",
 *   "light": { "background": "#F4F6FA", "time": "#1B2A41", "secondary": "#5A6B85", "accent": "#3A6EA5" },
 *   "dark":  { "background": "#000000", "time": "#C9D6EA", "secondary": "#7D8DA6", "accent": "#6FA3DB" }
 * }
 *
 * Farben als #RRGGBB oder #AARRGGBB.
 */
object ColorSchemeJson {
    const val CURRENT_FORMAT_VERSION = 1

    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class FileColors(
        val background: String,
        val time: String,
        val secondary: String,
        val accent: String,
    )

    @Serializable
    private data class SchemeFile(
        val formatVersion: Int,
        val id: String,
        val name: String,
        val light: FileColors,
        val dark: FileColors,
    )

    class InvalidSchemeException(message: String) : IllegalArgumentException(message)

    fun parse(text: String): ClockColorScheme {
        val file = try {
            json.decodeFromString(SchemeFile.serializer(), text)
        } catch (e: Exception) {
            throw InvalidSchemeException("Datei ist kein gültiges Farbschema: ${e.message}")
        }
        if (file.formatVersion > CURRENT_FORMAT_VERSION) {
            throw InvalidSchemeException("Formatversion ${file.formatVersion} wird noch nicht unterstützt")
        }
        if (!ID_PATTERN.matches(file.id)) {
            throw InvalidSchemeException("Ungültige id \"${file.id}\" (erlaubt: a-z, 0-9, - und _)")
        }
        if (file.name.isBlank()) throw InvalidSchemeException("Name fehlt")
        return ClockColorScheme(
            id = file.id,
            name = file.name.trim(),
            light = file.light.toColors("light"),
            dark = file.dark.toColors("dark"),
        )
    }

    fun encode(scheme: ClockColorScheme): String {
        val file = SchemeFile(
            formatVersion = CURRENT_FORMAT_VERSION,
            id = scheme.id,
            name = scheme.name,
            light = scheme.light.toFile(),
            dark = scheme.dark.toFile(),
        )
        return Json { prettyPrint = true }.encodeToString(SchemeFile.serializer(), file)
    }

    private val ID_PATTERN = Regex("[a-z0-9_-]{1,40}")

    private fun FileColors.toColors(variant: String) = ClockColors(
        background = parseColor(background, "$variant.background"),
        time = parseColor(time, "$variant.time"),
        secondary = parseColor(secondary, "$variant.secondary"),
        accent = parseColor(accent, "$variant.accent"),
    )

    private fun ClockColors.toFile() = FileColors(
        background = background.toHex(),
        time = time.toHex(),
        secondary = secondary.toHex(),
        accent = accent.toHex(),
    )

    internal fun parseColor(value: String, field: String): Color {
        val hex = value.trim().removePrefix("#")
        val argb = when (hex.length) {
            6 -> hex.toLongOrNull(16)?.or(0xFF000000)
            8 -> hex.toLongOrNull(16)
            else -> null
        } ?: throw InvalidSchemeException("Ungültige Farbe für $field: \"$value\"")
        return Color(argb.toInt())
    }

    internal fun Color.toHex(): String {
        val argb = (alpha * 255 + 0.5f).toInt() shl 24 or
            ((red * 255 + 0.5f).toInt() shl 16) or
            ((green * 255 + 0.5f).toInt() shl 8) or
            (blue * 255 + 0.5f).toInt()
        val full = (argb.toLong() and 0xFFFFFFFFL).toString(16).uppercase().padStart(8, '0')
        return if (full.startsWith("FF")) "#" + full.substring(2) else "#$full"
    }
}
