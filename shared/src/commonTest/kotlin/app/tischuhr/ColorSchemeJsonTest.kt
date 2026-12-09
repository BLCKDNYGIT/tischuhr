package app.tischuhr

import androidx.compose.ui.graphics.Color
import app.tischuhr.theme.BuiltInSchemes
import app.tischuhr.theme.ColorSchemeJson
import app.tischuhr.theme.ThemeRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ColorSchemeJsonTest {
    private val sample = """
        {
          "formatVersion": 1,
          "id": "nachtblau",
          "name": "Nachtblau",
          "light": { "background": "#F4F6FA", "time": "#1B2A41", "secondary": "#5A6B85", "accent": "#3A6EA5" },
          "dark":  { "background": "#000000", "time": "#C9D6EA", "secondary": "#7D8DA6", "accent": "#806FA3DB" }
        }
    """.trimIndent()

    @Test
    fun parsesValidFile() {
        val s = ColorSchemeJson.parse(sample)
        assertEquals("nachtblau", s.id)
        assertEquals("Nachtblau", s.name)
        assertEquals(Color(0xFF000000), s.dark.background)
        assertEquals(Color(0xFF1B2A41), s.light.time)
        assertEquals(Color(0x806FA3DB), s.dark.accent)
    }

    @Test
    fun roundTrip() {
        val s = ColorSchemeJson.parse(sample)
        assertEquals(s, ColorSchemeJson.parse(ColorSchemeJson.encode(s)))
    }

    @Test
    fun rejectsBadColor() {
        assertFailsWith<ColorSchemeJson.InvalidSchemeException> {
            ColorSchemeJson.parse(sample.replace("#1B2A41", "blau"))
        }
    }

    @Test
    fun rejectsNewerFormatAndBadId() {
        assertFailsWith<ColorSchemeJson.InvalidSchemeException> {
            ColorSchemeJson.parse(sample.replace("\"formatVersion\": 1", "\"formatVersion\": 99"))
        }
        assertFailsWith<ColorSchemeJson.InvalidSchemeException> {
            ColorSchemeJson.parse(sample.replace("nachtblau", "Nacht Blau!"))
        }
    }

    @Test
    fun registryFallsBackToGrayscale() {
        val registry = ThemeRegistry()
        assertEquals(BuiltInSchemes.GRAYSCALE_ID, registry.resolve("gibt-es-nicht").id)
        assertEquals(Color.Black, registry.resolve(BuiltInSchemes.GRAYSCALE_ID).dark.background)
    }
}
