package app.tischuhr.theme

/**
 * Eine Quelle für ein Farbschema. Die Oberfläche kennt nur diese Schnittstelle;
 * neue Quellen (z. B. importierte JSON-Dateien) werden einfach in der
 * [ThemeRegistry] ergänzt.
 */
interface ColorSchemeProvider {
    val id: String
    val displayName: String

    /** false, wenn die Quelle auf diesem Gerät nicht nutzbar ist (z. B. Material You vor Android 12). */
    val isAvailable: Boolean get() = true

    fun load(): ClockColorScheme
}

/** Ein Provider für ein fest vorgegebenes Schema. */
class StaticSchemeProvider(private val scheme: ClockColorScheme) : ColorSchemeProvider {
    override val id: String get() = scheme.id
    override val displayName: String get() = scheme.name
    override fun load(): ClockColorScheme = scheme
}
