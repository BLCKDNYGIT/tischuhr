package app.tischuhr.clock

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.tischuhr.settings.ClockFont
import app.tischuhr.settings.ClockWeight

fun ClockFont.fontFamily(): FontFamily = when (this) {
    ClockFont.STANDARD -> FontFamily.SansSerif
    ClockFont.SERIF -> FontFamily.Serif
    ClockFont.MONO -> FontFamily.Monospace
    ClockFont.HANDWRITING -> FontFamily.Cursive
}

fun ClockWeight.fontWeight(): FontWeight = when (this) {
    ClockWeight.THIN -> FontWeight.Thin
    ClockWeight.LIGHT -> FontWeight.Light
    ClockWeight.REGULAR -> FontWeight.Normal
    ClockWeight.MEDIUM -> FontWeight.Medium
    ClockWeight.BOLD -> FontWeight.Bold
}
