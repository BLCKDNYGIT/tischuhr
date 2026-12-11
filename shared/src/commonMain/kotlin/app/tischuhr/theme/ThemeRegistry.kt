package app.tischuhr.theme

/** Verwaltet alle bekannten Farbschema-Quellen. Graustufen sind immer dabei und dienen als Rückfall. */
class ThemeRegistry(extraProviders: List<ColorSchemeProvider> = emptyList()) {
    private val grayscale = StaticSchemeProvider(BuiltInSchemes.grayscale)

    val providers: List<ColorSchemeProvider> =
        (listOf(grayscale) + BuiltInSchemes.presets.map { StaticSchemeProvider(it) } + extraProviders).distinctBy { it.id }

    val available: List<ColorSchemeProvider> get() = providers.filter { it.isAvailable }

    fun resolve(id: String): ClockColorScheme =
        (available.firstOrNull { it.id == id } ?: grayscale).load()
}
