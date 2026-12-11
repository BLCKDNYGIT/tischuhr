package app.tischuhr.theme

/** Mitgelieferte Schemata. Sie sind im selben Format definiert wie spätere eigene Dateien. */
object BuiltInSchemes {
    const val GRAYSCALE_ID = "grayscale"

    private const val GRAYSCALE_JSON = """
    {
      "formatVersion": 1,
      "id": "grayscale",
      "name": "Graustufen",
      "light": { "background": "#F5F5F5", "time": "#1C1C1C", "secondary": "#6B6B6B", "accent": "#3D3D3D" },
      "dark":  { "background": "#000000", "time": "#E6E6E6", "secondary": "#8C8C8C", "accent": "#BDBDBD" }
    }
    """

    val grayscale: ClockColorScheme by lazy { ColorSchemeJson.parse(GRAYSCALE_JSON) }

    /** Fertige Schemata zur Auswahl, für alle Ausgaben. */
    val presets: List<ClockColorScheme> by lazy {
        listOf(
            """{ "formatVersion": 1, "id": "nachtblau", "name": "Nachtblau",
              "light": { "background": "#F4F6FA", "time": "#1B2A41", "secondary": "#5A6B85", "accent": "#3A6EA5" },
              "dark":  { "background": "#000000", "time": "#C9D6EA", "secondary": "#7D8DA6", "accent": "#6FA3DB" } }""",
            """{ "formatVersion": 1, "id": "waldgruen", "name": "Waldgrün",
              "light": { "background": "#F1F5EF", "time": "#1F3B26", "secondary": "#5B7361", "accent": "#2F6B3A" },
              "dark":  { "background": "#000000", "time": "#B7D6BC", "secondary": "#6F8C75", "accent": "#7FBF8A" } }""",
            """{ "formatVersion": 1, "id": "bernstein", "name": "Bernstein",
              "light": { "background": "#FBF6EE", "time": "#4A2E0A", "secondary": "#8A6A45", "accent": "#C77A12" },
              "dark":  { "background": "#000000", "time": "#FFB74D", "secondary": "#A3794A", "accent": "#FF9800" } }""",
            """{ "formatVersion": 1, "id": "bordeaux", "name": "Bordeaux",
              "light": { "background": "#FAF3F4", "time": "#4A1420", "secondary": "#8A5A63", "accent": "#9E2A3D" },
              "dark":  { "background": "#000000", "time": "#E8B4BD", "secondary": "#9A6F77", "accent": "#D9576D" } }""",
        ).map { ColorSchemeJson.parse(it) }
    }
}
