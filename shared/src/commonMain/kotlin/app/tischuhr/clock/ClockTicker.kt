@file:OptIn(kotlin.time.ExperimentalTime::class)

package app.tischuhr.clock

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * Liefert die aktuelle Zeit, jeweils genau zum Sekunden- bzw. Minutenwechsel.
 * Zwischen den Wechseln schläft der Flow, das spart Akku.
 */
fun clockTicks(withSeconds: Boolean, clock: Clock = Clock.System): Flow<LocalDateTime> = flow {
    val period = if (withSeconds) 1_000L else 60_000L
    while (true) {
        val now = clock.now()
        emit(now.toLocalDateTime(TimeZone.currentSystemDefault()))
        val ms = now.toEpochMilliseconds()
        delay(period - (ms % period) + 15)
    }
}

fun currentLocalDateTime(clock: Clock = Clock.System): LocalDateTime =
    clock.now().toLocalDateTime(TimeZone.currentSystemDefault())
