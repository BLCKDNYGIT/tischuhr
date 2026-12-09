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
}
