package se.gustavkarlsson.skylight.android.core.time.impl

import se.gustavkarlsson.skylight.android.core.time.Time

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

internal object SystemTime : Time {
    override fun now(): Instant = Clock.System.now()

    override fun nowFlow(interval: Duration): Flow<Instant> = flow {
        while (true) {
            emit(now())
            delay(interval)
        }
    }

    override fun timeZone(): TimeZone = TimeZone.currentSystemDefault()
}
