package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.time

import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.TimeZone
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.time.Time
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Freezes the app's clock at the [TimeOverride] instant while one is set.
 */
internal class TimeOverrideDecorator @Inject constructor(
    private val timeOverride: TimeOverride,
) : Decorator<Time> {
    override fun decorate(real: Time): Time = OverriddenTime(real, timeOverride)
}

private class OverriddenTime(
    private val real: Time,
    private val timeOverride: TimeOverride,
) : Time {
    override fun now(): Instant = timeOverride.instant.value ?: real.now()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun nowFlow(interval: Duration): Flow<Instant> =
        timeOverride.instant.flatMapLatest { frozen ->
            if (frozen != null) {
                frozenTicker(frozen, interval)
            } else {
                real.nowFlow(interval)
            }
        }

    override fun timeZone(): TimeZone = real.timeZone()
}

private fun frozenTicker(frozen: Instant, interval: Duration): Flow<Instant> = flow {
    while (true) {
        emit(frozen)
        delay(interval)
    }
}
