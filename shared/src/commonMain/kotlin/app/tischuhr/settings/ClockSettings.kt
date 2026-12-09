package app.tischuhr.settings

import app.tischuhr.theme.BuiltInSchemes

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class ClockSettings(
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = true,
    val keepScreenOn: Boolean = true,
    val burnInProtection: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val schemeId: String = BuiltInSchemes.GRAYSCALE_ID,
)
