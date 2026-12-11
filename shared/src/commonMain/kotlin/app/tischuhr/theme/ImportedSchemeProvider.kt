package app.tischuhr.theme

/**
 * Ein vom Nutzer importiertes Farbschema. Die ID bekommt einen eigenen Präfix,
 * damit ein importiertes Schema nie ein mitgeliefertes überdeckt.
 */
class ImportedSchemeProvider(private val scheme: ClockColorScheme, val fileName: String) : ColorSchemeProvider {
    override val id: String get() = PREFIX + scheme.id
    override val displayName: String get() = scheme.name
    override fun load(): ClockColorScheme = scheme

    companion object {
        const val PREFIX = "import:"
        fun fileNameFor(scheme: ClockColorScheme) = scheme.id + ".json"
    }
}

/** Vorlage zum Selberbauen; wird über "Vorlage speichern" als Datei abgelegt. */
object SchemeTemplate {
    const val FILE_NAME = "tischuhr-farbschema-vorlage.json"

    val json: String = """
{
  "formatVersion": 1,
  "id": "mein-schema",
  "name": "Mein Schema",
  "light": { "background": "#F4F6FA", "time": "#1B2A41", "secondary": "#5A6B85", "accent": "#3A6EA5" },
  "dark":  { "background": "#000000", "time": "#C9D6EA", "secondary": "#7D8DA6", "accent": "#6FA3DB" }
}
""".trimStart()
}
