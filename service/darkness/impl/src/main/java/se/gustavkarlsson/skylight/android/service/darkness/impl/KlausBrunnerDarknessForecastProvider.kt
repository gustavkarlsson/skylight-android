package se.gustavkarlsson.skylight.android.service.darkness.impl

import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecastProvider

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.time.Time
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

/**
 * Calculates darkness from now and [length] ahead, every [step].
 */
internal class KlausBrunnerDarknessForecastProvider(
    private val time: Time,
    private val step: Duration,
    private val length: Duration,
    private val pollingInterval: Duration,
) : DarknessForecastProvider {

    @Inject
    constructor(
        time: Time,
    ) : this(
        time = time,
        step = 30.minutes,
        // A day more than the other forecasts, to always know when it gets dark or light next
        length = 4.days,
        pollingInterval = 10.minutes,
    )

    override fun get(location: Location): DarknessForecast {
        val forecast = calculateForecast(location)
        logInfo { "Provided darkness forecast: $forecast" }
        return forecast
    }

    override fun stream(location: Location): Flow<Loadable<DarknessForecast>> =
        pollForecast(location)
            .distinctUntilChanged()
            .onEach { logInfo { "Streamed darkness forecast: $it" } }

    private fun pollForecast(location: Location) = flow {
        while (true) {
            emit(Loaded(calculateForecast(location)))
            delay(pollingInterval)
        }
    }

    private fun calculateForecast(location: Location): DarknessForecast {
        val start = time.now()
        val timeZone = time.timeZone()
        val stepCount = (length / step).toInt()
        val darknesses = (0..stepCount).map { index ->
            getDarkness(location, start + step * index, timeZone)
        }
        return DarknessForecast(darknesses)
    }
}
