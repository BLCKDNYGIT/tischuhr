package app.tischuhr

import app.tischuhr.clock.TimeFormatter
import app.tischuhr.clock.fitScale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TimeFormatterTest {
    private val morning = LocalDateTime(2026, 12, 9, 9, 5, 7)
    private val evening = LocalDateTime(2026, 12, 9, 21, 41, 0)
    private val midnight = LocalDateTime(2026, 12, 9, 0, 0, 0)

    @Test
    fun format24h() {
        assertEquals("09:05", TimeFormatter.time(morning, use24Hour = true, showSeconds = false))
        assertEquals("09:05:07", TimeFormatter.time(morning, use24Hour = true, showSeconds = true))
        assertEquals("21:41", TimeFormatter.time(evening, use24Hour = true, showSeconds = false))
    }

    @Test
    fun format12h() {
        assertEquals("9:41", TimeFormatter.time(evening, use24Hour = false, showSeconds = false))
        assertEquals("12:00", TimeFormatter.time(midnight, use24Hour = false, showSeconds = false))
        assertEquals("PM", TimeFormatter.amPm(evening))
        assertEquals("AM", TimeFormatter.amPm(midnight))
    }

    @Test
    fun germanDate() {
        assertEquals("Mittwoch, 9. Dezember 2026", TimeFormatter.date(LocalDate(2026, 12, 9)))
        assertEquals("Freitag, 1. Januar 2027", TimeFormatter.date(LocalDate(2027, 1, 1)))
    }

    @Test
    fun layoutSampleKeepsShape() {
        assertEquals("00:00:00", TimeFormatter.layoutSample("21:41:07"))
    }

    @Test
    fun fitScaleUsesTighterDimension() {
        assertEquals(2f, fitScale(100f, 50f, maxWidth = 200f, maxHeight = 1000f))
        assertEquals(0.5f, fitScale(100f, 50f, maxWidth = 1000f, maxHeight = 25f))
    }
}
